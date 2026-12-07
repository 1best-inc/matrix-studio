plugins {
    id("java")
    id("maven-publish")
}

group = "io.matrix"
version = "1.0.0-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
}

dependencies {
    compileOnly("org.projectlombok:lombok:1.18.38")
    annotationProcessor("org.projectlombok:lombok:1.18.38")
    implementation(project(":matrix-asn"))
    implementation(project(":matrix-idl"))
    implementation("com.github.javaparser:javaparser-core:3.27.0")
    implementation("com.github.javaparser:javaparser-symbol-solver-core:3.27.0")
    implementation("cn.hutool:hutool-core:5.8.35")
    compileOnly("org.apache.velocity:velocity-engine-core:2.3")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.apache.velocity:velocity-engine-core:2.3")
    testImplementation("com.fasterxml.jackson.dataformat:jackson-dataformat-yaml:2.17.2")
    testImplementation("com.fasterxml.jackson.core:jackson-databind:2.17.2")
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            groupId = "io.matrix"
            artifactId = "matrix-gen"
            version = "1.0-SNAPSHOT"
            from(components["java"])
        }
    }
}
