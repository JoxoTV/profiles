tasks.register<Exec>("build") {
    group = "build"
    description = "Builds the Profiles addon."
    workingDir = file("addon")
    commandLine("bash", "./gradlew", "build", "--full-stacktrace")
}

tasks.register<Exec>("createReleaseJar") {
    group = "build"
    description = "Creates the Profiles release jar for the Laby Client."
    dependsOn("build")
    workingDir = file("addon")
    commandLine("bash", "./gradlew", "createReleaseJar")
    doLast {
        copy {
            from("addon/build/libs")
            include("*-release.jar")
            into(layout.buildDirectory.dir("libs"))
        }
    }
}

tasks.register<Exec>("checkAddon") {
    group = "verification"
    description = "Runs the LabyMod addon store checks."
    workingDir = file("addon")
    commandLine("bash", "./gradlew", "checkAddon")
}

tasks.register<Exec>("test") {
    group = "verification"
    description = "Runs the Profiles addon headless checks."
    workingDir = file("addon")
    commandLine("bash", "./gradlew", "test")
}
