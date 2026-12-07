---
name: hello
description: 打印模型名并回答简单的用户问题
version: 0.1.0
allowed_tools: read_file
slash_command: true
---

# Hello Test Command

## Critical Instructions (must follow)
1. **Before answering any user question**, you MUST first display the current model name on a new line in this exact format: "Model: deepseek-reasoner"
2. Then, after that line, provide your answer to the user's question.
3. If the user asks a question that cannot be answered, state that you cannot answer.

## Example
User: "What is 2+2?"
Assistant:
Model: deepseek-reasoner
2+2 equals 4.