plugins {
    java
}

sourceSets.main.get().java {
    // Frames, badges, prices, and texts come from the addon, so the website always shows the current ones.
    srcDir("../../addon/core/src/main/java")
    srcDir("../preview/src/main/java")
    include("net/crossprofiles/site/**", "net/crossprofiles/core/shared/**", "net/crossprofiles/preview/Translations.java")
}

val art = configurations.create("art")

dependencies {
    art(project(":art"))
}

// The landscapes, frames, and buttons of the website are drawn while it is built.
val pictures = layout.buildDirectory.dir("pictures")

val draw = tasks.register<JavaExec>("draw") {
    group = "profiles"
    description = "Draws the pictures that only the website needs."
    mainClass = "net.crossprofiles.art.SitePictures"
    systemProperty("java.awt.headless", "true")
    classpath = art
    outputs.dir(pictures)
    args(pictures.get().asFile)
}

tasks.register<JavaExec>("generate") {
    group = "profiles"
    description = "Writes the website into build/site."
    dependsOn(draw)
    mainClass = "net.crossprofiles.site.SiteGenerator"
    systemProperty("java.awt.headless", "true")
    classpath = sourceSets.main.get().runtimeClasspath
    args(file("../../addon/core/src/main/resources/assets/profiles"), file("../../assets"), file("../../store/pictures"), pictures.get().asFile, file("team.json"), layout.buildDirectory.dir("site").get().asFile)
}
