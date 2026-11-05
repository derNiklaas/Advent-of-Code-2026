plugins {
    kotlin("jvm") version "2.4.21"
}

group = "de.derniklaas"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("tools.aqua:z3-turnkey:4.14.1") // we hate linear algebra over here
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
}