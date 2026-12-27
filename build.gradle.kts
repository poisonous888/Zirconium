plugins {
    id("net.fabricmc.fabric-loom")
    kotlin("jvm")
    `maven-publish`
    idea
}

idea {
    module {
        isDownloadSources = true
        isDownloadJavadoc = true
    }
}

//group = property("maven_group") as String
version = property("mod_version") as String

repositories {
    google()
    mavenCentral()
    maven("https://jitpack.io")
    maven("https://api.modrinth.com/maven")
    maven("https://pkgs.dev.azure.com/djtheredstoner/DevAuth/_packaging/public/maven/v1")
}

dependencies {
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    implementation("net.fabricmc:fabric-loader:${property("loader_version")}")
    implementation("net.fabricmc:fabric-language-kotlin:${property("fabric_kotlin_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")

    //localRuntime("me.djtheredstoner:DevAuth-fabric:${property("devauth_version")}")
    implementation("com.github.stivais:Commodore:${property("commodore_version")}")
    implementation("maven.modrinth:rrls:${property("rrls_version")}")
    
    implementation("com.github.odtheking:odinFabric:${property("odin_version")}")
    //implementation(files("libs/${File("libs").listFiles()?.get(0)?.name}"))
    //swap to local if jitpack breaks again
}

loom {
    accessWidenerPath = rootProject.file("src/main/resources/zcon.accesswidener")
    runConfigs.named("client") {
        generateRunConfig.set(true)
        jvmArguments.addAll(
            "-Dmixin.debug.export=true",
            "-Dfabric.log.disableAnsi=false",
            "-XX:StackShadowPages=32",
            "-XX:+AllowEnhancedClassRedefinition",
            "-XX:+IgnoreUnrecognizedVMOptions",
        )
    }

    runConfigs.named("server") {
        generateRunConfig.set(false)
    }
}

kotlin {
    jvmToolchain(25)
    compilerOptions {
        freeCompilerArgs.add("-Xlambdas=class")
    }
}

java {
    withSourcesJar()
}

//afterEvaluate {
//    loom.runs.named("client") {
//        jvmArguments.add("-javaagent:${configurations.compileClasspath.get().find { it.name.contains("sponge-mixin") }}")
//    }
//}

tasks {
    processResources {
        val props = mapOf(
            "version" to version,
            "minecraft_version" to project.property("minecraft_version"),
            "loader_version" to project.property("loader_version"),
            "odin_version" to project.property("odin_version")
        )
        
        inputs.properties(props)
        
        filesMatching("fabric.mod.json") {
            expand(props)
        }
    }

    compileJava {
        options.release = 25
        options.encoding = "UTF-8"
        options.compilerArgs.addAll(listOf("-Xlint:deprecation", "-Xlint:unchecked"))
    }
}

base {
    archivesName.set(project.property("mod_name") as String)
}

fabricApi {
    configureDataGeneration {
        client = true
    }
}