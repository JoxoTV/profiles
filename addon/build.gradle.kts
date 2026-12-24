plugins {
    id("net.labymod.labygradle")
    id("net.labymod.labygradle.addon")
}

val versions = providers.gradleProperty("net.labymod.minecraft-versions").get().split(";")

group = "net.crossprofiles"
version = providers.environmentVariable("VERSION").getOrElse("1.0.0")

labyMod {
    defaultPackageName = "net.crossprofiles"

    minecraft {
        registerVersion(versions.toTypedArray()) {
            runs {
                getByName("client") {
                    // Set to true to log in with a Minecraft account while developing.
                    // devLogin = true
                }
            }
        }
    }

    addonInfo {
        namespace = "profiles"
        displayName = "Profiles"
        author = "Joxo"
        description = "Cross-server player profiles with coins, daily streaks, rep, comments, and unlockable UI frames."
        minecraftVersion = "*"
        version = rootProject.version.toString()
    }
}

// Tests that run without the game. The compiler takes the tested classes straight from the source folder.
val compileUnitTests = tasks.register<JavaCompile>("compileUnitTests") {
    source("tests")
    classpath = files()
    options.sourcepath = files("core/src/main/java")
    options.compilerArgs.add("-implicit:class")
    options.encoding = "UTF-8"
    options.release = 21
    destinationDirectory = layout.buildDirectory.dir("unit-tests")
    inputs.dir("core/src/main/java")
}

val profilesUnitTest = tasks.register<JavaExec>("profilesUnitTest") {
    group = "verification"
    description = "Runs the unit tests that do not need the LabyMod client."
    classpath = files(compileUnitTests)
    mainClass = "net.crossprofiles.core.ProfilesUnitTests"
    systemProperty("java.awt.headless", "true")
    systemProperty("profiles.textures", file("core/src/main/resources/assets/profiles/textures/gui"))
}

tasks.named("test") {
    dependsOn(profilesUnitTest)
}

subprojects {
    plugins.apply("net.labymod.labygradle")
    plugins.apply("net.labymod.labygradle.addon")

    group = rootProject.group
    version = rootProject.version

    extensions.findByType(JavaPluginExtension::class.java)?.apply {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}
