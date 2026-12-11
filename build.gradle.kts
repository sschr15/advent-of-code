@file:OptIn(ExperimentalKotlinGradlePluginApi::class)

import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.powerassert.gradle.PowerAssertCompilationFilter

plugins {
    java
    // if kotlin is so good why isn't there a kotlin 2
    // oh, it's here
    kotlin("jvm") version "2.5.0"
    kotlin("plugin.power-assert") version "2.5.0"
    id("com.sschr15.chekt") version "0.3.2"
    id("com.sschr15.z3kt") version "0.1.0-SNAPSHOT"
    id("com.sschr15.ktasm") version "0.3.0-SNAPSHOT"
    application
}

group = "sschr15"
version = "1.0-SNAPSHOT"

application {
    mainClass = "sschr15.aocsolutions.MainKt"
}

ktasm {
    dumpBytecode = true
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenLocal()
    mavenCentral()
    maven("https://maven.fabricmc.net")
    exclusiveContent { 
        forRepository { maven("https://jitpack.io") }
        filter { includeGroup("com.github.char") }
    }
}

powerAssert {
    functions = listOf("kotlin.assert", "kotlin.require", "kotlin.check")
    compilationFilter = PowerAssertCompilationFilter.ALL
}

kotlin {
    compilerOptions {
        optIn.addAll(listOf( // opting in works around KTIJ-22253 and makes code a slight bit cleaner
            "kotlin.time.ExperimentalTime",
            "kotlin.ExperimentalStdlibApi",
            "kotlin.contracts.ExperimentalContracts",
            "kotlin.experimental.ExperimentalTypeInference",
        ))

        freeCompilerArgs.addAll(
            "-Xcontext-sensitive-resolution", // enums can be referenced by names with a `when` enum condition, and similar
            "-Xreturn-value-checker=full", // warn on unused return values
            "-Xname-based-destructuring=complete", // use new destructuring (name, thing) / [pos1, pos2]
            "-Xcollection-literals", // allow [] syntax anywhere
            "-Xcompanion-blocks-and-extensions", // companion { } and companion fun options
            "-Xeager-lambda-analysis", // what
            "-Xexplicit-context-arguments", // passing context parameters by name
            "-Xfull-value-classes", // better value classes
            "-Xlocal-type-aliases", // typealias my beloved but in function bodies and things
            "-Xstrict-equality-for-structural-classes", // extra warnings from trying to `equals` mutually exclusive types

            "-Xwarning-level=NOTHING_TO_INLINE:disabled",
        )
    }
}

dependencies {
    listOf(
        "stdlib",
        "stdlib-common",
        "stdlib-jdk8",
        "stdlib-jdk7",
        "reflect"
    ).forEach {
        implementation(kotlin(it))
    }
    implementation("org.jetbrains:annotations:26.0.2-1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.7.1")
    implementation("it.unimi.dsi:fastutil:8.5.18")
    implementation("org.jgrapht:jgrapht-core:1.5.2")
    implementation("org.jsoup:jsoup:1.15.3")
//    implementation("com.sschr15.z3kt:z3kt-jvm:0.6.0")
//    implementation(files("com.microsoft.z3.jar"))
//    implementation("com.sschr15.z3kt:z3kt:0.1.0-SNAPSHOT")
    implementation(z3kt.z3)
    implementation("ca.weblite:java-objc-bridge:1.3.0")
    implementation("com.github.hypfvieh:dbus-java-core:5.2.2")
    implementation("com.github.hypfvieh:dbus-java-transport-native-unixsocket:5.2.2")
    implementation("net.bytebuddy:byte-buddy:1.18.7")
    implementation("net.bytebuddy:byte-buddy-agent:1.18.17")
    compileOnly("com.github.char:Koffee:3a78d8a437")
    testImplementation(kotlin("test"))
}

configurations.configureEach {
    resolutionStrategy.cacheDynamicVersionsFor(10, "seconds")
}

tasks {
    compileKotlin {
        // force recompile
//        outputs.upToDateWhen { false }
//        outputs.cacheIf { false }
    }

    val benchmark by registering(JavaExec::class) {
        group = "application"
        description = "Run SolutionTimer, benchmarking every solution"
        mainClass = "sschr15.aocsolutions.SolutionTimer"
        classpath = sourceSets["main"].runtimeClasspath
    }

    test {
        useJUnitPlatform()
    }
}
