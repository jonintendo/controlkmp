import java.util.Properties
import kotlin.apply

plugins {
    alias(libs.plugins.kotlinMultiplatform)
   // alias(libs.plugins.androidKotlinMultiplatformLibrary)
   // alias(libs.plugins.androidLint)
    alias(libs.plugins.androidLibrary)
    id("maven-publish")
}

group = "com.jonintendo"
version = "0.0.1"

kotlin {
    androidTarget {
        publishLibraryVariants("release")
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        }
    }


    jvm{


    }
    // For iOS targets, this is also where you should
    // configure native binary output. For more information, see:
    // https://kotlinlang.org/docs/multiplatform-build-native-binaries.html#build-xcframeworks

    // A step-by-step guide on how to include this library in an XCode
    // project can be found here:
    // https://developer.android.com/kotlin/multiplatform/migrate
    val xcfName = "sharedKit"

    iosArm64 {
        binaries.framework {
            baseName = xcfName
        }
    }

    iosSimulatorArm64 {
        binaries.framework {
            baseName = xcfName
        }
    }

    // Source set declarations.
    // Declaring a target automatically creates a source set with the same name. By default, the
    // Kotlin Gradle Plugin creates additional source sets that depend on each other, since it is
    // common to share sources between related targets.
    // See: https://kotlinlang.org/docs/multiplatform-hierarchy.html
    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.kotlin.stdlib)
                // Add KMP dependencies here
            }
        }

        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
            }
        }

        androidMain {
            dependencies {
                // Add Android-specific dependencies here. Note that this source set depends on
                // commonMain by default and will correctly pull the Android artifacts of any KMP
                // dependencies declared in commonMain.
            }
        }

        iosMain {
            dependencies {
                // Add iOS-specific dependencies here. This a source set created by Kotlin Gradle
                // Plugin (KGP) that each specific iOS target (e.g., iosX64) depends on as
                // part of KMP’s default source set hierarchy. Note that this source set depends
                // on common by default and will correctly pull the iOS artifacts of any
                // KMP dependencies declared in commonMain.
            }
        }
    }

}


tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

// ---------------------------------------------------------------------------
// Desktop (JVM) native libraries: build SDL3 + "main" with CMake for the
// current OS and pack the resulting .dll / .so / .dylib files into the JVM jar.
//
//   ./gradlew :shared:buildNativeDesktop   (also runs automatically with the JVM build)
//
// Optional overrides (gradle.properties, local.properties or -P on the command line):
//   native.cmake=<path to cmake executable>
//   native.buildType=Release|Debug|RelWithDebInfo
// ---------------------------------------------------------------------------
val osName = System.getProperty("os.name").lowercase()
val isWindows = osName.contains("win")
val isMac = osName.contains("mac")

val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun nativeProp(name: String): String? =
    providers.gradleProperty(name).orNull ?: localProps.getProperty(name)

val nativeSrcDir = file("src/commonMain/jni")
val nativeCmakeBuildDir = layout.buildDirectory.dir("native/cmake").get().asFile
val nativeCmakeOutDir = layout.buildDirectory.dir("native/out").get().asFile
val nativeBuildType = nativeProp("native.buildType") ?: "Release"

/** Locates cmake: explicit property -> PATH -> Visual Studio bundled -> Android SDK bundled. */
fun findCmake(): String {
    val exe = if (isWindows) "cmake.exe" else "cmake"

    nativeProp("native.cmake")?.let { return it }

    System.getenv("PATH").orEmpty().split(File.pathSeparator)
        .map { File(it, exe) }
        .firstOrNull { it.isFile }
        ?.let { return it.absolutePath }

    if (isWindows) {
        val vswhere = File(System.getenv("ProgramFiles(x86)") ?: "C:\\Program Files (x86)",
            "Microsoft Visual Studio\\Installer\\vswhere.exe")
        if (vswhere.isFile) {
            val vsPath = providers.exec {
                commandLine(vswhere.absolutePath, "-latest", "-products", "*", "-property", "installationPath")
                isIgnoreExitValue = true
            }.standardOutput.asText.get().trim()
            val vsCmake = File(vsPath, "Common7\\IDE\\CommonExtensions\\Microsoft\\CMake\\CMake\\bin\\cmake.exe")
            if (vsPath.isNotEmpty() && vsCmake.isFile) return vsCmake.absolutePath
        }
    }

    // Android Studio and Xcode don't inherit the shell's PATH, so look where Homebrew and CMake.app install it.
    if (isMac) {
        listOf("/opt/homebrew/bin/cmake", "/usr/local/bin/cmake", "/Applications/CMake.app/Contents/bin/cmake")
            .firstOrNull { File(it).isFile }
            ?.let { return it }
    }

    val sdkDir = localProps.getProperty("sdk.dir") ?: System.getenv("ANDROID_HOME") ?: System.getenv("ANDROID_SDK_ROOT")
    sdkDir?.let { File(it, "cmake") }
        ?.listFiles()
        ?.sortedByDescending { it.name }
        ?.map { File(it, "bin/$exe") }
        ?.firstOrNull { it.isFile }
        ?.let { return it.absolutePath }

    return exe // let Exec fail with a clear "cmake not found" error
}
val cmakeExe = findCmake()

