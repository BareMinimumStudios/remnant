import java.util.Properties
import org.jetbrains.kotlin.buildtools.api.ExperimentalBuildToolsApi
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    kotlin("jvm") version "2.4.10"
    id("earth.terrarium.cloche") version "0.19.13"
}

group = "net.bms.remnant"
val modProperties = Properties().apply { file("../gradle.properties").inputStream().use { load(it) } }
version = modProperties.getProperty("mod_version")

val mc = providers.gradleProperty("minecraftTarget").getOrElse("26.3")
require(mc in setOf("26.3", "26.4", "26.4.1"))
val laterVersion = mc != "26.3"
val suffix = mc.replace(".", "")
val commandVersion = if (laterVersion) "26.4" else "26.3"
val apiVersion = if (mc == "26.4.1") "0.170.1" else if (laterVersion) "0.169.4" else "0.167.0"
val neo = if (mc == "26.4.1") "26.4.1.5-beta" else if (laterVersion) "26.4.0.34-beta" else "26.3.0.115"
val kff = if (laterVersion) "6.6.0" else "6.5.0"

repositories {
    mavenCentral()
    cloche {
        librariesMinecraft()
        main()
        mavenFabric()
        mavenNeoforgedMeta()
        mavenNeoforged()
    }
    maven("https://thedarkcolour.github.io/KotlinForForge/")
}

cloche {
    metadata {
        modId = "remnant"
        name = "Remnant"
        description = modProperties.getProperty("mod_description")
        license = "BML-1.1"
        icon = "assets/remnant/icon.png"
        author("karuzumi")
        url = "https://github.com/BareMinimumStudios/remnant"
        dependencies {
            dependency { modId = "minecraft"; version { start = mc; end = if (mc == "26.4.1") "26.4.2" else "$mc.1"; endExclusive = true } }
        }
    }
    fabric("fabric:$mc") {
        minecraftVersion = mc
        loaderVersion = if (laterVersion) "0.20.1" else "0.19.5"
        includedClient()
        runs { server() }
        dependencies {
            fabricApi(apiVersion)
            modImplementation("net.fabricmc:fabric-language-kotlin:1.14.2+kotlin.2.4.21")
        }
        metadata {
            dependencies {
                dependency { modId = "java"; version("25") }
                dependency { modId = "fabric-api"; version("$apiVersion+$mc") }
                dependency { modId = "fabric-language-kotlin"; version("1.14.2+kotlin.2.4.21") }
            }
            entrypoint("main") {
                adapter.set("kotlin")
                value.set("net.bms.remnant.RemnantFabricEntrypoint")
            }
        }
    }
    neoforge("neoforge:$mc") {
        minecraftVersion = mc
        loaderVersion = neo
        runs { server() }
        dependencies {
            modImplementation("thedarkcolour:kotlinforforge-neoforge:$kff")
        }
        metadata {
            withToml {
                val toml = asString()
                val index = toml.indexOf("logoFile =")
                check(index >= 0)
                toml.replace(index, index + "logoFile".length, "iconFile")
            }
            modLoader = "kotlinforforge"
            loaderVersion { start = kff }
            dependencies {
                dependency { modId = "neoforge"; version(neo) }
                dependency { modId = "kotlinforforge"; version(kff) }
            }
        }
    }
}

kotlin {
    jvmToolchain(25)
    sourceSets.named("main") { kotlin.setSrcDirs(emptyList<String>()) }
    for (loader in listOf("fabric", "neoforge")) {
        sourceSets.named("$loader$suffix") {
            kotlin.srcDirs("src/common/kotlin", "src/$loader/kotlin", "src/$commandVersion/kotlin")
        }
    }
    @OptIn(ExperimentalBuildToolsApi::class, ExperimentalKotlinGradlePluginApi::class)
    compilerVersion.set("2.4.10")
    coreLibrariesVersion = "2.4.10"
}

sourceSets.named("main") { resources.srcDir("../src/main/resources") }
tasks.withType<ProcessResources>().matching { it.name.endsWith("Resources") && it.name != "processResources" }.configureEach {
    from("../LICENSE")
}
tasks.withType<JavaExec>().matching { it.name.startsWith("run") }.configureEach {
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(25)) })
    workingDir = layout.buildDirectory.dir("run/$name").get().asFile
    standardInput = System.`in`
    if (name.endsWith("Server")) args("nogui")
    doFirst { workingDir.mkdirs() }
}

// Exercise each target's mapped command API without launching a game server.
val commandTestLibs = configurations.create("commandTestLibs")
dependencies {
    add(commandTestLibs.name, "org.mockito:mockito-core:5.20.0")
}
val commandTest = tasks.register("commandTest") { group = "verification" }
for (loader in listOf("fabric", "neoforge")) {
    val target = sourceSets.getByName("$loader$suffix")
    // Use vanilla Minecraft to bootstrap the dispatcher. Patched NeoForge classes
    // require a live FML loader. Test the actual compiled output of each target.
    val testClasspath = target.output + sourceSets["fabric$suffix"].compileClasspath + commandTestLibs
    val compile = tasks.register<JavaCompile>("compile${loader.replaceFirstChar { it.uppercase() }}CommandTest") {
        source("src/commandTest/java", "src/commandTest/$commandVersion")
        classpath = testClasspath
        destinationDirectory.set(layout.buildDirectory.dir("commandTest/$loader/$mc"))
        javaCompiler.set(javaToolchains.compilerFor { languageVersion.set(JavaLanguageVersion.of(25)) })
        options.compilerArgs.add("-proc:none")
    }
    val run = tasks.register<JavaExec>("${loader}CommandTest") {
        classpath = files(compile) + testClasspath
        mainClass.set("CommandTest")
        javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(25)) })
        workingDir = layout.buildDirectory.dir("commandTest/$loader/$mc").get().asFile
    }
    commandTest.configure { dependsOn(run) }
}

tasks.named("check") { dependsOn(commandTest) }
