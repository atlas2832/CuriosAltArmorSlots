import java.util.zip.ZipFile
import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Copy
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.wrapper.Wrapper
import org.gradle.kotlin.dsl.withType
import org.gradle.plugins.ide.idea.model.IdeaModel

plugins {
    alias(libs.plugins.moddev) apply false
    alias(libs.plugins.moddev.legacy) apply false
    idea
}

/** Verifies the distributable contents of one loader-specific mod JAR. */
abstract class VerifyModJar : DefaultTask() {
    @get:InputFile
    abstract val jarFile: RegularFileProperty

    @get:Input
    abstract val metadataEntry: Property<String>

    @get:Input
    abstract val expectedModId: Property<String>

    @get:Input
    abstract val requiredEntries: ListProperty<String>

    @TaskAction
    fun verify() {
        val jar = jarFile.get().asFile
        ZipFile(jar).use { zip ->
            requiredEntries.get().forEach { entry ->
                check(zip.getEntry(entry) != null) { "${jar.name} is missing required entry: $entry" }
            }
            val metadata = zip.getInputStream(
                checkNotNull(zip.getEntry(metadataEntry.get())) { "${jar.name} is missing ${metadataEntry.get()}" },
            ).bufferedReader().use { it.readText() }
            check(metadata.contains("modId=\"${expectedModId.get()}\"")) {
                "${jar.name} does not declare modId '${expectedModId.get()}' in ${metadataEntry.get()}"
            }
        }
    }
}

group = providers.gradleProperty("modGroupId").get()
version = providers.gradleProperty("modVersion").get()

tasks.named<Wrapper>("wrapper") {
    distributionType = Wrapper.DistributionType.BIN
}

val modId = providers.gradleProperty("modId")
val modVersion = providers.gradleProperty("modVersion")
val forgeJar = project(":1.20.1-forge").layout.buildDirectory.file(
    modId.zip(modVersion) { id, version -> "libs/$id-1.20.1-forge-$version.jar" },
)
val neoJar = project(":1.21.1-neo").layout.buildDirectory.file(
    modId.zip(modVersion) { id, version -> "libs/$id-1.21.1-neoforge-$version.jar" },
)

val verifyForgeJar = tasks.register<VerifyModJar>("verifyForgeJar") {
    group = "verification"
    description = "Verifies the Forge distributable JAR contents and mod metadata."
    dependsOn(":1.20.1-forge:build")
    jarFile.set(forgeJar)
    metadataEntry.set("META-INF/mods.toml")
    expectedModId.set(modId)
    requiredEntries.set(
        listOf(
            "META-INF/mods.toml",
            "io/github/atlas2832/altarmorslots/CommonConstants.class",
            "io/github/atlas2832/altarmorslots/AltArmorSlotsForge.class",
        ),
    )
}

val verifyNeoForgeJar = tasks.register<VerifyModJar>("verifyNeoForgeJar") {
    group = "verification"
    description = "Verifies the NeoForge distributable JAR contents and mod metadata."
    dependsOn(":1.21.1-neo:build")
    jarFile.set(neoJar)
    metadataEntry.set("META-INF/neoforge.mods.toml")
    expectedModId.set(modId)
    requiredEntries.set(
        listOf(
            "META-INF/neoforge.mods.toml",
            "io/github/atlas2832/altarmorslots/CommonConstants.class",
            "io/github/atlas2832/altarmorslots/AltArmorSlotsNeoForge.class",
        ),
    )
}

val collectModJars = tasks.register<Copy>("collectModJars") {
    group = "distribution"
    description = "Collects verified Forge and NeoForge JARs into build/distributions."
    dependsOn(verifyForgeJar, verifyNeoForgeJar)
    into(layout.buildDirectory.dir("distributions"))
    from(project(":1.20.1-forge").layout.buildDirectory.dir("libs")) {
        include("*.jar")
        into("forge-1.20.1")
    }
    from(project(":1.21.1-neo").layout.buildDirectory.dir("libs")) {
        include("*.jar")
        into("neoforge-1.21.1")
    }
}

tasks.register("buildMods") {
    group = "build"
    description = "Builds, verifies, and collects the distributable mod JARs."
    dependsOn(collectModJars)
}

subprojects {
    group = rootProject.group
    version = rootProject.version

    repositories {
        mavenLocal()
        maven("https://maven.parchmentmc.org")
        maven("https://maven.theillusivec4.top/") {
            name = "Curios"
        }
        mavenCentral()
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
    }

    plugins.withId("idea") {
        extensions.configure<IdeaModel> {
            module {
                isDownloadSources = true
                isDownloadJavadoc = true
            }
        }
    }
}
