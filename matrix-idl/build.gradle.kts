plugins {
    id("java")
    id("maven-publish")
    id("antlr")
}

group = "io.matrix"
version = "1.0.0-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
    mavenLocal()
}

dependencies {
    // 使用compileOnly，运行时由IDEA提供
    compileOnly("org.slf4j:slf4j-api:1.7.36")
    implementation("com.google.guava:guava:32.1.3-jre")
    antlr("org.antlr:antlr4:4.13.2") {
        exclude("com.ibm.icu", "icu4j")
    }
    implementation("org.antlr:antlr4-runtime:4.13.2")
    compileOnly("org.projectlombok:lombok:1.18.38")
    annotationProcessor("org.projectlombok:lombok:1.18.38")

    implementation("com.fasterxml.jackson.core:jackson-databind:2.21.1")
    implementation(project(":matrix-asn"))
    implementation(project(":matrix-annotation"))

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("com.google.guava:guava:32.1.3-jre")
    testImplementation("org.slf4j:slf4j-simple:2.0.13")
}

tasks.test {
    useJUnitPlatform()
}

tasks.generateGrammarSource {
    source = fileTree("src/main/antlr") {
        include("**/*.g4")
    }
    outputDirectory = file("$buildDir/generated-sources/antlr/io/matrix/avro/idl")
    arguments.addAll(listOf("-visitor", "-package", "io.matrix.avro.idl"))
}

// 配置源集以包含生成的源码
sourceSets {
    main {
        java {
            srcDir("$buildDir/generated-sources/antlr")
        }
    }
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            groupId = "io.matrix"
            artifactId = "matrix-idl"
            version = "1.0-SNAPSHOT"
            from(components["java"])
        }
    }
}
