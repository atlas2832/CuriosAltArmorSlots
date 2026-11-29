import org.gradle.api.file.DuplicatesStrategy
import org.gradle.api.tasks.bundling.Jar
import org.gradle.language.jvm.tasks.ProcessResources
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withGroovyBuilder

plugins {
    `java-library`
    idea
    id("net.neoforged.moddev")
}

val modId = providers.gradleProperty("modId").get()
val targetMinecraftVersion = libs.versions.minecraft1211.get()
evaluationDependsOn(":common")
val commonMain = project(":common").extensions.getByType<SourceSetContainer>().named("main").get()

base.archivesName.set("$modId-$targetMinecraftVersion-neoforge")
java.toolchain.languageVersion = JavaLanguageVersion.of(21)
java.withSourcesJar()

// Use the plugin's dynamic version setter so it cannot be confused with Project.version.
extensions.getByName("neoForge").withGroovyBuilder {
    setProperty("version", libs.versions.neo1211.get())
}

neoForge {
    parchment {
        minecraftVersion = targetMinecraftVersion
        mappingsVersion = libs.versions.parchment1211.get()
    }
    runs {
        create("client") { client() }
        create("server") { server(); programArgument("--nogui") }
        create("data") {
            data()
            programArguments.addAll(
                "--mod", modId, "--all",
                "--output", file("src/generated/resources").absolutePath,
                "--existing", file("src/main/resources").absolutePath,
            )
        }
    }
    mods {
        create(modId) {
            sourceSet(commonMain)
            sourceSet(sourceSets.main.get())
        }
    }
}

dependencies {
    implementation(project(":common"))

    // NeoForge mods are not reobfuscated, so the published jars can be used as-is.
    // The full jar is required because the slot-count clamp mixes into Curios internals.
    compileOnly("top.theillusivec4.curios:curios-neoforge:${libs.versions.curios1211.get()}:api")
    compileOnly("top.theillusivec4.curios:curios-neoforge:${libs.versions.curios1211.get()}")
    runtimeOnly("top.theillusivec4.curios:curios-neoforge:${libs.versions.curios1211.get()}")
}

val generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {
    val properties = mapOf(
        "minecraft_version_range" to libs.versions.minecraft1211Range.get(),
        "neo_version" to libs.versions.neo1211.get(),
        "loader_version_range" to libs.versions.neo1211LoaderRange.get(),
        "curios_version_range" to libs.versions.curios1211Range.get(),
        "mod_id" to modId,
        "mod_name" to providers.gradleProperty("modName").get(),
        "mod_version" to providers.gradleProperty("modVersion").get(),
        "mod_license" to providers.gradleProperty("modLicense").get(),
        "mod_authors" to providers.gradleProperty("modAuthors").get(),
        "mod_description" to providers.gradleProperty("modDescription").get(),
    )
    inputs.properties(properties)
    expand(properties)
    from("src/main/templates")
    into(layout.buildDirectory.dir("generated/modMetadata"))
}

sourceSets.main.get().resources.srcDir(generateModMetadata)
neoForge.ideSyncTask(generateModMetadata)

tasks.jar {
    dependsOn(generateModMetadata)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(commonMain.output)
}

tasks.named<Jar>("sourcesJar") {
    dependsOn(generateModMetadata, ":common:generateModConstants")
    from(commonMain.allSource)
}
