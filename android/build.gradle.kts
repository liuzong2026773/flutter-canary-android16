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
// Kotlin 编译默认跟 JDK 走（CI 是 JDK 21），Kotlin 2.x 会报
// "Inconsistent JVM Target Compatibility" 而失败。把所有模块
// （App + 全部插件）的 Java/Kotlin 编译目标统一到 17。
// 注意：不能用 subprojects afterEvaluate（:app 已被评估，会抛错），
// 改用 tasks.withType + configureEach，在任务实现时再统一覆盖。
subprojects {
    tasks.withType<org.gradle.api.tasks.compile.JavaCompile>().configureEach {
        sourceCompatibility = "17"
        targetCompatibility = "17"
    }
    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
        compilerOptions.jvmTarget.set(
            org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17,
        )
    }
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}
