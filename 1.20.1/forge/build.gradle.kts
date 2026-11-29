import org.gradle.api.file.DuplicatesStrategy
import org.gradle.api.tasks.bundling.Jar
import org.gradle.language.jvm.tasks.ProcessResources
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withGroovyBuilder

plugins {
    `java-library`
    idea
    id("net.neoforged.moddev.legacyforge")
}

val modId = providers.gradleProperty("modId").get()
val targetMinecraftVersion = libs.versions.minecraft1201.get()
evaluationDependsOn(":common")
val commonMain = project(":common").extensions.getByType<SourceSetContainer>().named("main").get()

base.archivesName.set("$modId-$targetMinecraftVersion-forge")
java.toolchain.languageVersion = JavaLanguageVersion.of(17)
java.withSourcesJar()

// The legacy plugin exposes its version setter dynamically; use the same setter
// that its official Groovy MDK uses, then keep the remaining logic in Kotlin DSL.
extensions.getByName("legacyForge").withGroovyBuilder {
    setProperty("version", "${targetMinecraftVersion}-${libs.versions.forge1201.get()}")
}

legacyForge {
    parchment {
        minecraftVersion = targetMinecraftVersion
        mappingsVersion = libs.versions.parchment1201.get()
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

    // The API alone is not enough: the slot-count clamp mixes into Curios internals, so compile
    // against the full release jar as well. It is SRG-mapped, hence modCompileOnly.
    compileOnly("top.theillusivec4.curios:curios-forge:${libs.versions.curios1201.get()}:api")
    modCompileOnly("top.theillusivec4.curios:curios-forge:${libs.versions.curios1201.get()}")
    // The full release jar is SRG-mapped; modRuntimeOnly lets ModDevGradle remap it for dev runs.
    modRuntimeOnly("top.theillusivec4.curios:curios-forge:${libs.versions.curios1201.get()}")

    // Generates the official -> SRG refmap that Mixin needs at runtime.
    annotationProcessor("org.spongepowered:mixin:${libs.versions.mixin.get()}:processor")
}

// 1.20.1 has no mixin entry in mods.toml, so the config is declared in the JAR manifest for
// production and through --mixin.config for dev runs.
extensions.getByType<net.neoforged.moddevgradle.legacyforge.dsl.MixinExtension>().apply {
    config("curios_alt_armor.mixins.json")
    // Optional Mekanism compat; the config is marked "required": false so its absence is not fatal.
    config("curios_alt_armor.mekanism.mixins.json")
    // Optional AdvancedAE compat; same gating, and the plugin skips it when AdvancedAE is absent.
    config("curios_alt_armor.advancedae.mixins.json")
    // Optional JustDireThings compat; the plugin skips it when JustDireThings is absent.
    config("curios_alt_armor.justdirethings.mixins.json")
    add(sourceSets.main.get(), "curios_alt_armor.refmap.json")
}

val generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {
    val properties = mapOf(
        "minecraft_version_range" to libs.versions.minecraft1201Range.get(),
        "forge_version_range" to libs.versions.forge1201Range.get(),
        "loader_version_range" to libs.versions.forge1201LoaderRange.get(),
        "curios_version_range" to libs.versions.curios1201Range.get(),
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
legacyForge.ideSyncTask(generateModMetadata)

tasks.jar {
    dependsOn(generateModMetadata)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(commonMain.output)
    manifest {
        attributes(
            "MixinConfigs" to "curios_alt_armor.mixins.json,curios_alt_armor.mekanism.mixins.json,curios_alt_armor.advancedae.mixins.json,curios_alt_armor.justdirethings.mixins.json",
        )
    }
}

tasks.named<Jar>("sourcesJar") {
    dependsOn(generateModMetadata, ":common:generateModConstants")
    from(commonMain.allSource)
}
