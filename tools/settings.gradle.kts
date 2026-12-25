rootProject.name = "profiles-tools"

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

include("art", "discord", "preview", "site", "updater")
