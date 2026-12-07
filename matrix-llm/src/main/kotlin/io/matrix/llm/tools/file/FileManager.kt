package io.matrix.llm.tools.file

import io.matrix.llm.tools.AIToolManager
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Paths

object FileManager {
    private const val WORK_NAME = "project_name"
    private const val WORK_DIR = "project_dir"

    val workDir: String get() = AIToolManager.getVariable(
            WORK_DIR,
            defaultValue = ""
        )

    fun setWorkDir(workDir: String): Unit = AIToolManager.setVariable(
        WORK_DIR,
        workDir
    )

    fun readFile(file: String, dir: String = workDir): String? {
        val path = Paths.get(dir, file)
        return try {
            if (!Files.exists(path)) {
                return null
            }
            return Files.readString(path, StandardCharsets.UTF_8)
        } catch (e: Exception) {
            return null
        }
    }
}