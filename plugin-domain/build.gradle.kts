plugins {
    id("java")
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
    implementation("cn.hutool:hutool-core:5.8.35")
    implementation("com.squareup.retrofit2:converter-jackson:2.11.0") {
        exclude("com.fasterxml.jackson.module", module= "jackson-module-kotlin")
    }
    implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-yaml:2.11.0")
    implementation("org.mapstruct:mapstruct:1.6.2")
    compileOnly("org.projectlombok:lombok:1.18.38")
    annotationProcessor("org.projectlombok:lombok:1.18.38")
    annotationProcessor("org.mapstruct:mapstruct-processor:1.6.2")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    implementation(project(":matrix-asn"))
    implementation(project(":matrix-gen"))
    implementation(project(":matrix-annotation"))
}

tasks.test {
    useJUnitPlatform()
}
