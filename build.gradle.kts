plugins {
    kotlin("jvm") version "2.5.0-RC2"
}

sourceSets {
    main {
        kotlin.srcDir("src")
    }
}

tasks {
    wrapper {
        gradleVersion = "9.9.3"
    }
}

kotlin {
    jvmToolchain(27)
}
