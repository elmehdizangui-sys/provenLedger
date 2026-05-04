plugins {
    java
}

group = "ez.provenledger"
val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
version = libs.findVersion("provenLedger").get().requiredVersion

repositories {
    mavenCentral()
}

// Common Java configuration
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21)) // Target modern LTS
    }
}

// Common testing configuration
tasks.test {
    useJUnitPlatform()
}

dependencies {
    testImplementation(libs.findLibrary("junit-jupiter").get())
}