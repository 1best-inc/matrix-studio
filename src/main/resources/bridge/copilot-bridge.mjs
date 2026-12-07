/**
 * Copilot Bridge — Node.js Bridge for @github/copilot-sdk
 *
 * Spawned by the IntelliJ plugin as a child process.
 * Communication (bidirectional):
 *   stdin  → Line 1: JSON command. Subsequent lines: permission responses.
 *   stdout → Tagged lines: [TAG]payload
 *   stderr → Debug / SDK internal logs (forwarded to plugin log)
 *
 * The Node.js SDK automatically bundles the Copilot CLI, so no separate CLI installation is required.
 * Supports BYOK (Bring Your Own Key) mode for OpenAI, Anthropic, Azure, Ollama, etc.
 */

import { CopilotClient, approveAll } from '@github/copilot-sdk';
import { createInterface } from 'readline';

// ── helpers ──────────────────────────────────────────────────────────────────

const DEBUG = process.env.COPILOT_BRIDGE_DEBUG === '1';

function emit(tag, payload) {
  const data = typeof payload === 'string' ? payload : JSON.stringify(payload);
  if (DEBUG) {
    const preview = data.length > 80 ? data.substring(0, 80) + '...' : data;
    process.stderr.write(`[DEBUG] ${tag} len=${data.length} "${preview}"\n`);
  }
  process.stdout.write(`[${tag}]${data}\n`);
}

function emitDelta(tag, text) {
  if (!text) return;
  if (DEBUG) {
    const preview = text.length > 80 ? text.substring(0, 80) + '...' : text;
    process.stderr.write(`[DEBUG] ${tag} len=${text.length} "${preview}"\n`);
  }
  process.stdout.write(`[${tag}]${JSON.stringify(text)}\n`);
}

// Line-based stdin reader for bidirectional communication
const rl = createInterface({ input: process.stdin, terminal: false });
const lineQueue = [];
let lineResolve = null;

rl.on('line', (line) => {
  if (lineResolve) {
    const resolve = lineResolve;
    lineResolve = null;
    resolve(line);
  } else {
    lineQueue.push(line);
  }
});

rl.on('close', () => {
  if (lineResolve) {
    lineResolve(null);
    lineResolve = null;
  }
});

function readLine() {
  if (lineQueue.length > 0) {
    return Promise.resolve(lineQueue.shift());
  }
  return new Promise((resolve) => {
    lineResolve = resolve;
    setTimeout(() => {
      if (lineResolve === resolve) {
        lineResolve = null;
        resolve(null);
      }
    }, 10_000);
  });
}

function readLineNoTimeout() {
  if (lineQueue.length > 0) {
    return Promise.resolve(lineQueue.shift());
  }
  return new Promise((resolve) => {
    lineResolve = resolve;
  });
}

// ── main ─────────────────────────────────────────────────────────────────────

