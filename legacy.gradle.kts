plugins {
    kotlin("jvm") version libs.versions.kotlin
    id("earth.terrarium.cloche") version "0.19.13"
}
val minecraftTarget = "1.20.1"
val javaVersion = 17
val fabricLoaderVersion = libs.versions.fabric.loader.get()
val fabricApiVersion = "0.92.12+1.20.1"
val fabricKotlinVersion = libs.versions.fabric.language.kotlin.get()
val forgeVersion = "47.4.20"
val kotlinForForgeVersion = "4.13.0"
group = providers.gradleProperty("maven_group").get()
version = providers.gradleProperty("mod_version").get()
layout.buildDirectory.set(layout.projectDirectory.dir("build/legacy"))

repositories {
    cloche.librariesMinecraft()
    mavenCentral()
    cloche { main(); mavenFabric(); mavenForge() }
    maven("https://thedarkcolour.github.io/KotlinForForge/") { content { includeGroup("thedarkcolour") } }
}
cloche {
    metadata {
        modId = "remnant"
        name = "Remnant"
        description = "Keeps registered player data available while players are offline."
        license = "BML-1.1"
        icon = "assets/remnant/icon.png"

        author {
            name = "karuzumi"
            contact = "https://github.com/karuzumi"
        }

        url = "https://github.com/BareMinimumStudios/remnant"
        sources = "https://github.com/BareMinimumStudios/remnant"
        issues = "https://github.com/BareMinimumStudios/remnant/issues"

        dependencies {
            dependency {
                modId = "minecraft"
                version {
                    start = minecraftTarget
                    end = "1.20.2"
                    endExclusive = true
                }
            }
        }
    }

    common {
        mappings { official() }
    }
    fabric("fabric:$minecraftTarget") {
        minecraftVersion = minecraftTarget
        loaderVersion = fabricLoaderVersion
        includedClient()
        runs { server(); client() }
        dependencies {
            fabricApi(fabricApiVersion.substringBefore('+'))
            modImplementation("net.fabricmc:fabric-language-kotlin:$fabricKotlinVersion")
        }
        metadata {
            dependencies {
                dependency { modId = "java"; version(javaVersion.toString()) }
                dependency { modId = "fabric-api"; version(fabricApiVersion) }
                dependency { modId = "fabric-language-kotlin"; version(fabricKotlinVersion) }
            }
            entrypoint("main") {
                value.set("net.bms.remnant.RemnantFabricEntrypoint")
                adapter.set("kotlin")
            }
        }
    }
    forge("forge:$minecraftTarget") {
        minecraftVersion = minecraftTarget
        loaderVersion = forgeVersion
        runs { server(); client() }
        dependencies {
            modImplementation("thedarkcolour:kotlinforforge:$kotlinForForgeVersion")
        }
        metadata {
            modLoader = "kotlinforforge"
            loaderVersion { start = kotlinForForgeVersion }
            blurLogo = false
            dependencies {
                dependency { modId = "forge"; version(forgeVersion) }
                dependency { modId = "kotlinforforge"; version(kotlinForForgeVersion) }
            }
        }
    }
}
tasks.matching { it.name.startsWith("accessWidenFabric1201") }.configureEach {
    dependsOn("generateFabric1201MappingsArtifact")
}

// Adapt the saved-data and NBT APIs. The checked-in 1.21.1 sources stay untouched.
val legacySources = tasks.register<Sync>("legacySources") {
    inputs.file("legacy.gradle.kts")
    from("src/main/kotlin")
    into(layout.buildDirectory.dir("generated/legacy"))
    filesMatching("**/OfflinePlayer.kt") {
        filter { line: String ->
            line.replace("import net.minecraft.nbt.NbtAccounter", "")
                .replace("NbtIo.readCompressed(file.toPath(), NbtAccounter.unlimitedHeap())", "NbtIo.readCompressed(file)")
        }
    }
    filesMatching("**/LedgerCache.kt") {
        filter { line: String ->
            line.replace("import net.minecraft.core.HolderLookup", "")
                .replace("import net.minecraft.util.datafix.DataFixTypes", "")
                .replace("Factory(::LedgerCache, ::load, DataFixTypes.LEVEL)", "::load, ::LedgerCache")
                .replace(", provider: HolderLookup.Provider", "")
        }
    }
}
kotlin {
    jvmToolchain(javaVersion)
    sourceSets.named("main") { kotlin.setSrcDirs(emptyList<String>()) }
    sourceSets.named("fabric1201") {
        kotlin.srcDirs(legacySources, "src/fabric/1.21.1/main/kotlin")
    }
    sourceSets.named("forge1201") {
        kotlin.srcDir(legacySources)
    }
}
tasks.withType<ProcessResources>().configureEach { from("LICENSE") }
tasks.named<ProcessResources>("processForge1201Resources") { from("src/legacy/pack.mcmeta") }

// Cloche remaps fmlloader for the bootstrap layer. Forge's legacy classpath
// must reference that same JAR instead of discovering a second fmlloader module.
tasks.named("writeForge1201LegacyClasspath") {
    val loader = sourceSets["forge1201"].runtimeClasspath.filter { it.name.startsWith("fmlloader-") }
    inputs.files(loader)
    doLast {
        val list = outputs.files.singleFile
        val mapped = loader.singleFile
        // Forge looks up the game by prefix. Both jars match, so put resources last.
        val paths = list.readLines().sortedBy { it.endsWith("-client-extra.jar") }
        list.writeText(paths.joinToString("\n") {
            if (file(it).name.startsWith("fmlloader-")) mapped.absolutePath else it
        })
    }
}
