// The build file of the LabyMod store starts these tasks here. The addon itself has its own folder.
fun addon(task: String, about: String) = tasks.register<Exec>(task) {
    group = "profiles"
    description = about
    commandLine("bash", "./gradlew", "-p", "addon", task, "--full-stacktrace")
}

val build = addon("build", "Builds and tests the addon.")
addon("test", "Runs the unit tests of the addon.")
addon("checkAddon", "Runs the checks of the LabyMod store.")

addon("createReleaseJar", "Writes the finished addon into build/libs.").configure {
    dependsOn(build)
    doLast {
        copy {
            from("addon/build/libs")
            include("*-release.jar")
            into(layout.buildDirectory.dir("libs"))
        }
    }
}
