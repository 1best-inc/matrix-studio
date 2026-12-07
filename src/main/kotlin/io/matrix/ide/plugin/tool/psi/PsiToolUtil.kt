package io.matrix.ide.plugin.tool.psi

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.*
import com.intellij.psi.util.PsiTreeUtil

/**
 * Shared utilities for PSI-based agent tools.
 */
object PsiToolUtil {
    
    /**
     * Resolves a path to a PsiFile within the project.
     * Supports both relative paths and absolute paths.
     */
    fun resolvePsiFile(project: Project, filePath: String): PsiFile? {
        val projectBase = project.projectFile
        if (projectBase == null) return null

        var vf: VirtualFile? = null

        // First, try as relative path
        vf = projectBase.findFileByRelativePath(filePath)
        
        // If not found and path looks like absolute path, try to resolve directly
        if (vf == null || vf.isDirectory) {
            if (isAbsolutePath(filePath)) {
                vf = LocalFileSystem.getInstance().findFileByPath(filePath)
            }
        }

        if (vf == null || vf.isDirectory) return null

        return PsiManager.getInstance(project).findFile(vf)
    }

    /**
     * Checks if a path is absolute.
     */
    private fun isAbsolutePath(path: String): Boolean {
        return path.startsWith("/") || 
               (path.length >= 2 && path[1] == ':' && Character.isLetter(path[0])) // Windows
    }

    /**
     * Converts a 1-based line number to a character offset in the document.
     */
    fun lineToOffset(psiFile: PsiFile, line: Int): Int {
        val doc = PsiDocumentManager.getInstance(psiFile.project).getDocument(psiFile)
        if (doc == null || line < 1 || line > doc.lineCount) return -1
        return doc.getLineStartOffset(line - 1)
    }

    /**
     * Returns the end offset of a 1-based line.
     */
    fun lineEndOffset(psiFile: PsiFile, line: Int): Int {
        val doc = PsiDocumentManager.getInstance(psiFile.project).getDocument(psiFile)
        if (doc == null || line < 1 || line > doc.lineCount) return -1
        return doc.getLineEndOffset(line - 1)
    }

    /**
     * Finds the first PsiNameIdentifierOwner on a given line, optionally matching a symbol name.
     */
    fun findNamedElementOnLine(psiFile: PsiFile, line: Int, symbolName: String?): PsiNameIdentifierOwner? {
        val startOffset = lineToOffset(psiFile, line)
        val endOffset = lineEndOffset(psiFile, line)
        if (startOffset < 0 || endOffset < 0) return null

        // Collect all named elements whose name identifier is on this line
        val allNamed = PsiTreeUtil.findChildrenOfType(psiFile, PsiNameIdentifierOwner::class.java)
        val onLine = mutableListOf<PsiNameIdentifierOwner>()

        for (owner in allNamed) {
            val nameId = owner.nameIdentifier
            if (nameId == null) continue
            val nameOffset = nameId.textOffset
            if (nameOffset >= startOffset && nameOffset <= endOffset) {
                onLine.add(owner)
            }
        }

        if (onLine.isEmpty()) return null

        // If symbol name is provided, find the matching one
        if (symbolName != null && symbolName.isNotBlank()) {
            for (owner in onLine) {
                if (symbolName == owner.name) return owner
            }
        }

        // Return the first one found on the line
        return onLine.first()
    }

    /**
     * Finds a PsiElement at a specific file offset, navigating to the most specific element.
     */
    fun findElementAt(psiFile: PsiFile, offset: Int): PsiElement? {
        return psiFile.findElementAt(offset)
    }

    /**
     * Determines the kind of a PSI element (class, method, field, etc.) using class name heuristics.
     * Works across languages without requiring language-specific PSI dependencies.
     */
    fun getElementKind(owner: PsiNameIdentifierOwner): String {
        val className = owner.javaClass.simpleName.lowercase()

        if (className.contains("class") || className.contains("interface") ||
            className.contains("enum") || className.contains("trait") ||
            className.contains("struct") || className.contains("object")) {
            return "class"
        }
        if (className.contains("method") || className.contains("function") ||
            className.contains("constructor")) {
            return "method"
        }
        if (className.contains("field") || className.contains("variable") ||
            className.contains("property") || className.contains("parameter") ||
            className.contains("constant")) {
            return "field"
        }

        return "symbol"
    }

    /**
     * Returns the 1-based line number of a PsiElement.
     */
    fun getLineNumber(element: PsiElement): Int {
        val file = element.containingFile
        if (file == null) return -1
        val doc = PsiDocumentManager.getInstance(element.project).getDocument(file)
        if (doc == null) return -1
        return doc.getLineNumber(element.textOffset) + 1
    }

    /**
     * Formats a PsiElement's location as "relativePath:line".
     */
    fun formatLocation(element: PsiElement, projectBase: VirtualFile): String? {
        val file = element.containingFile
        if (file == null) return null
        val vf = file.virtualFile
        if (vf == null) return null

        val relativePath = VfsUtil.getRelativePath(vf, projectBase)
        val path = relativePath ?: vf.path

        val line = getLineNumber(element)
        return "$path:$line"
    }

    /**
     * Returns the project base directory.
     */
    fun getProjectBase(project: Project): VirtualFile? {
        return project.projectFile
    }
}