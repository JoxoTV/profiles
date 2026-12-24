plugins {
    java
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
    // Without windows, nobody has to click anything away.
    systemProperty("java.awt.headless", "true")
}

tasks.jar {
    archiveFileName = "Profiles-Update.jar"
    manifest.attributes("Main-Class" to "net.crossprofiles.updater.Updater")
}
