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
}

tasks.jar {
    archiveFileName = "Profiles-Update.jar"
    manifest.attributes("Main-Class" to "net.crossprofiles.updater.Updater")
}
