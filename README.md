# Testing `ExportKlibToOlderAbiVersion` option

## Description

There are 2 modules in this project:

- Module `lib` is built using Kotlin 2.3.x with `-XXLanguage:+ExportKlibToOlderAbiVersion` and `-language-version 2.2`
- Module `app` uses Kotlin 2.2.21 and depends on `lib`

Since those 2 modules use a different Kotlin version, they can't be "enabled" simultaneously. 
Go to [settings.gradle.kts](settings.gradle.kts) to enable one of them.


## Steps to run the `app`

- In [settings.gradle.kts](settings.gradle.kts) disable `:app` and enable `:lib`
- Run `./gradlew :lib:publishToMavenLocal`
- Disable `:lib` and enable `:app` in [settings.gradle.kts](settings.gradle.kts)
- Run `./gradlew :app:build` to compile the executables


- To run k/js on node: `./gradlew :app:jsNodeDevelopmentRun`
- To run k/wasm on node: `./gradlew :app:wasmJsNodeDevelopmentRun`
- To run on macosArm64: `./gradlew :app:runDebugExecutableMacosArm64`
- To run on jvm: `./gradlew :app:jvmRun -DmainClass=org.example.project.MainKt --quiet`

## The workarounds

### To be compatible with older Kotlin versions `lib` must not depend on the newer kotlin-stdlib. 

But Kotlin checks do not allow using an older stdlib with the newer Kotlin:
```
e: The Kotlin/JS standard library has an older version (2.2.21-release-469) than the compiler (2.3.0-RC). Such a configuration is not supported.
```

And setting `apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_2)` doesn't help right now. 

At the same time, `:app` Kotlin 2.2.x can't consume the kotlin-stdlib 2.3.x. 
That's why `:app` forces the kotlin-stdlib version in [build.gradle.kts](./app/build.gradle.kts)
Such a workaround is OK while `:lib` or any other dependency does not call any kotlin-stdlib API available only in newer versions. 