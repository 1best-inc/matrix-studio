plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.3.10"
    id("org.jetbrains.kotlin.plugin.serialization") version "2.3.10"
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.10"
    id("org.jetbrains.intellij.platform") version "2.13.1"
}

group = "io.matrix"
version = "1.0.0-SNAPSHOT"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        intellijIdea("2025.3.3")
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)
        // Compose/Jewel UI support (bundled in IntelliJ 2025.1+)
        @Suppress("UnstableApiUsage")
        composeUI()

        bundledPlugin("org.jetbrains.idea.maven")
        bundledPlugin("com.intellij.java")
        bundledPlugin("org.jetbrains.plugins.yaml")
        bundledPlugin("com.intellij.modules.json")

        // Jewel Markdown modules (bundled but not included by composeUI)
        bundledModule("intellij.platform.jewel.markdown.core")
        bundledModule("intellij.platform.jewel.markdown.ideLafBridgeStyling")
        bundledModule("intellij.platform.jewel.markdown.extensions.gfmTables")
        bundledModule("intellij.platform.jewel.markdown.extensions.gfmAlerts")
        bundledModule("intellij.platform.jewel.markdown.extensions.gfmStrikethrough")
        bundledModule("intellij.platform.jewel.markdown.extensions.autolink")
    }
    compileOnly("org.projectlombok:lombok:1.18.38")
    annotationProcessor("org.projectlombok:lombok:1.18.38")
    implementation("cn.hutool:hutool-core:5.8.35")
    implementation("com.github.javaparser:javaparser-core:3.27.0")
    implementation("com.github.javaparser:javaparser-symbol-solver-core:3.27.0")
    implementation(project(":plugin-domain"))
    implementation(project(":plugin-infra"))
    implementation(project(":matrix-annotation"))
    implementation(project(":matrix-asn"))
    implementation(project(":matrix-idl"))
    implementation(project(":matrix-gen"))
    implementation(project(":matrix-llm"))
    implementation("dev.langchain4j:langchain4j:1.12.2")
    implementation("dev.langchain4j:langchain4j-open-ai:1.12.2")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.21.1")
    implementation("dev.langchain4j:langchain4j-http-client-okhttp:1.13.0-beta23")
    implementation("dev.langchain4j:langchain4j-skills:1.12.2-beta22") {
        exclude(group = "org.commonmark", module = "commonmark")
    }
    compileOnly("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
    compileOnly("org.jetbrains.kotlinx:kotlinx-serialization-json:1.10.0")
}

tasks {
    // Set the JVM compatibility versions
    withType<JavaCompile> {
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }

    sourceSets {
        main {
            kotlin.srcDirs("src/main/kotlin")
        }
    }
}
