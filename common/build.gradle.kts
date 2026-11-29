import org.gradle.api.tasks.Copy

plugins {
    `java-library`
    idea
}

val modId = rootProject.providers.gradleProperty("modId").get()
val generatedJavaDir = layout.buildDirectory.dir("generated/sources/modConstants/java")

// Keep the annotation ID and generated metadata in sync when modId changes.
val generateModConstants = tasks.register<Copy>("generateModConstants") {
    inputs.property("modId", modId)
    from("src/main/templates")
    into(generatedJavaDir)
    expand("mod_id" to modId)
}

sourceSets.main {
    java.srcDir(generatedJavaDir)
}

tasks.named("compileJava") {
    dependsOn(generateModConstants)
}

java.toolchain.languageVersion = JavaLanguageVersion.of(17)

base.archivesName.set("$modId-common")
