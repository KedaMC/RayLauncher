package com.movtery.zalithlauncher.game.plugin

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build
import android.os.Process
import com.movtery.zalithlauncher.utils.logging.Logger
import java.io.File
import java.util.zip.ZipFile

private const val TAG = "PluginNativeLibs"

/**
 * Android only extracts the libraries of a plugin's primary ABI. A 32-bit launcher process on a
 * 64-bit device therefore gets arm64 libraries from a universal plugin, which it cannot load.
 * In that case, extract the libraries matching this process from the plugin APK ourselves.
 */
fun ApplicationInfo.processNativeLibraryDir(context: Context): String {
    // The last segment is the instruction set (arm, arm64, x86, x86_64)
    val launcherIsa = File(context.applicationInfo.nativeLibraryDir).name
    if (File(nativeLibraryDir).name == launcherIsa) return nativeLibraryDir

    return runCatching {
        extractNativeLibs(context)
    }.onFailure { e ->
        Logger.error(TAG, "Failed to extract native libraries from $packageName", e)
    }.getOrNull() ?: nativeLibraryDir
}

private fun ApplicationInfo.extractNativeLibs(context: Context): String? {
    val abis = if (Process.is64Bit()) Build.SUPPORTED_64_BIT_ABIS else Build.SUPPORTED_32_BIT_ABIS
    val abi = abis.firstOrNull() ?: return null

    val apks = (listOf(sourceDir) + splitSourceDirs.orEmpty()).map(::File)
    //插件更新后，安装路径、大小或修改时间会改变
    val stamp = apks.joinToString("\n") { "${it.absolutePath}:${it.length()}:${it.lastModified()}" }

    val targetDir = File(context.filesDir, "plugin_libs/$packageName/$abi")
    val stampFile = File(targetDir, ".stamp")
    if (stampFile.isFile && stampFile.readText() == stamp) return targetDir.absolutePath

    targetDir.deleteRecursively()
    targetDir.mkdirs()

    val prefix = "lib/$abi/"
    var count = 0
    apks.forEach { apk ->
        ZipFile(apk).use { zip ->
            zip.entries().asSequence()
                .filter { !it.isDirectory && it.name.startsWith(prefix) && it.name.endsWith(".so") }
                .forEach { entry ->
                    val name = entry.name.removePrefix(prefix)
                    if ('/' in name) return@forEach
                    val output = File(targetDir, name)
                    zip.getInputStream(entry).use { input ->
                        output.outputStream().use(input::copyTo)
                    }
                    output.setReadOnly()
                    count++
                }
        }
    }
    //插件不提供当前架构的库
    if (count == 0) return null

    stampFile.writeText(stamp)
    return targetDir.absolutePath
}