async function main() {
  // Read first line as JSON command
  const firstLine = await readLine();
  if (!firstLine) {
    emit('ERROR', 'No input received on stdin');
    process.exit(1);
  }

  let input;
  try {
    input = JSON.parse(firstLine);
  } catch (e) {
    emit('ERROR', `Failed to parse stdin JSON: ${e.message}`);
    process.exit(1);
  }

  const {
    command = 'send',
    message = '',
    sessionId,
    cwd = process.cwd(),
    model,
    permissionMode = 'default',
    streaming = true,
    systemPrompt,
    byokProvider = 'openai',
    byokToken,
    byokBaseUrl,
    allowedTools,
    disallowedTools,
  } = input;

  if (command === 'getSlashCommands') {
    // Default slash commands for Copilot
    const defaultCommands = [
      { name: '/help', description: 'Get help with using Copilot' },
      { name: '/clear', description: 'Clear conversation history' },
      { name: '/model', description: 'Change the current model' },
      { name: '/provider', description: 'Switch AI provider' },
    ];

    emit('SLASH_COMMANDS', defaultCommands);
    process.exit(0);
  }

  if (command !== 'send') {
    emit('ERROR', `Unknown command: ${command}`);
    process.exit(1);
  }

  if (!message) {
    emit('ERROR', 'Empty message');
    process.exit(1);
  }

  emit('STREAM_START', '');

  let client;
  let session;

  try {
    // Build client options
    const clientOptions = {
      cwd,
      logLevel: DEBUG ? 'debug' : 'info',
    };

    // Set up BYOK provider at client level
    if (byokProvider && byokToken) {
      clientOptions.provider = {
        type: byokProvider,
        apiKey: byokToken,
      };
      
      if (byokBaseUrl) {
        clientOptions.provider.baseUrl = byokBaseUrl;
      }
    } else {
      process.stderr.write(`[BRIDGE_WARN] BYOK not configured: provider=${byokProvider}, token=${byokToken ? '***' : 'null'}\n`);
    }

    // Build session config
    const sessionConfig = {
      model: model || 'gpt-4o',
      streaming: streaming !== false,
    };

    // System prompt
    if (systemPrompt) {
      sessionConfig.systemMessage = {
        prepend: systemPrompt,
      };
    }

    // Permission handler - emit request to plugin, wait for response
    sessionConfig.onPermissionRequest = async (request) => {
      process.stderr.write(`[BRIDGE_PERMISSION] tool=${request.tool.name} id=${request.toolCallId}\n`);
      emit('PERMISSION_REQUEST', {
        toolName: request.tool.name,
        input: request.tool.input || {},
        toolCallId: request.toolCallId,
      });

      // Wait for the plugin to respond via stdin
      const responseLine = await readLineNoTimeout();
      if (!responseLine) {
        return { behavior: 'deny', message: 'No permission response received' };
      }

      try {
        const response = JSON.parse(responseLine);
        if (response.allow) {
          return {
            behavior: 'allow',
            updatedInput: response.updatedInput || request.tool.input,
          };
        } else {
          return {
            behavior: 'deny',
            message: response.message || 'Permission denied by user',
          };
        }
      } catch (e) {
        return { behavior: 'deny', message: `Failed to parse permission response: ${e.message}` };
      }
    };

    // Elicitation handler
    sessionConfig.onElicitationRequest = async (request) => {
      process.stderr.write(`[BRIDGE_ELICITATION] type=${request.type} title=${request.title}\n`);
      emit('ELICITATION_REQUEST', {
        type: request.type,
        title: request.title,
        description: request.description,
        schema: request.schema,
      });

      const responseLine = await readLineNoTimeout();
      if (!responseLine) {
        return { behavior: 'deny', message: 'No elicitation response received' };
      }

      try {
        const response = JSON.parse(responseLine);
        if (response.allow) {
          return { behavior: 'allow', value: response.value };
        } else {
          return { behavior: 'deny', message: response.message || 'Elicitation denied by user' };
        }
      } catch (e) {
        return { behavior: 'deny', message: `Failed to parse elicitation response: ${e.message}` };
      }
    };

    // User input handler (ask_user tool)
    sessionConfig.onUserInputRequest = async (request) => {
      process.stderr.write(`[BRIDGE_USER_INPUT] prompt=${request.prompt}\n`);
      emit('USER_INPUT_REQUEST', {
        prompt: request.prompt,
        requestId: request.requestId,
      });

      const responseLine = await readLineNoTimeout();
      if (!responseLine) {
        return null;
      }

      try {
        const response = JSON.parse(responseLine);
        return response.value;
      } catch (e) {
        return null;
      }
    };

    // Create and start client
    client = new CopilotClient(clientOptions);
    await client.start();

    // Create session
    if (sessionId) {
      sessionConfig.sessionId = sessionId;
    }

    session = await client.createSession(sessionConfig);
    emit('SESSION_ID', session.sessionId);

    // Set up event handlers
    let lastAssistantContent = '';
    let lastReasoningContent = '';
    let hasStreamEvents = false;

    session.on('assistant.message_delta', (event) => {
      hasStreamEvents = true;
      const delta = event.data?.deltaContent || event.data?.content || '';
      if (delta) {
        emitDelta('CONTENT_DELTA', delta);
        lastAssistantContent += delta;
      }
    });

    session.on('assistant.reasoning_delta', (event) => {
      hasStreamEvents = true;
      const delta = event.data?.deltaContent || event.data?.thinking || '';
      if (delta) {
        emitDelta('THINKING_DELTA', delta);
        lastReasoningContent += delta;
      }
    });

    session.on('assistant.message', (event) => {
      const content = event.data?.content || '';
      // If we already got streaming events, only emit new content
      if (hasStreamEvents) {
        if (content.length > lastAssistantContent.length) {
          const delta = content.substring(lastAssistantContent.length);
          emitDelta('CONTENT_DELTA', delta);
          lastAssistantContent = content;
        }
      } else {
        if (content) {
          emitDelta('CONTENT_DELTA', content);
          lastAssistantContent = content;
        }
      }
    });

    session.on('assistant.reasoning', (event) => {
      const thinking = event.data?.content || event.data?.thinking || '';
      if (hasStreamEvents) {
        if (thinking.length > lastReasoningContent.length) {
          const delta = thinking.substring(lastReasoningContent.length);
          emitDelta('THINKING_DELTA', delta);
          lastReasoningContent = thinking;
        }
      } else {
        if (thinking) {
          emitDelta('THINKING_DELTA', thinking);
          lastReasoningContent = thinking;
        }
      }
    });

    session.on('tool.execution_start', (event) => {
      emit('TOOL_START', {
        toolName: event.data?.toolName || event.data?.name || 'unknown',
        toolCallId: event.data?.toolCallId || event.data?.id || '',
      });
    });

    session.on('tool.execution_complete', (event) => {
      emit('TOOL_END', {
        toolName: event.data?.toolName || event.data?.name || 'unknown',
        toolCallId: event.data?.toolCallId || event.data?.id || '',
        success: true,
      });
    });

    session.on('tool.use', (event) => {
      emit('TOOL_USE', {
        id: event.data?.id || '',
        name: event.data?.name || '',
        input: event.data?.input || {},
      });
    });

    session.on('session.usage', (event) => {
      emit('USAGE', {
        inputTokens: event.data?.inputTokens || 0,
        outputTokens: event.data?.outputTokens || 0,
      });
    });

    session.on('session.error', (event) => {
      const error = event.data?.error || event.error || 'Unknown error';
      emit('ERROR', `Session error: ${error}`);
    });

    // Send message and wait for idle
    await session.sendAndWait({ prompt: message });

    emit('MESSAGE_END', '');
    emit('STREAM_END', '');

  } catch (e) {
    // Graceful abort
    if (e.name === 'AbortError' || (e.message && e.message.includes('aborted'))) {
      process.stderr.write('[BRIDGE] Query aborted gracefully\n');
      emit('STREAM_END', '');
      process.exit(0);
      return;
    }

    let errMsg = `SDK error: ${e.message || e}`;
    process.stderr.write(`[BRIDGE_ERROR] ${errMsg}\n`);
    if (e.stack) process.stderr.write(`[BRIDGE_STACK] ${e.stack.split('\n').slice(0, 3).join(' | ')}\n`);
    emit('ERROR', errMsg);
    process.exit(1);
  } finally {
    // Cleanup
    if (session) {
      try {
        await session.disconnect();
      } catch (_) {}
    }
    if (client) {
      try {
        await client.stop();
      } catch (_) {}
    }
  }
}

// ── process-level error handlers ─────────────────────────────────────────────

process.on('uncaughtException', (err) => {
  process.stderr.write(`[BRIDGE_UNCAUGHT] ${err.message}\n`);
  emit('ERROR', `Uncaught: ${err.message}`);
  process.exit(1);
});

process.on('unhandledRejection', (reason) => {
  process.stderr.write(`[BRIDGE_UNHANDLED] ${reason}\n`);
  emit('ERROR', `Unhandled rejection: ${reason}`);
  process.exit(1);
});

main().then(() => process.exit(0));
