plugins {
    java
}

sourceSets.main.get().java {
    // The real profile screen without the classes that need the game.
    srcDir("../../addon/core/src/main/java")
    include("net/crossprofiles/preview/**", "net/crossprofiles/core/shared/**", "net/crossprofiles/core/client/CommentDate.java")
    for (name in listOf("BioEditSession", "BioLayout", "GuiSlots", "Painter", "ProfileEditState", "ProfilePalette", "ProfileView", "ShopArt", "Surface", "TextWrap")) {
        include("net/crossprofiles/core/ui/$name.java")
    }
}

tasks.register<JavaExec>("render") {
    group = "profiles"
    description = "Renders the profile screen to PNG files. Needs -Pclient=<minecraft client jar>, which has the font and the skins."
    mainClass = "net.crossprofiles.preview.ProfilePreview"
    classpath = sourceSets.main.get().runtimeClasspath
    args(file("../../addon/core/src/main/resources/assets/profiles"), providers.gradleProperty("client").getOrElse(""), layout.buildDirectory.dir("images").get().asFile)
    systemProperty("java.awt.headless", "true")
}
