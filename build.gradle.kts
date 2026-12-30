import net.msrandom.stubs.GenerateStubApi
import org.jetbrains.kotlin.buildtools.api.ExperimentalBuildToolsApi
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version libs.versions.kotlin
    alias(libs.plugins.cloche)
    alias(libs.plugins.mixinmcp.decompile)
}

group = providers.gradleProperty("maven_group").get()
version = providers.gradleProperty("mod_version").get()
val minecraftTarget = providers.gradleProperty("minecraftTarget").getOrElse("1.21.1")
data class GameTarget(
    val api: String, val forge: String, val fabricConfig: String, val forgeConfig: String,
    val upperBound: String,
)

val gameTarget = when (minecraftTarget) {
    "1.20.1" -> GameTarget("0.92.12", "47.4.20", "JHYH0fYB", "53kg5uoF", "1.20.2")
    "1.21.1" -> GameTarget(libs.versions.fabric.api.get(), libs.versions.neoforge.loader.get(), "", "", "1.21.2")
    "26.3" -> GameTarget("0.167.0", "26.3.0.115", "YkOumqzV", "FS7j9uST", "26.3.1")
    "26.4" -> GameTarget("0.169.4", "26.4.0.34-beta", "y3gu5Fw4", "JFuqSmSX", "26.4.1")
    "26.4.1" -> GameTarget("0.170.1", "26.4.1.5-beta", "y3gu5Fw4", "JFuqSmSX", "26.4.2")
    else -> error("Unsupported Minecraft version: $minecraftTarget")
}
val modern = minecraftTarget.startsWith("26.")
val legacy = minecraftTarget == "1.20.1"
val newest = minecraftTarget.startsWith("26.4")
val secondLoader = if (legacy) "forge" else "neoforge"
val gameSources = if (modern) "26.3" else minecraftTarget
val targetSuffix = minecraftTarget.replace(".", "")
val targetJava = if (modern) 25 else if (legacy) 17 else 21
val fabricLoader = if (minecraftTarget == "26.3") "0.19.5" else libs.versions.fabric.loader.get()
val fabricApi = "${gameTarget.api}+$minecraftTarget"
val fabricKotlin = when {
    newest -> "1.14.4+kotlin.2.5.0"
    modern -> "1.14.2+kotlin.2.4.21"
    else -> libs.versions.fabric.language.kotlin.get()
}
val forgeKotlin = when {
    legacy -> "4.13.0"
    newest -> "6.7.0"
    modern -> "6.5.0"
    else -> libs.versions.neoforge.language.kotlin.get()
}
val fzzyFabricArtifact = "maven.modrinth:fzzy-config:${gameTarget.fabricConfig}"
layout.buildDirectory.set(layout.projectDirectory.dir("build/$minecraftTarget"))
val testIncapacitated = providers.gradleProperty("testIncapacitated").isPresent
require(minecraftTarget == "1.21.1" || !testIncapacitated) { "The Incapacitated test dependency is pinned to Minecraft 1.21.1." }

repositories {
    cloche.librariesMinecraft()
    mavenCentral()
    cloche {
        main()
        mavenFabric()
        if (legacy) mavenForge() else {
            mavenNeoforgedMeta()
            mavenNeoforged()
            if (!modern) mavenParchment()
        }
    }
    maven("https://thedarkcolour.github.io/KotlinForForge/")
    maven("https://maven.fzzyhmstrs.me/")
    if (modern || legacy || testIncapacitated) {
        maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
    }
}

