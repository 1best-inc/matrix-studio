plugins {
    id("java")
    id("maven-publish")
}

group = "io.matrix"
version = "1.0.0-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

repositories {
    mavenCentral()
    mavenLocal()
}

dependencies {
    compileOnly("org.projectlombok:lombok:1.18.38")
    annotationProcessor("org.projectlombok:lombok:1.18.38")
    implementation(project(":matrix-annotation"))
    implementation("com.fasterxml.jackson.core:jackson-databind:2.21.1")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            groupId = "io.matrix"
            artifactId = "matrix-asn"
            version = "1.0-SNAPSHOT"
            from(components["java"])
        }
    }
}
