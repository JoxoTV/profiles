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

val profilesChecks = tasks.register<Exec>("profilesChecks") {
    group = "verification"
    description = "Runs headless Profiles checks and verifies restored fa70e5a textures."
    dependsOn(":core:compileJava")
    workingDir = projectDir
    commandLine("bash", "scripts/run-checks.sh")
}

tasks.named("test") {
    dependsOn(profilesChecks)
}
