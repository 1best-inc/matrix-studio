package io.matrix.llm.tools.git

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.ToolCommand
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory

@Serializable
data class EnterWorktreeParams(
    @P("Optional name for the worktree")
    val name: String? = null
) : ToolParams()

@Serializable
data class EnterWorktreeResult(
    @P("Path to the created worktree")
    val worktreePath: String,
    @P("Branch name if specified")
    val worktreeBranch: String?,
    @P("Descriptive message about the worktree creation")
    val message: String
) : ToolReturn()

class EnterWorktreeTool : ToolCommand<EnterWorktreeParams, EnterWorktreeResult>("enter_worktree") {
    private val log = LoggerFactory.getLogger(EnterWorktreeTool::class.java)

    @Tool(name = "enter_worktree", value = ["Creates an isolated worktree (via git) and switches the session into it."])
    override fun execute(params: EnterWorktreeParams): EnterWorktreeResult {
        try {
            val currentSession = WorktreeManager.getCurrentWorktreeSession()
            if (currentSession != null) {
                throw IllegalStateException("Already in a worktree session")
            }

            val currentCwd = System.getProperty("user.dir")
            val gitRoot = WorktreeManager.findGitRoot(currentCwd)
            if (gitRoot == null) {
                throw IllegalStateException("Not in a git repository")
            }

            val worktreeName = params.name ?: "worktree-${WorktreeManager.worktreeCounter.incrementAndGet()}"
            val worktreePath = "${gitRoot}/../${worktreeName}"

            val branchName = WorktreeManager.createWorktree(gitRoot, worktreePath, worktreeName)

            System.setProperty("user.dir", worktreePath)

            val session = WorktreeManager.WorktreeSession(
                worktreePath = worktreePath,
                worktreeBranch = branchName,
                originalCwd = currentCwd,
                tmuxSessionName = null,
                originalHeadCommit = WorktreeManager.getCurrentCommit(gitRoot)
            )
            WorktreeManager.worktreeSessions["current"] = session

            log.info("Created worktree at {} on branch {}", worktreePath, branchName)

            val branchInfo = branchName?.let { " on branch $it" } ?: ""
            val message =
                "Created worktree at ${worktreePath}${branchInfo}. The session is now working in the worktree. Use exit_worktree to leave mid-session."

            return EnterWorktreeResult(
                worktreePath = worktreePath,
                worktreeBranch = branchName,
                message = message
            )
        } catch (e: Exception) {
            log.error("Error entering worktree: {}", e.message, e)
            throw RuntimeException("Error entering worktree: ${e.message}", e)
        }
    }

    override fun postExecute() {
        val session = WorktreeManager.getCurrentWorktreeSession()
        if (session != null) {
            try {
                System.setProperty("user.dir", session.originalCwd)
                WorktreeManager.worktreeSessions.remove("current")
            } catch (e: Exception) {
                log.error("Error cleaning up worktree session: {}", e.message, e)
            }
        }
    }
}