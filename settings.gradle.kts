pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "matrix"
include("plugin-domain")
include("plugin-infra")
include("matrix-idl")
include("matrix-asn")
include("matrix-annotation")
include("matrix-gen")
include("matrix-llm")
