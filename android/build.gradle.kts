allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

val newBuildDir: Directory =
    rootProject.layout.buildDirectory
        .dir("../../build")
        .get()
rootProject.layout.buildDirectory.value(newBuildDir)

subprojects {
    val newSubprojectBuildDir: Directory = newBuildDir.dir(project.name)
    project.layout.buildDirectory.value(newSubprojectBuildDir)
}
subprojects {
    project.evaluationDependsOn(":app")
}

// tflite_flutter 的 Android 插件只设了 Java 11，没设 Kotlin 目标，
// Kotlin 编译默认跟 JDK 21，Kotlin 2.x 校验报 Java/Kotlin 目标不一致。
// 其它模块（App 与其余插件）本来就是一致的，所以只把 tflite_flutter 的
// Kotlin 目标改成 11，跟它自己的 Java 11 对齐。
// 注意：compileOptions 对已评估的模块是 finalized 的，改了会直接抛错，
// 所以不要碰 compileOptions，只改 Kotlin 这边（任务级设置已验证生效）。
subprojects {
    if (project.path == ":tflite_flutter") {
        tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
            compilerOptions.jvmTarget.set(
                org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11,
            )
        }
    }
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}