cloche {
    metadata {
        modId = "requiem_cinematics"
        name = "Requiem"
        icon = "assets/requiem_cinematics/icon.png"
        description = "Cinematic death, resurrection, and configurable mortality."
        license = "BML-1.1"
        author("pokesmells")
        url = "https://github.com/BareMinimumStudios/requiem"
        sources = "https://github.com/BareMinimumStudios/requiem"
        issues = "https://github.com/BareMinimumStudios/requiem/issues"
        dependencies {
            dependency {
                modId = "minecraft"
                version { start = minecraftTarget; end = gameTarget.upperBound; endExclusive = true }
            }
        }
    }
    common {
        mixins.from("src/$gameSources/resources/requiem_cinematics.mixins.json")
        sourceSet.resources.exclude("requiem_cinematics.mixins.json")
        if (!modern) mappings {
            official()
            if (!legacy) parchment(libs.versions.parchment)
        }
    }
    fabric("fabric:$minecraftTarget") {
        minecraftVersion = minecraftTarget
        loaderVersion = fabricLoader
        includedClient()
        runs { server(); client() }
        dependencies {
            fabricApi(fabricApi.substringBefore('+'))
            modImplementation("net.fabricmc:fabric-language-kotlin:$fabricKotlin")
            if (modern || legacy) modImplementation(fzzyFabricArtifact)
            else modImplementation(libs.fzzy.config.fabric)
            if (testIncapacitated) {
                modImplementation(libs.incapacitated.fabric)
                providers.gradleProperty("incapacitatedNestedMods").orNull?.let { path ->
                    modImplementation(fileTree(path) { include("cardinal-components-*.jar") })
                }
            }
        }
        metadata {
            dependencies {
                dependency { modId = "java"; version(targetJava.toString()) }
                dependency { modId = "fabric-api"; version(fabricApi) }
                dependency { modId = "fabric-language-kotlin"; version(fabricKotlin) }
                dependency { modId = "fzzy_config"; version("0.7.7") }
            }
            entrypoint("main") {
                adapter.set("kotlin")
                value.set("dev.pokesmells.requiem.FabricRequiem")
            }
            entrypoint("client") {
                adapter.set("kotlin")
                value.set("dev.pokesmells.requiem.FabricRequiemClient")
            }
        }
    }
    if (legacy) forge("forge:$minecraftTarget") {
        minecraftVersion = minecraftTarget
        loaderVersion = gameTarget.forge
        runs { server(); client() }
        dependencies {
            modImplementation("thedarkcolour:kotlinforforge:$forgeKotlin")
            modImplementation("maven.modrinth:fzzy-config:${gameTarget.forgeConfig}")
        }
        metadata {
            modLoader = "kotlinforforge"
            loaderVersion { start = forgeKotlin }
            dependencies {
                dependency { modId = "forge"; version(gameTarget.forge) }
                dependency { modId = "kotlinforforge"; version(forgeKotlin) }
                dependency { modId = "fzzy_config"; version("0.7.7") }
            }
        }
    } else neoforge("neoforge:$minecraftTarget") {
        minecraftVersion = minecraftTarget
        loaderVersion = gameTarget.forge
        runs { server(); client() }
        dependencies {
            modImplementation("thedarkcolour:kotlinforforge-neoforge:$forgeKotlin")
            if (modern) modImplementation("maven.modrinth:fzzy-config:${gameTarget.forgeConfig}")
            else modImplementation(libs.fzzy.config.neoforge)
            if (testIncapacitated) modImplementation(libs.incapacitated.neoforge)
        }
        metadata {
            if (modern) withToml {
                val toml = asString()
                val start = toml.indexOf("logoFile =")
                check(start >= 0) { "Cloche did not generate the Requiem icon field." }
                toml.replace(start, start + "logoFile".length, "iconFile")
            }
            modLoader = "kotlinforforge"
            loaderVersion { start = forgeKotlin }
            dependencies {
                dependency { modId = "neoforge"; version(gameTarget.forge) }
                dependency { modId = "kotlinforforge"; version(forgeKotlin) }
                dependency { modId = "fzzy_config"; version("0.7.7") }
            }
        }
    }
}

val adapted = if (legacy || newest) tasks.register<Exec>("adaptMinecraftSources") {
    val base = if (legacy) "1.21.1" else "26.3"
    inputs.dir("src/$base/loaderShared/kotlin")
    inputs.file("scripts/port.py")
    outputs.dir(layout.buildDirectory.dir("adapted"))
    commandLine(if (System.getProperty("os.name").startsWith("Windows")) "python" else "python3",
        "scripts/port.py", minecraftTarget)
} else null

kotlin {
    jvmToolchain(targetJava)
    sourceSets.named("main") {
        // Cloche's common compiler plugin targets the older Kotlin compiler.
        if (modern || legacy) kotlin.setSrcDirs(emptyList<String>())
        else kotlin.srcDir("src/$gameSources/common/kotlin")
    }
    for (loader in listOf("fabric", secondLoader)) {
        sourceSets.named("$loader$targetSuffix") {
            kotlin.srcDirs("src/$loader/$gameSources/kotlin", "src/loaderShared/kotlin")
            if (adapted != null) kotlin.srcDir(adapted)
            kotlin.srcDir(if (newest) "src/26.4/loaderShared/kotlin" else "src/$gameSources/loaderShared/kotlin")
            if (legacy) kotlin.exclude("**/RequiemPackets.kt")
            if (modern || legacy) kotlin.srcDirs("src/main/kotlin", "src/$gameSources/common/kotlin")
        }
    }
    sourceSets.named("test") {
        kotlin.srcDir("src/$gameSources/test/kotlin")
        if (newest) kotlin.srcDir("src/26.4/test/kotlin")
    }
    @OptIn(ExperimentalBuildToolsApi::class, ExperimentalKotlinGradlePluginApi::class)
    compilerVersion.set(if (modern || legacy) libs.versions.kotlin.get() else "2.2.20")
    coreLibrariesVersion = if (modern || legacy) libs.versions.kotlin.get() else "2.2.20"
}

