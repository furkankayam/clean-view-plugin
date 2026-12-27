plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.2.20"
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "io.github.furkankayam.cleanview"
version = "0.1.4"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        // The IDE this plugin is compiled against. It only uses stable platform APIs,
        // so it also loads on older IDEs (see sinceBuild) and on every JetBrains IDE.
        intellijIdea("2025.3")
    }
}

kotlin {
    jvmToolchain(21)
    // Without this Kotlin generates overrides for every default method of the platform interfaces.
    compilerOptions.freeCompilerArgs.add("-jvm-default=no-compatibility")
}

intellijPlatform {
    buildSearchableOptions = false
    pluginConfiguration {
        id = "io.github.furkankayam.clean-view"
        name = "Clean View"
        version = project.version.toString()
        vendor {
            name = "furkankayam"
            url = "https://github.com/furkankayam"
        }
        ideaVersion {
            sinceBuild = "233"
            untilBuild = provider { null }
        }
    }
}
