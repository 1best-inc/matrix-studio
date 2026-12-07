package io.matrix.ide.plugin.tool

import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.vfs.VirtualFile
import io.matrix.llm.tools.ToolCommand
import io.matrix.llm.tools.file.FileManager

abstract class AbstractIntellijTool<in ToolParams, out ToolReturn>(
    override val name: String,
    override val tags: List<String> = listOf()
) : ToolCommand<ToolParams, ToolReturn>(name, tags) {

    open val currentProject: Project
        get() = AbstractIntellijTool.currentProject ?: ProjectManager.getInstance().defaultProject

    open val projectBaseDir: VirtualFile? get() = currentProject?.projectFile

    companion object {
        var currentProject: Project? = null

        fun updateProject(project: Project?) {
            currentProject = project
            project?.let {
                FileManager.setWorkDir(it.basePath ?: "")
            }
        }
    }
}