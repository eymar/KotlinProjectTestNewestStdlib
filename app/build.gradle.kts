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
            implementation("org.jetbrains.kotlin:kotlin-stdlib:2.3.0-RC")
//            implementation("org.example.project.lib:lib:0.0.1")
        }
    }
}


project.extensions.configure(KotlinMultiplatformExtension::class.java) {
    compilerOptions {
        // skip prerelase check because `lib` is using -XXLanguage:+ExportKlibToOlderAbiVersion
        freeCompilerArgs.add("-Xskip-prerelease-check")

        languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_3)
        apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_3)
    }
}

//project.configurations.configureEach {
//    resolutionStrategy.eachDependency {
//        if (requested.group == "org.jetbrains.kotlin" && requested.name.startsWith("kotlin-stdlib")) {
//            useVersion("2.2.21")
//        }
//    }
//}