import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import kotlin.jvm.java

plugins {
    id("org.jetbrains.kotlin.multiplatform") version "2.2.21"
}

kotlin {
    jvm()
    
    js {
        nodejs()
        binaries.executable()
    }
    
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        nodejs()
        binaries.executable()
    }

    macosArm64() {
        binaries {
            executable() {
                entryPoint = "org.example.project.main"
            }
        }
    }
    
    sourceSets {
        commonMain.dependencies {
            // Here we simulate a situation when a newer stdlib comes from a transitive dependency
            implementation("org.example.project.lib:lib:0.0.1")
        }
    }
}


project.extensions.configure(KotlinMultiplatformExtension::class.java) {
    compilerOptions {
        // skip prerelase check because `lib` is using -XXLanguage:+ExportKlibToOlderAbiVersion
        freeCompilerArgs.add("-Xskip-prerelease-check")
    }
}

// We substitute the kotlin-stdlib version here, because `lib` brings a transitive dependency on a newer stdlib (newer ABI)
project.configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains.kotlin" && requested.name.startsWith("kotlin-stdlib")) {
            useVersion("2.2.21")
        }
    }
}