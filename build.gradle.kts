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
require(minecraftTarget in setOf("1.21.1", "26.3")) { "Unsupported Minecraft version: $minecraftTarget" }
val modern = minecraftTarget == "26.3"
val targetSuffix = minecraftTarget.replace(".", "")
val targetJava = if (modern) 25 else 21
val fabricLoader = if (modern) "0.19.5" else libs.versions.fabric.loader.get()
val fabricApi = if (modern) "0.167.0+26.3" else "${libs.versions.fabric.api.get()}+1.21.1"
val fabricKotlin = if (modern) "1.14.2+kotlin.2.4.21" else libs.versions.fabric.language.kotlin.get()
val neoforgeLoader = if (modern) "26.3.0.115" else libs.versions.neoforge.loader.get()
val neoforgeKotlin = if (modern) "6.5.0" else libs.versions.neoforge.language.kotlin.get()
val fzzyFabricArtifact = "maven.modrinth:fzzy-config:YkOumqzV"
val fzzyFabric = if (modern) "0.7.7+fix3+26.3" else libs.versions.fzzy.fabric.get()
val fzzyNeoforge = if (modern) "0.7.7+fix3+26.3+neoforge" else libs.versions.fzzy.neoforge.get()
val testIncapacitated = providers.gradleProperty("testIncapacitated").isPresent
require(!modern || !testIncapacitated) { "The Incapacitated test dependency is pinned to Minecraft 1.21.1." }

repositories {
    mavenCentral()
    cloche {
        librariesMinecraft()
        main()
        mavenFabric()
        mavenNeoforgedMeta()
        mavenNeoforged()
        mavenParchment()
    }
    maven("https://thedarkcolour.github.io/KotlinForForge/")
    maven("https://maven.fzzyhmstrs.me/")
    if (modern || testIncapacitated) {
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
        dependencies {
            dependency {
                modId = "minecraft"
                version { start = minecraftTarget; end = if (modern) "26.3.1" else "1.21.2"; endExclusive = true }
            }
        }
    }
    common {
        mixins.from("src/$minecraftTarget/resources/requiem_cinematics.mixins.json")
        sourceSet.resources.exclude("requiem_cinematics.mixins.json")
        if (!modern) mappings {
            official()
            parchment(libs.versions.parchment)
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
            if (modern) modImplementation(fzzyFabricArtifact)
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
                dependency { modId = "fzzy_config"; version(fzzyFabric) }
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
    neoforge("neoforge:$minecraftTarget") {
        minecraftVersion = minecraftTarget
        loaderVersion = neoforgeLoader
        runs { server(); client() }
        dependencies {
            modImplementation("thedarkcolour:kotlinforforge-neoforge:$neoforgeKotlin")
            if (modern) modImplementation("maven.modrinth:fzzy-config:FS7j9uST")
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
            loaderVersion { start = neoforgeKotlin }
            dependencies {
                dependency { modId = "neoforge"; version(neoforgeLoader) }
                dependency { modId = "kotlinforforge"; version(neoforgeKotlin) }
                dependency { modId = "fzzy_config"; version(fzzyNeoforge) }
            }
        }
    }
}

kotlin {
    jvmToolchain(targetJava)
    sourceSets.named("main") {
        // Cloche's common compiler plugin targets the older Kotlin compiler.
        if (modern) kotlin.setSrcDirs(emptyList<String>())
        else kotlin.srcDir("src/$minecraftTarget/common/kotlin")
    }
    for (loader in listOf("fabric", "neoforge")) {
        sourceSets.named("$loader$targetSuffix") {
            kotlin.srcDirs("src/$loader/$minecraftTarget/kotlin", "src/loaderShared/kotlin",
                "src/$minecraftTarget/loaderShared/kotlin")
            if (modern) kotlin.srcDirs("src/main/kotlin", "src/$minecraftTarget/common/kotlin")
        }
    }
    sourceSets.named("test") { kotlin.srcDir("src/$minecraftTarget/test/kotlin") }
    @OptIn(ExperimentalBuildToolsApi::class, ExperimentalKotlinGradlePluginApi::class)
    compilerVersion.set(if (modern) libs.versions.kotlin.get() else "2.2.20")
    coreLibrariesVersion = if (modern) libs.versions.kotlin.get() else "2.2.20"
}

sourceSets.named("main") { resources.srcDir("src/$minecraftTarget/resources") }

tasks.matching { !modern && it.name.startsWith("accessWidenFabric1211") }.configureEach {
    dependsOn("generateFabric1211MappingsArtifact")
}
tasks.withType<GenerateStubApi>().configureEach {
    outputDirectory.set(layout.buildDirectory.dir("generated/$name"))
}

dependencies {
    testImplementation(kotlin("test-junit5", "2.2.20"))
    testImplementation(files(sourceSets.named("neoforge$targetSuffix").map { it.compileClasspath }))
    if (modern) testImplementation(files(sourceSets.named("neoforge$targetSuffix").map { it.output }))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
}
tasks.withType<Test>().configureEach { useJUnitPlatform() }
if (modern) {
    tasks.named<KotlinCompile>("compileTestKotlin") {
        compilerOptions.freeCompilerArgs.add(layout.buildDirectory.dir("classes/kotlin/neoforge$targetSuffix").map {
            "-Xfriend-paths=${it.asFile.absolutePath}"
        })
    }
}

// Fabric's development loader does not expand the nested libraries in the Modrinth artifact.
if (modern) {
    val fzzy = configurations.detachedConfiguration(dependencies.create(fzzyFabricArtifact))
    val nested = tasks.register<Sync>("extractFzzyFabricLibraries") {
        from(provider { zipTree(fzzy.singleFile) }) {
            include("META-INF/jars/*.jar")
            eachFile { path = name }
            includeEmptyDirs = false
        }
        into(layout.buildDirectory.dir("fzzy-fabric-libraries"))
    }
    tasks.withType<JavaExec>().matching { it.name.startsWith("runFabric263") }.configureEach {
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

tasks.withType<Jar>().matching { it.name == "fabric${targetSuffix}Jar" || it.name == "neoforge${targetSuffix}Jar" }.configureEach {
    from("LICENSE") { into("META-INF/licenses") }
}
