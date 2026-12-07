plugins {
    id("java-library")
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
    api("com.squareup.retrofit2:retrofit:3.0.0")
    api("com.squareup.retrofit2:converter-jackson:3.0.0") {
        exclude("com.fasterxml.jackson.module", module= "jackson-module-kotlin")
    }
    implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-yaml:2.17.0")
    implementation("org.mapstruct:mapstruct:1.6.2")
    compileOnly("org.projectlombok:lombok:1.18.38")

    testImplementation("com.squareup.retrofit2:retrofit-mock:2.11.0")
    annotationProcessor("org.projectlombok:lombok:1.18.38")
    annotationProcessor("org.mapstruct:mapstruct-processor:1.6.2")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.mockito:mockito-core:5.14.2")

    implementation(project(":matrix-asn"))
    implementation(project(":matrix-idl"))
    implementation(project(":plugin-domain"))
}

tasks.test {
    useJUnitPlatform()
}