val configureNativeDesktop by tasks.registering(Exec::class) {
    group = "native"
    description = "Configures the CMake project for the desktop JNI libraries."
    inputs.files(fileTree(nativeSrcDir) { include("**/CMakeLists.txt", "**/*.cmake") })
    outputs.file(File(nativeCmakeBuildDir, "CMakeCache.txt"))

    // find_package(JNI) uses JAVA_HOME; point it at the JDK running Gradle.
    environment("JAVA_HOME", System.getProperty("java.home"))

    val out = nativeCmakeOutDir.absolutePath.replace('\\', '/')
    commandLine(
        cmakeExe,
        "-S", nativeSrcDir.absolutePath,
        "-B", nativeCmakeBuildDir.absolutePath,
        "-DCMAKE_BUILD_TYPE=$nativeBuildType",
        "-DSDL_TEST_LIBRARY=OFF",
        "-DSDL_TESTS=OFF",
        "-DSDL_EXAMPLES=OFF",
        // Put every DLL/.so/.dylib in one folder (also for multi-config generators like Visual Studio).
        "-DCMAKE_RUNTIME_OUTPUT_DIRECTORY=$out",
        "-DCMAKE_LIBRARY_OUTPUT_DIRECTORY=$out",
        "-DCMAKE_RUNTIME_OUTPUT_DIRECTORY_${nativeBuildType.uppercase()}=$out",
        "-DCMAKE_LIBRARY_OUTPUT_DIRECTORY_${nativeBuildType.uppercase()}=$out",
        // Let libmain find libSDL3 next to it on Linux/macOS.
        if (isMac) "-DCMAKE_BUILD_RPATH=@loader_path" else "-DCMAKE_BUILD_RPATH=\$ORIGIN",
    )
}

val compileNativeDesktop by tasks.registering(Exec::class) {
    group = "native"
    description = "Compiles SDL3 and the JNI library for the current OS."
    dependsOn(configureNativeDesktop)
    inputs.dir(nativeSrcDir).withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.property("buildType", nativeBuildType)
    outputs.dir(nativeCmakeOutDir)
    commandLine(cmakeExe, "--build", nativeCmakeBuildDir.absolutePath, "--config", nativeBuildType, "--parallel")
}

// The desktop libraries are packed inside this module's JVM jar, under
// natives/<os>-<arch>/, next to an index.txt that lists them. NativeBridge.jvm.kt
// unpacks them to a temp folder and loads them, so an app that depends on
// :shared (or on its published jar) needs no java.library.path setup.
val nativeOsArch = run {
    val os = when {
        isWindows -> "windows"
        isMac -> "macos"
        else -> "linux"
    }
    val arch = when (val a = System.getProperty("os.arch").lowercase()) {
        "amd64", "x86_64" -> "x64"
        "aarch64", "arm64" -> "arm64"
        else -> a
    }
    "$os-$arch"
}
val nativeResourcesDir = layout.buildDirectory.dir("native/resources").get().asFile

val buildNativeDesktop by tasks.registering(Sync::class) {
    group = "native"
    description = "Builds the desktop native libraries and stages them as JVM resources."
    dependsOn(compileNativeDesktop)
    val target = File(nativeResourcesDir, "natives/$nativeOsArch")
    from(nativeCmakeOutDir) {
        include("*.dll", "*.so", "*.so.*", "*.dylib")
    }
    into(target)
    doLast {
        val names = target.listFiles { f -> f.isFile && f.name != "index.txt" }!!.map { it.name }.sorted()
        File(target, "index.txt").writeText(names.joinToString("\n"))
    }
}

