import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

plugins {
    id("org.jetbrains.kotlin.multiplatform") version "2.3.0-RC"
    id("maven-publish")
}

kotlin {
    jvm()
    
    js {
        nodejs()
    }
    
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        nodejs()
    }

    macosArm64()
}

group = "org.example.project.lib"
version = "0.0.1"

project.extensions.configure(KotlinMultiplatformExtension::class.java) {
    compilerOptions {
        // Here we use KGP 2.3.0-RC. And we want it to produce the klibs compatible with Kotlin 2.2.x
        // see https://youtrack.jetbrains.com/issue/KT-76131
        languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_2)
        apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_2)
        freeCompilerArgs.add("-XXLanguage:+ExportKlibToOlderAbiVersion")
    }
}

// According to https://youtrack.jetbrains.com/issue/KT-76131, we should force an older stdlib too,
// but currently K/JS and K/Wasm report an error for compiler and stdlib versions mismatch:
// e: The Kotlin/JS standard library has an older version (2.2.21-release-469) than the compiler (2.3.0-RC). Such a configuration is not supported.
// So we will force the version in the app module.

//project.configurations.configureEach {
//    resolutionStrategy.eachDependency {
//        if (requested.group == "org.jetbrains.kotlin" && requested.name.startsWith("kotlin-stdlib")) {
//            useVersion("2.2.21")
//        }
//    }
//}