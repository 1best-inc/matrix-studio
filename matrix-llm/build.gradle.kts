plugins {
    id("java")
    id("maven-publish")
    id("org.jetbrains.kotlin.jvm") version "2.3.10"
    id("org.jetbrains.kotlin.plugin.serialization") version "2.3.10"
}

group = "io.matrix"
version = "1.0.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("dev.langchain4j:langchain4j:1.12.2")
    implementation("dev.langchain4j:langchain4j-mcp:1.12.2-beta22")
    implementation("dev.langchain4j:langchain4j-open-ai:1.12.2") {
        exclude(group = "dev.langchain4j", module = "langchain4j-http-client-jdk")
    }
    implementation("dev.langchain4j:langchain4j-skills:1.12.2-beta22") {
        exclude(group = "org.commonmark", module = "commonmark")
    }
    implementation("com.fasterxml.jackson.core:jackson-databind:2.21.1")
    implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-yaml:2.21.1")
    compileOnly("com.fasterxml.jackson.module:jackson-module-kotlin:2.21.1")
    implementation("org.slf4j:slf4j-api:2.0.13")
    compileOnly("org.projectlombok:lombok:1.18.38")
    annotationProcessor("org.projectlombok:lombok:1.18.38")
    implementation("org.bsc.langgraph4j:langgraph4j-langchain4j:1.8.9") {
        exclude(group = "org.commonmark", module = "commonmark")
    }
    implementation("org.bsc.langgraph4j:langgraph4j-core:1.8.9")
    implementation("dev.langchain4j:langchain4j-agentic:1.12.2-beta22")
    implementation("dev.langchain4j:langchain4j-agentic-patterns:1.12.2-beta22")
    implementation("dev.langchain4j:langchain4j-agentic-a2a:1.12.2-beta22")
//    implementation("dev.langchain4j:langchain4j-embeddings-bge-small-zh-v15:1.12.2-beta22")
    implementation("org.mapdb:mapdb:3.1.0")
//    implementation("dev.langchain4j:langchain4j-embeddings:1.12.2-beta22")
//    implementation("dev.langchain4j:langchain4j-community-jvector:1.12.2-beta22")
    compileOnly("org.jetbrains.kotlin:kotlin-stdlib:2.3.20")
    compileOnly("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    compileOnly("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
    compileOnly("org.commonmark:commonmark:0.26.0")
    
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.3.20")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    testImplementation("org.commonmark:commonmark:0.26.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
    testImplementation("org.slf4j:slf4j-simple:2.0.13")
    testImplementation("dev.langchain4j:langchain4j-http-client-okhttp:1.13.0-beta23")
    testImplementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.21.1")
}

tasks {
    // Set the JVM compatibility versions
    withType<JavaCompile> {
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }
    
    test {
        useJUnitPlatform()
        failOnNoDiscoveredTests = false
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
