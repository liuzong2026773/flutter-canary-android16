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
// （App + 全部插件）统一到 Java 17 / Kotlin JVM 17。
subprojects {
    afterEvaluate {
        extensions.findByType<com.android.build.gradle.BaseExtension>()?.let {
            it.compileOptions.sourceCompatibility = JavaVersion.VERSION_17
            it.compileOptions.targetCompatibility = JavaVersion.VERSION_17
        }
        extensions.findByType<org.jetbrains.kotlin.gradle.dsl.KotlinAndroidExtension>()?.let {
            it.compilerOptions.jvmTarget.set(
                org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17,
            )
        }
    }
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}
