plugins {
    `java-library`
    id("com.diffplug.spotless")
}

group = "ez.provenledger"
val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
version = libs.findVersion("provenLedger").get().requiredVersion
val javaVersion = libs.findVersion("java").get().requiredVersion.toInt()

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaVersion))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaVersion)
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}

dependencies {
    testImplementation(libs.findLibrary("junit-jupiter").get())
    testRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())
}

spotless {
    java {
        target("src/*/java/**/*.java")
        googleJavaFormat()
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
    }
}

tasks.named("check") {
    dependsOn(tasks.named("spotlessCheck"))
}

