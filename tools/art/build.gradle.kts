plugins {
    java
}

tasks.register<JavaExec>("generate") {
    group = "profiles"
    description = "Draws all textures of the addon and the pictures in the README."
    mainClass = "net.crossprofiles.art.ArtGenerator"
    classpath = sourceSets.main.get().runtimeClasspath
    args(file("../../addon/core/src/main/resources/assets/profiles/textures/gui"), file("../../assets"))
    systemProperty("java.awt.headless", "true")
}
