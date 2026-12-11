plugins {
    id("net.fabricmc.fabric-loom") version "1.19.7"
}

version = providers.gradleProperty("mod.version").get()
group = providers.gradleProperty("mod.group").get()
base.archivesName = providers.gradleProperty("mod.id").get()

repositories {
    // Puzzles Lib 26.4 fork build from GitHub releases, until upstream publishes 26.4.
    // The Fabric jar bundles Common, so a single artifact is enough.
    exclusiveContent {
        forRepository {
            ivy("https://github.com/Redllamaaa/puzzles-lib/releases/download") {
                patternLayout { artifact("v[revision]-26.4.x/puzzleslib-v[revision]-mc26.4.x+fabric.jar") }
                metadataSources { artifact() }
            }
        }
        filter { includeGroup("fuzs.puzzleslib") }
    }
    maven("https://raw.githubusercontent.com/Fuzss/modresources/main/maven/")
    maven("https://api.modrinth.com/maven")
    maven("https://maven.terraformersmc.com/releases/")
    maven("https://maven.miros.love/")
}

val minecraftVersion = providers.gradleProperty("minecraft_version").get()

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")

    implementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")
    implementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")
    implementation("fuzs.puzzleslib:puzzleslib-fabric:${providers.gradleProperty("puzzleslib_version").get()}")
    // Puzzles Lib's Ivy artifact carries no POM, so its required runtime mod is declared here.
    implementation("fuzs.forgeconfigapiport:forgeconfigapiport-fabric:26.4.1")
    implementation("fuzs.forgeconfigapiport:forgeconfigapiport-common-neoforgeapi:26.4.1")
    compileOnly("maven.modrinth:yacl:${providers.gradleProperty("yacl_version").get()}")
    compileOnly("com.terraformersmc:modmenu:${providers.gradleProperty("modmenu_version").get()}")
    compileOnly("com.hiword9:mim:${providers.gradleProperty("mim_version").get()}")
}

loom {
    accessWidenerPath.set(file("src/main/resources/easyanvils.classtweaker"))

    runs {
        configureEach {
            ideConfigGenerated(true)
        }

        named("client") {
            client()
        }

        named("server") {
            server()
        }
    }

    mods {
        create("easyanvils") {
            sourceSet(sourceSets.main.get())
        }
    }
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
    withSourcesJar()
}

sourceSets.main {
    resources.srcDir("src/generated/resources")
}

tasks.processResources {
    inputs.property("version", project.version)
    inputs.property("minecraft_version", minecraftVersion)
    filesMatching("fabric.mod.json") {
        expand("version" to project.version, "minecraft_version" to minecraftVersion)
    }
}
