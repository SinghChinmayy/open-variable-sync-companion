pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { google(); mavenCentral(); maven { url = uri("vendor-sdk/sdk/libs/maven") } } }
rootProject.name = "open-variable-sync-companion"
include(":app", ":sdk")
project(":sdk").projectDir = file("vendor-sdk/sdk")
