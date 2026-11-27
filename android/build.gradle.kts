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
// 写法要点：
// - 不能用无保护的 subprojects afterEvaluate：Flutter 的插件加载器会提前
//   评估个别模块，对已评估的模块调 afterEvaluate 会直接抛错；
//   所以先判 state.executed，已评估的直接改配置，未评估的走 afterEvaluate；
// - 只改任务级 JavaCompile 不够（校验读的是 compileOptions 里的值），
//   必须改 compileOptions 本身；
// - Kotlin 目标改任务级 compilerOptions（已验证生效，21→17）；
// - AGP 9 下用 CommonExtension（BaseExtension 已弃用）。
subprojects {
    if (state.executed) {
        extensions.findByType<com.android.build.api.dsl.CommonExtension>()?.let {
            it.compileOptions.sourceCompatibility = JavaVersion.VERSION_17
            it.compileOptions.targetCompatibility = JavaVersion.VERSION_17
        }
    } else {
        afterEvaluate {
            extensions.findByType<com.android.build.api.dsl.CommonExtension>()?.let {
                it.compileOptions.sourceCompatibility = JavaVersion.VERSION_17
                it.compileOptions.targetCompatibility = JavaVersion.VERSION_17
            }
        }
    }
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