sourceSets.named("main") {
    resources.srcDir("src/$gameSources/resources")
    if (legacy) resources.srcDir("src/1.21.1/resources")
}

tasks.matching { !modern && it.name.startsWith("accessWidenFabric$targetSuffix") }.configureEach {
    dependsOn("generateFabric${targetSuffix}MappingsArtifact")
}
tasks.withType<GenerateStubApi>().configureEach {
    outputDirectory.set(layout.buildDirectory.dir("generated/$name"))
}

dependencies {
    testImplementation(kotlin("test-junit5", "2.2.20"))
    testImplementation(files(sourceSets.named("$secondLoader$targetSuffix").map { it.compileClasspath }))
    if (modern || legacy) testImplementation(files(sourceSets.named("$secondLoader$targetSuffix").map { it.output }))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
}
tasks.withType<Test>().configureEach { useJUnitPlatform() }
if (modern || legacy) {
    tasks.named<KotlinCompile>("compileTestKotlin") {
        compilerOptions.freeCompilerArgs.add(layout.buildDirectory.dir("classes/kotlin/$secondLoader$targetSuffix").map {
            "-Xfriend-paths=${it.asFile.absolutePath}"
        })
    }
}

// Fabric's development loader does not expand the nested libraries in the Modrinth artifact.
if (modern || legacy) {
    val fzzy = configurations.detachedConfiguration(dependencies.create(fzzyFabricArtifact))
    val nested = tasks.register<Sync>("extractFzzyFabricLibraries") {
        from(provider { zipTree(fzzy.singleFile) }) {
            include("META-INF/jars/*.jar")
            eachFile { path = name }
            includeEmptyDirs = false
        }
        into(layout.buildDirectory.dir("fzzy-fabric-libraries"))
    }
    tasks.withType<JavaExec>().matching { it.name.startsWith("runFabric$targetSuffix") }.configureEach {
        dependsOn(nested)
        doFirst {
            val jars = nested.get().destinationDir.listFiles().orEmpty().filter { it.extension == "jar" }
            systemProperty("fabric.addMods", jars.joinToString(File.pathSeparator) { it.absolutePath })
        }
    }
}

tasks.withType<JavaExec>().matching { it.name.startsWith("run") }.configureEach {
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(targetJava)) })
    if (modern && name.endsWith("Client") && providers.gradleProperty("requiemSafeStartup").isPresent) {
        jvmArgs("-XX:ActiveProcessorCount=2")
    }
    workingDir = layout.buildDirectory.dir("run/$name").get().asFile
    doFirst { workingDir.mkdirs() }
}

tasks.withType<Jar>().matching { it.name == "fabric${targetSuffix}Jar" || it.name == "${secondLoader}${targetSuffix}Jar" }.configureEach {
    from("LICENSE") { into("META-INF/licenses") }
}

if (newest) {
    // Keep Fabric's LWJGL core and platform natives on the same Mojang build.
    configurations.matching { it.name.startsWith("fabric$targetSuffix") }.configureEach {
        resolutionStrategy.force("org.lwjgl:lwjgl:3.4.3-mojang")
    }
}

if (legacy) {
    // Forge userdev searches by filename prefix. Prefer the game JAR over client-extra
    // and use Cloche's transformed FML loader on both classpaths.
    tasks.named("writeForge1201LegacyClasspath") {
        val runtime = sourceSets.named("forge1201").get().runtimeClasspath
        val loader = runtime.filter { it.name.startsWith("fmlloader-") }
        inputs.files(loader)
        doLast {
            val classpath = outputs.files.singleFile
            val entries = classpath.readLines().map {
                if (File(it).name.startsWith("fmlloader-")) loader.singleFile.absolutePath else it
            }.sortedBy { File(it).name.contains("client-extra") }
            classpath.writeText(entries.joinToString("\n", postfix = "\n"))
        }
    }
}
