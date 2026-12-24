plugins {
    java
}

dependencies {
    implementation("com.google.code.gson:gson:2.13.2")
    implementation("org.xerial:sqlite-jdbc:3.50.3.0")
    runtimeOnly("org.slf4j:slf4j-nop:2.0.17")
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

sourceSets.main {
    // The rules of the game are the same classes that the addon uses.
    java.srcDir("../addon/core/src/main/java")
    java.include("net/crossprofiles/backend/**", "net/crossprofiles/core/shared/**")
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 21
    options.encoding = "UTF-8"
    options.compilerArgs.add("-Xlint:all")
}

tasks.test {
    useJUnitPlatform()
}

// One file with everything inside: java -jar build/libs/profiles-backend.jar
tasks.jar {
    archiveFileName = "profiles-backend.jar"
    manifest.attributes("Main-Class" to "net.crossprofiles.backend.Main", "Enable-Native-Access" to "ALL-UNNAMED")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(configurations.runtimeClasspath.map { files -> files.map { if (it.isDirectory) it else zipTree(it) } })
    exclude("META-INF/*.SF", "META-INF/*.RSA", "META-INF/*.DSA", "**/module-info.class")
}
