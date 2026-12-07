package io.matrix.ide.plugin.idea.newproject

import com.intellij.ide.projectWizard.generators.AssetsNewProjectWizardStep
import com.intellij.ide.starters.local.StandardAssetsProvider
import com.intellij.ide.util.projectWizard.WizardContext
import com.intellij.ide.wizard.*
import com.intellij.ide.wizard.NewProjectWizardChainStep.Companion.nextStep
import com.intellij.ide.wizard.comment.CommentNewProjectWizardStep
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.validation.CHECK_ARTIFACT_ID
import com.intellij.openapi.ui.validation.CHECK_GROUP_ID
import com.intellij.openapi.ui.validation.CHECK_NON_EMPTY
import com.intellij.ui.SimpleListCellRenderer
import com.intellij.ui.dsl.builder.*
import io.matrix.ide.plugin.MatrixIcons
import io.matrix.ide.plugin.domain.metadata.MtArchetypeService
import io.matrix.model.StringExt
import org.jetbrains.idea.maven.model.MavenArchetype
import org.jetbrains.idea.maven.wizards.MavenJavaModuleBuilder
import org.jetbrains.idea.maven.wizards.MavenNewProjectWizardStep
import java.util.*
import javax.swing.Icon

class MtArchetypeBuilderWizard : GeneratorNewProjectWizard {

    override val id: String = "MatrixArchetype"

    override val name: String = MatrixModuleType.NAME

    override val icon: Icon = MatrixIcons.Matrix_16

    override fun createStep(context: WizardContext): NewProjectWizardStep =
        RootNewProjectWizardStep(context)
            .nextStep(::CommentStep)
            .nextStep(::newProjectWizardBaseStepWithoutGap)
            .nextStep(::GitNewProjectWizardStep)
            .nextStep(::Step)
            .nextStep(::AssetsStep)

    private class CommentStep(parent: NewProjectWizardStep) : CommentNewProjectWizardStep(parent) {
        override val comment: String = "This is a comment"
    }

    private class Step(parent: GitNewProjectWizardStep) : MavenNewProjectWizardStep<GitNewProjectWizardStep>(parent) {
        val archetypes: List<MavenArchetype> = ApplicationManager.getApplication()
            .getService(MtArchetypeService::class.java)
            .getArchetypes()
            .mapNotNull { mdArchetype ->
                val artifact = mdArchetype.projectInit?.artifact
                if (artifact != null) {
                    MavenArchetype(
                        artifact.groupId,
                        artifact.artifactId,
                        artifact.version,
                        null,
                        mdArchetype.description ?: mdArchetype.name
                    )
                } else {
                    null
                }
            }

        val projectRootProperty = propertyGraph.property("")
        val basePackageProperty = propertyGraph.property("")
        val archetypeProperty = propertyGraph.property(archetypes.firstOrNull() ?: MavenArchetype("ddd.matrix", "sample-parent-archetype", "1.0-SNAPSHOT", null, "Default"))

        var projectRoot: String by projectRootProperty
        var basePackage: String by basePackageProperty
        var archetype: MavenArchetype by archetypeProperty

        override fun setupUI(builder: Panel) {
            setupArchetypeUI(builder)
            setupSettingsUI(builder)
            setupAdvancedSettingsUI(builder)
            setupBasePropertiesUI(builder)
        }

        fun setupArchetypeUI(builder: Panel) {
            builder.row("Archetype:") {
                comboBox(archetypes, SimpleListCellRenderer.create { label, value, _ ->
                    label.text = value.description
                })
                    .columns(COLUMNS_MEDIUM)
                    .bindItem(archetypeProperty)
            }
        }

        override fun setupAdvancedSettingsUI(builder: Panel) {
            setupGroupIdUI(builder)
            setupArtifactIdUI(builder)
            setupVersionUI(builder)
        }

        override fun setupSettingsUI(builder: Panel) {
            setupJavaSdkUI(builder)
        }

        fun setupBasePropertiesUI(builder: Panel) {
            builder.row("Project Root:") {
                textField()
                    .bindText(projectRootProperty)
                    .columns(COLUMNS_MEDIUM)
                    .trimmedTextValidation(CHECK_NON_EMPTY, CHECK_ARTIFACT_ID)
                    .validationInfo { validateArtifactId() }
            }
            builder.row("Package Root:") {
                textField()
                    .bindText(basePackageProperty)
                    .columns(COLUMNS_MEDIUM)
                    .trimmedTextValidation(CHECK_NON_EMPTY, CHECK_GROUP_ID)
                    .validationInfo { validateGroupId() }
            }
        }

        override fun setupProject(project: Project) {
            linkMavenProject(project, MavenJavaModuleBuilder()) { builder ->
                builder.archetype = archetype
                builder.propertiesToCreateByArtifact = LinkedHashMap<String, String>().apply {
                    put("groupId", groupId)
                    put("artifactId", artifactId)
                    put("version", version)
                    put("archetypeGroupId", archetype.groupId)
                    put("archetypeArtifactId", archetype.artifactId)
                    put("archetypeVersion", archetype.version)
                    put("projectRoot", projectRoot)
                    put("defaultClassPrefix", StringExt.upperFirstChar(projectRoot))
                    put("defaultVariablePrefix", projectRoot.lowercase(Locale.getDefault()))
                    put("package", basePackage)
                    builder.archetype.repository?.let { repository ->
                        put("archetypeRepository", repository)
                    }
                }
            }
        }
    }

    private class AssetsStep(parent: NewProjectWizardStep) : AssetsNewProjectWizardStep(parent) {
        override fun setupAssets(project: Project) {
            if (context.isCreatingNewProject) {
                addAssets(StandardAssetsProvider().getMavenIgnoreAssets())
            }
        }
    }
}