kotlin.sourceSets.named("jvmMain") {
    resources.srcDir(files(nativeResourcesDir).builtBy(buildNativeDesktop))
}

// ---------------------------------------------------------------------------
// iOS native library: build SDL3 as a static library with CMake and embed it in
// the cinterop klib, so an app that depends on this module needs no SDL setup in
// Xcode. Runs automatically with the iOS build.
//
// Needs macOS with Xcode and CMake 3.24+. On other systems these tasks are
// disabled and Kotlin can't build the iOS klibs; desktop and Android still work.
// ---------------------------------------------------------------------------
val sdlSrcDir = File(nativeSrcDir, "SDL")

mapOf(
    kotlin.iosArm64() to "iphoneos",
    kotlin.iosSimulatorArm64() to "iphonesimulator",
).forEach { (iosTarget, sdk) ->
    val suffix = iosTarget.name.replaceFirstChar { it.uppercase() }
    val sdlBuildDir = layout.buildDirectory.dir("native/ios/$sdk").get().asFile
    val sdlStaticLib = File(sdlBuildDir, "libSDL3.a")

    val configureSdl = tasks.register<Exec>("configureSdl$suffix") {
        group = "native"
        description = "Configures the SDL3 static library for $sdk."
        enabled = isMac
        inputs.files(fileTree(sdlSrcDir) { include("**/CMakeLists.txt", "**/*.cmake", "**/*.in") })
        outputs.file(File(sdlBuildDir, "CMakeCache.txt"))
        commandLine(
            cmakeExe,
            "-S", sdlSrcDir.absolutePath,
            "-B", sdlBuildDir.absolutePath,
            "-G", "Unix Makefiles",
            "-DCMAKE_BUILD_TYPE=Release",
            "-DCMAKE_SYSTEM_NAME=iOS",
            "-DCMAKE_OSX_SYSROOT=$sdk",
            "-DCMAKE_OSX_ARCHITECTURES=arm64",
            "-DCMAKE_OSX_DEPLOYMENT_TARGET=14.0",
            "-DSDL_STATIC=ON",
            "-DSDL_SHARED=OFF",
            "-DSDL_TEST_LIBRARY=OFF",
            "-DSDL_EXAMPLES=OFF",
            "-DSDL_INSTALL=OFF",
        )
    }

    val buildSdl = tasks.register<Exec>("buildSdl$suffix") {
        group = "native"
        description = "Compiles the SDL3 static library for $sdk."
        enabled = isMac
        dependsOn(configureSdl)
        inputs.dir(sdlSrcDir).withPathSensitivity(PathSensitivity.RELATIVE)
        outputs.file(sdlStaticLib)
        commandLine(cmakeExe, "--build", sdlBuildDir.absolutePath, "--parallel")
    }

    val sdl3 = iosTarget.compilations.getByName("main").cinterops.create("sdl3") {
        definitionFile.set(file("src/nativeInterop/cinterop/sdl3.def"))
        includeDirs(File(sdlSrcDir, "include"))
        extraOpts("-libraryPath", sdlBuildDir.absolutePath)
    }
    tasks.named(sdl3.interopProcessingTaskName) {
        dependsOn(buildSdl)
        // Embed the library again whenever SDL is rebuilt.
        inputs.files(sdlStaticLib)
    }
}

android {
    namespace = "com.control.sdl"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        //applicationId = "com.example.jnitests"
        minSdk = libs.versions.android.minSdk.get().toInt()

        externalNativeBuild {
            cmake {
                // Passes optional arguments to CMake.
                arguments.addAll(listOf("-DANDROID_ARM_NEON=TRUE", "-DANDROID_TOOLCHAIN=clang"))

                // Sets a flag to enable format macro constants for the C compiler.
                cFlags.add("-D__STDC_FORMAT_MACROS")

                // Sets optional flags for the C++ compiler.
                cppFlags.addAll(listOf("-fexceptions", "-frtti"))
            }
        }

    }
    // SDL's Java side (org.libsdl.app.*) lives in src/androidMain/java, which KMP doesn't compile by default.
    // libSDL3.so looks these classes up in JNI_OnLoad, so without them the app aborts on System.loadLibrary("SDL3").
    sourceSets["main"].java.srcDirs("src/androidMain/java")
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    externalNativeBuild {
        cmake {
            path = file("src/commonMain/jni/CMakeLists.txt")
        }
    }
}

