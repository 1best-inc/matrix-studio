package io.matrix.llm.tools.git

import org.slf4j.LoggerFactory
import java.io.File
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger

object WorktreeManager {
    private val log = LoggerFactory.getLogger(WorktreeManager::class.java)
    internal val worktreeCounter = AtomicInteger(0)
    internal val worktreeSessions = mutableMapOf<String, WorktreeSession>()

    data class WorktreeSession(
        val worktreePath: String,
        val worktreeBranch: String?,
        val originalCwd: String,
        val tmuxSessionName: String?,
        val originalHeadCommit: String?
    )

    fun getCurrentWorktreeSession(): WorktreeSession? {
        return worktreeSessions["current"]
    }

    fun findGitRoot(startDir: String): String? {
        var dir = File(startDir)
        while (dir.parentFile != null) {
            if (File(dir, ".git").exists()) {
                return dir.absolutePath
            }
            dir = dir.parentFile
        }
        return null
    }

    fun createWorktree(gitRoot: String, worktreePath: String, branchName: String): String? {
        val process = ProcessBuilder(
            "git", "worktree", "add", "-b", branchName, worktreePath
        ).directory(File(gitRoot))
            .redirectErrorStream(true)
            .start()

        val output = process.inputStream.bufferedReader().use { it.readText() }
        val exitCode = process.waitFor()

        if (exitCode != 0) {
            throw IOException("Failed to create worktree: $output")
        }

        return branchName
    }

    fun deleteWorktree(worktreePath: String) {
        val process = ProcessBuilder(
            "git", "worktree", "remove", "--force", worktreePath
        ).redirectErrorStream(true)
            .start()

        val output = process.inputStream.bufferedReader().use { it.readText() }
        val exitCode = process.waitFor()

        if (exitCode != 0) {
            throw IOException("Failed to remove worktree: $output")
        }
    }

    fun getCurrentCommit(gitRoot: String): String? {
        val process = ProcessBuilder(
            "git", "rev-parse", "HEAD"
        ).directory(File(gitRoot))
            .redirectErrorStream(true)
            .start()

        val output = process.inputStream.bufferedReader().use { it.readText().trim() }
        val exitCode = process.waitFor()

        if (exitCode != 0) {
            return null
        }

        return output
    }

    fun countWorktreeChanges(worktreePath: String, originalHeadCommit: String?): Pair<Int, Int>? {
        val statusProcess = ProcessBuilder(
            "git", "-C", worktreePath, "status", "--porcelain"
        ).redirectErrorStream(true)
            .start()

        val statusOutput = statusProcess.inputStream.bufferedReader().use { it.readText() }
        val statusExitCode = statusProcess.waitFor()

        if (statusExitCode != 0) {
            return null
        }

        val changedFiles = statusOutput.lines().count { it.trim() != "" }

        if (originalHeadCommit == null) {
            return null
        }

        val revListProcess = ProcessBuilder(
            "git", "-C", worktreePath, "rev-list", "--count", "${originalHeadCommit}..HEAD"
        ).redirectErrorStream(true)
            .start()

        val revListOutput = revListProcess.inputStream.bufferedReader().use { it.readText().trim() }
        val revListExitCode = revListProcess.waitFor()

        if (revListExitCode != 0) {
            return null
        }

        val commits = revListOutput.toIntOrNull() ?: 0

        return Pair(changedFiles, commits)
    }
}