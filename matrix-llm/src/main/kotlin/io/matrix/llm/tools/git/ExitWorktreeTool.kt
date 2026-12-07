package io.matrix.llm.tools.git

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.ToolCommand
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory

@Serializable
data class ExitWorktreeParams(
    @P("Action to take: 'keep' or 'remove'")
    val action: String,
    @P("Whether to discard changes (required for remove action with changes)")
    val discardChanges: Boolean? = null
) : ToolParams()

@Serializable
data class ExitWorktreeResult(
    @P("The action taken: 'keep' or 'remove'")
    val action: String,
    @P("Original working directory before entering worktree")
    val originalCwd: String,
    @P("Path of the worktree")
    val worktreePath: String,
    @P("Branch name if applicable")
    val worktreeBranch: String?,
    @P("Tmux session name if applicable")
    val tmuxSessionName: String?,
    @P("Number of discarded files if any")
    val discardedFiles: Int?,
    @P("Number of discarded commits if any")
    val discardedCommits: Int?,
    @P("Descriptive message about the exit operation")
    val message: String
) : ToolReturn()

class ExitWorktreeTool : ToolCommand<ExitWorktreeParams, ExitWorktreeResult>("exit_worktree") {
    private val log = LoggerFactory.getLogger(ExitWorktreeTool::class.java)

    @Tool(
        name = "exit_worktree",
        value = ["Exits a worktree session and restores the original working directory."]
    )
    override fun execute(params: ExitWorktreeParams): ExitWorktreeResult {
        try {
            val session = WorktreeManager.getCurrentWorktreeSession()
            if (session == null) {
                throw IllegalStateException("No active worktree session to exit")
            }

            if (params.action !in listOf("keep", "remove")) {
                throw IllegalArgumentException("Action must be either 'keep' or 'remove'")
            }

            if (params.action == "remove" && params.discardChanges != true) {
                val changes = WorktreeManager.countWorktreeChanges(session.worktreePath, session.originalHeadCommit)
                if (changes != null && (changes.first > 0 || changes.second > 0)) {
                    val (changedFiles, commits) = changes
                    val parts = mutableListOf<String>()
                    if (changedFiles > 0) {
                        parts.add("${changedFiles} uncommitted ${if (changedFiles == 1) "file" else "files"}")
                    }
                    if (commits > 0) {
                        parts.add("${commits} ${if (commits == 1) "commit" else "commits"} on ${session.worktreeBranch ?: "the worktree branch"}")
                    }
                    throw IllegalStateException("Worktree has ${parts.joinToString(" and ")}. Removing will discard this work permanently. Confirm with discard_changes: true — or use action: 'keep' to preserve the worktree.")
                }
            }

            if (params.action == "remove") {
                System.setProperty("user.dir", session.originalCwd)
                WorktreeManager.deleteWorktree(session.worktreePath)
                WorktreeManager.worktreeSessions.remove("current")

                val changes = WorktreeManager.countWorktreeChanges(session.worktreePath, session.originalHeadCommit)
                val (changedFiles, commits) = changes ?: Pair(0, 0)

                val discardParts = mutableListOf<String>()
                if (commits > 0) {
                    discardParts.add("${commits} ${if (commits == 1) "commit" else "commits"}")
                }
                if (changedFiles > 0) {
                    discardParts.add("${changedFiles} uncommitted ${if (changedFiles == 1) "file" else "files"}")
                }
                val discardNote =
                    if (discardParts.isNotEmpty()) " Discarded ${discardParts.joinToString(" and ")}." else ""
                val message =
                    "Exited and removed worktree at ${session.worktreePath}.${discardNote} Session is now back in ${session.originalCwd}."

                return ExitWorktreeResult(
                    action = "remove",
                    originalCwd = session.originalCwd,
                    worktreePath = session.worktreePath,
                    worktreeBranch = session.worktreeBranch,
                    tmuxSessionName = session.tmuxSessionName,
                    discardedFiles = changedFiles,
                    discardedCommits = commits,
                    message = message
                )
            } else {
                System.setProperty("user.dir", session.originalCwd)
                WorktreeManager.worktreeSessions.remove("current")

                val tmuxNote =
                    if (session.tmuxSessionName != null) " Tmux session ${session.tmuxSessionName} is still running; reattach with: tmux attach -t ${session.tmuxSessionName}" else ""
                val message =
                    "Exited worktree. Your work is preserved at ${session.worktreePath}${if (session.worktreeBranch != null) " on branch ${session.worktreeBranch}" else ""}. Session is now back in ${session.originalCwd}.${tmuxNote}"

                return ExitWorktreeResult(
                    action = "keep",
                    originalCwd = session.originalCwd,
                    worktreePath = session.worktreePath,
                    worktreeBranch = session.worktreeBranch,
                    tmuxSessionName = session.tmuxSessionName,
                    discardedFiles = null,
                    discardedCommits = null,
                    message = message
                )
            }
        } catch (e: Exception) {
            log.error("Error exiting worktree: {}", e.message, e)
            throw RuntimeException("Error exiting worktree: ${e.message}", e)
        }
    }
}