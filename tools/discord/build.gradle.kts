plugins {
    java
}

dependencies {
    implementation("com.google.code.gson:gson:2.13.2")
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

sourceSets.main.get().java {
    // The emojis of the server are the ones from the addon.
    srcDir("../../addon/core/src/main/java")
    include("net/crossprofiles/discord/**", "net/crossprofiles/core/shared/**")
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<JavaExec>("setup") {
    group = "profiles"
    description = "Sets up the Discord server. The bot has to be on it, and DISCORD_TOKEN holds its token."
    mainClass = "net.crossprofiles.discord.DiscordSetup"
    classpath = sourceSets.main.get().runtimeClasspath
    args(file("../../assets"), file("../../addon/core/src/main/resources/assets/profiles/textures/gui"))
    systemProperty("java.awt.headless", "true")
}
