package com.control.sdl

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * Loads the desktop native libraries packed into this jar by `:shared:buildNativeDesktop`
 * (under `natives/<os>-<arch>/`). Every file is unpacked into one temp folder first, so a
 * library finds its dependencies next to it, and then the named ones load in order.
 *
 * Falls back to [System.loadLibrary] (java.library.path) when the jar has no natives for
 * this platform.
 */
internal object NativeLoader {

    private val osArch: String by lazy {
        val name = System.getProperty("os.name").lowercase()
        val os = when {
            name.contains("win") -> "windows"
            name.contains("mac") -> "macos"
            else -> "linux"
        }
        val arch = when (val a = System.getProperty("os.arch").lowercase()) {
            "amd64", "x86_64" -> "x64"
            "aarch64", "arm64" -> "arm64"
            else -> a
        }
        "$os-$arch"
    }

    @Synchronized
    fun load(vararg libraries: String) {
        val base = "natives/$osArch"
        val loader = NativeLoader::class.java.classLoader
        val index = loader.getResourceAsStream("$base/index.txt")
            ?.bufferedReader()?.use { it.readLines() }
            ?.map { it.trim() }?.filter { it.isNotEmpty() }

        if (index == null) {
            libraries.forEach { System.loadLibrary(it) }
            return
        }

        val dir = Files.createTempDirectory("sdl-natives").toFile().apply { deleteOnExit() }
        for (fileName in index) {
            val target = File(dir, fileName)
            loader.getResourceAsStream("$base/$fileName")!!.use {
                Files.copy(it, target.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
            target.deleteOnExit()
        }

        for (lib in libraries) {
            val file = File(dir, System.mapLibraryName(lib))
            require(file.isFile) { "Native library $lib (${file.name}) is not in $base of the jar: $index" }
            System.load(file.absolutePath)
        }
    }
}
