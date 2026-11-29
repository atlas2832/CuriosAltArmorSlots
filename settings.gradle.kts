pluginManagement {
    repositories {
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "AltArmorSlots"

include("common")

fun includeTarget(minecraftVersion: String, loader: String) {
    val projectName = "$minecraftVersion-$loader"
    include(projectName)
    project(":$projectName").projectDir = file("$minecraftVersion/$loader")
}

// Forge 1.20.1 is deliberately on ModDevGradleLegacy.
includeTarget("1.20.1", "forge")

// NeoForge 1.21.1 uses the current ModDevGradle plugin.
includeTarget("1.21.1", "neo")
