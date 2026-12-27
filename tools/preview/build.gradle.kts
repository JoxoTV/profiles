plugins {
    java
}

sourceSets.main.get().java {
    // The real profile screen without the classes that need the game.
    srcDir("../../addon/core/src/main/java")
    include("net/crossprofiles/preview/**", "net/crossprofiles/core/shared/**", "net/crossprofiles/core/ui/page/**", "net/crossprofiles/core/client/CommentDate.java")
    for (name in listOf("BioLayout", "CardIntro", "CardPet", "CardScenery", "CardSize", "CommentOrder", "EmojiText", "FriendRow", "GuiSlots", "MenuItem", "Painter", "ProfileEditState", "ProfilePalette", "ProfileView", "ProfileWindows", "ShopArt", "Surface", "TextDraft", "TextWrap", "WindowSlots")) {
        include("net/crossprofiles/core/ui/$name.java")
    }
}

sourceSets.main.get().resources {
    // The places of the things that the animals wear.
    srcDir("../../addon/core/src/main/resources")
    include("assets/profiles/pets.txt")
}

// Both need -Pclient=<minecraft client jar>, which has the font and the skins.
fun render(name: String, main: String, about: String, vararg outputs: File) = tasks.register<JavaExec>(name) {
    group = "profiles"
    description = about
    mainClass = "net.crossprofiles.preview.$main"
    classpath = sourceSets.main.get().runtimeClasspath
    args(file("../../addon/core/src/main/resources/assets/profiles"), providers.gradleProperty("client").getOrElse(""), *outputs)
    systemProperty("java.awt.headless", "true")
    systemProperty("pages", providers.gradleProperty("pages").getOrElse("all"))
}

render("render", "ProfilePreview", "Renders the profile screen in many states.", layout.buildDirectory.dir("images").get().asFile)
render("pages", "PagePreview", "Renders the pages that open instead of the card.", layout.buildDirectory.dir("pages").get().asFile)
render("store", "StorePictures", "Draws the pictures for the LabyMod store and the README.", file("../../store/pictures"), file("../../assets"), file("../site/build/pictures")).configure {
    dependsOn(":site:draw")
}
