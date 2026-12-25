plugins {
    java
}

sourceSets.main.get().java {
    // Frames, badges, prices, and texts come from the addon, so the website always shows the current ones.
    srcDir("../../addon/core/src/main/java")
    srcDir("../preview/src/main/java")
    include("net/crossprofiles/site/**", "net/crossprofiles/core/shared/**", "net/crossprofiles/preview/Translations.java")
}

tasks.register<JavaExec>("generate") {
    group = "profiles"
    description = "Writes the website into build/site."
    mainClass = "net.crossprofiles.site.SiteGenerator"
    systemProperty("java.awt.headless", "true")
    classpath = sourceSets.main.get().runtimeClasspath
    args(file("../../addon/core/src/main/resources/assets/profiles"), file("../../assets"), file("../../store"), file("../../team.json"), layout.buildDirectory.dir("site").get().asFile)
}
