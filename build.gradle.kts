plugins {
    kotlin("jvm") version "2.3.21"
    application
    jacoco
}

group = "ie.setu"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    // Source: https://mvnrepository.com/artifact/io.github.oshai/kotlin-logging-jvm
    implementation("io.github.oshai:kotlin-logging-jvm:8.0.4")
    // Source: https://mvnrepository.com/artifact/org.slf4j/slf4j-simple
    implementation("org.slf4j:slf4j-simple:2.0.18")
    // For Streaming XML and JSON objects to files
    implementation("tools.jackson.core:jackson-databind:3.1.4")
    implementation("tools.jackson.module:jackson-module-kotlin:3.1.4")
    implementation("tools.jackson.dataformat:jackson-dataformat-xml:3.1.4")
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass.set("MainKt")
}

// Lets "./gradlew run" read from the keyboard (the app is menu driven)
tasks.run.configure {
    standardInput = System.`in`
}

jacoco {
    toolVersion = "0.8.14"
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
    finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}

// Extra task beyond the labs: fail the build if coverage of the testable code drops too low.
// Main.kt, the console input helpers and the sample data are excluded because they need a keyboard.
tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.test)
    violationRules {
        rule {
            excludes = listOf("MainKt", "utils.UserInputKt", "utils.ValidateInputKt", "data.*")
            limit {
                minimum = "0.70".toBigDecimal()
            }
        }
    }
}

tasks.check {
    dependsOn(tasks.jacocoTestCoverageVerification)
}
