/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.components

import android.content.Context
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.game.download.engine.DownloadEngine
import com.movtery.zalithlauncher.game.download.engine.DownloadRequest
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.utils.file.formatFileSize
import com.movtery.zalithlauncher.game.launch.detectLwjglVersion
import com.movtery.zalithlauncher.game.launch.lwjglVersionDir
import com.movtery.zalithlauncher.game.versioninfo.models.GameManifest
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.utils.device.Architecture
import com.movtery.zalithlauncher.utils.file.extractEntryToFile
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.commons.io.FileUtils
import java.io.File
import java.io.IOException
import java.util.zip.ZipFile

private const val TAG = "RemoteComponent"

/** A downloadable native library archive. An install lacking the [requiredFile] hash is outdated */
private data class NativePackage(val sha1: String, val size: Long, val requiredFile: String? = null)

/**
 * Like the Java runtimes, these packages are not bundled in the APK: they are downloaded from the
 * `native-libs` directory of the repository the first time they are needed.
 * The URL is pinned to a commit so released APKs keep working when branches change.
 * When updating a package, update the commit, hash and size together.
 */
private const val NATIVE_LIBS_BASE_URL =
    "https://raw.githubusercontent.com/KedaMC/RayLauncher/298cfe2aa92ae443063aaaf650f99922cdcdca8d/native-libs"

private val NATIVE_PACKAGES = mapOf(
    "lwjgl-3.3.3-natives-arm64-v8a.zip" to NativePackage("3214e75e7b2fa05aeb6ecad3d1b1feea7b92d0e5", 3929855L),
    "lwjgl-3.3.3-natives-armeabi-v7a.zip" to NativePackage("f99064359737700a4b5280e52de98d3ba845080e", 3617343L),
    "lwjgl-3.4.1-natives-arm64-v8a.zip" to NativePackage("75e828ae6cf77849385c7f6c099c17abbdc59069", 4135069L),
    "lwjgl-3.4.1-natives-armeabi-v7a.zip" to NativePackage("22db1a2f7d3e669cd8bf5fca0f6da31d29fa81d4", 3811904L),
    "graphics-libs-natives-arm64-v8a.zip" to NativePackage("66656aad46837f36a6518eee8919ea2023f09860", 4921721L),
    "graphics-libs-natives-armeabi-v7a.zip" to NativePackage("002e14caa1b448e4adcce7f7cf901989a664b979", 4198091L),
    "openal-natives-arm64-v8a.zip" to NativePackage("9f6ae9836d712e14483e0dcee607db36c64d0d4e", 897720L),
    "openal-natives-armeabi-v7a.zip" to NativePackage("44cdcf73ce2b0a55277d16eabd9ad96ff97bf9f3", 793931L),
    //Not ABI specific: the jars only hold Java classes
    "auth-libs.zip" to NativePackage("b7835ab49fc285e027afc4beecab62e00df61e2f", 534185L),
    "caciocavallo.zip" to NativePackage("c9d592b14285f9e23a1559bccc6c3c5eed863f15", 161178L),
    "caciocavallo17.zip" to NativePackage("214cdb8a134502d8e4e0090e7fd9e0f16c8d8307", 165552L),
    "launcher-components.zip" to NativePackage("7a2487c9224f29166828f25128b06e96c05bf8bc", 825242L),
    "lwjgl-3.3.3-jars.zip" to NativePackage("395088f17de04717f7f984e274b03544734d389b", 3230796L, "79ace060f5bacd6c9090e007d811115996e6e61d"),
    "lwjgl-3.4.1-jars.zip" to NativePackage("ca8d9cd4a3a77b1e1eb1a7676bcd501dcf94b1bf", 4859395L, "75480a38ec4dcdcba6e86acd734080692f525a39"),
    "lwjgl-3.3.3-vulkan.zip" to NativePackage("a737ea1032fe8976adcb15f75d268bf54f82f544", 6106577L),
    "lwjgl-3.4.1-vulkan.zip" to NativePackage("5ce39cc4091e7e8a0a49d5cd321e691855f9a842", 8541221L),
    "spirv-cross-natives-arm64-v8a.zip" to NativePackage("6250bdbfbd868ecd69b722ca6317d99a8e04db96", 8146694L),
    "spirv-cross-natives-armeabi-v7a.zip" to NativePackage("4e453843fb789f1347e9c75c51c3cacb2423753d", 7737218L),
)

/** The downloaded LWJGL Vulkan binding of a LWJGL component directory name ("3.3.3" / "3.4.1"), may not exist */
fun lwjglVulkanJar(versionDir: String): File =
    File(PathManager.DIR_COMPONENTS, "lwjgl-vulkan/$versionDir/lwjgl-vulkan.jar")

/** The launcher jars every game start and Java install needs, they are not specific to a Minecraft version */
val LAUNCHER_JAR_COMPONENTS = listOf(Components.AUTH_LIBS, Components.CACIOCAVALLO, Components.CACIOCAVALLO17, Components.LAUNCHER)

/** Directory of the downloaded OpenAL library for this device, added to the native library paths */
fun openalLibraryDir(): File {
    val abi = Architecture.archAsStringAndroid(Architecture.getDeviceArchitecture())
    return File(PathManager.DIR_COMPONENTS, "openal/$abi")
}

/** Directory of the downloaded ANGLE and shaderconv libraries for this device, added to the native library paths */
fun graphicsLibraryDir(): File {
    val abi = Architecture.archAsStringAndroid(Architecture.getDeviceArchitecture())
    return File(PathManager.DIR_COMPONENTS, "graphics-libs/$abi")
}

/** Directory of the downloaded SPIRV-Cross library for this device, added to the native library paths */
fun spirvCrossLibraryDir(): File {
    val abi = Architecture.archAsStringAndroid(Architecture.getDeviceArchitecture())
    return File(PathManager.DIR_COMPONENTS, "spirv-cross/$abi")
}

/**
 * Ray: installs a component that is downloaded once instead of being bundled in the APK.
 * The zip of the device ABI is fetched, checked against its SHA-1, then installed through the same
 * staging, verification and commit steps as the bundled components.
 * A component that is already installed and verified is never downloaded again.
 */
class RemoteComponentTask(
    context: Context,
    private val component: Components
) : UnpackSingleTask(
    context = context,
    rootDir = PathManager.DIR_COMPONENTS,
    assetsDirName = component.assetsDir,
    fileDirName = component.component
) {
    private val abi = Architecture.archAsStringAndroid(Architecture.getDeviceArchitecture())
    private val zipName = when (component) {
        Components.AUTH_LIBS -> "auth-libs.zip"
        Components.CACIOCAVALLO -> "caciocavallo.zip"
        Components.CACIOCAVALLO17 -> "caciocavallo17.zip"
        Components.LAUNCHER -> "launcher-components.zip"
        Components.LWJGL333 -> "lwjgl-3.3.3-jars.zip"
        Components.LWJGL341 -> "lwjgl-3.4.1-jars.zip"
        Components.OPENAL -> "openal-natives-$abi.zip"
        Components.LWJGL333_NATIVES -> "lwjgl-3.3.3-natives-$abi.zip"
        Components.LWJGL341_NATIVES -> "lwjgl-3.4.1-natives-$abi.zip"
        Components.LWJGL333_VULKAN -> "lwjgl-3.3.3-vulkan.zip"
        Components.LWJGL341_VULKAN -> "lwjgl-3.4.1-vulkan.zip"
        Components.SPIRV_CROSS -> "spirv-cross-natives-$abi.zip"
        Components.GRAPHICS_LIBS -> "graphics-libs-natives-$abi.zip"
        else -> error("Not a remote component: ${component.component}")
    }
    private val workDir = File(PathManager.DIR_CACHE_GAME_DOWNLOADER, "remote/${component.component.replace('/', '_')}")
    /** The manifest of the installed component, used to verify it later without downloading */
    private val manifestStore = File(PathManager.DIR_COMPONENTS, ".remote/${component.component.replace('/', '_')}.json")
    private val extractDir = File(workDir, "files")

    /** Game download task that shows the download progress, optional */
    var gameTask: Task? = null

    override suspend fun checkState(): InstallableItem.State {
        if (!File(rootDir, fileDirName).exists()) return InstallableItem.State.NOT_STARTED
        if (!manifestStore.isFile) return InstallableItem.State.PENDING
        //Native packages left over from the APK of another ABI are downloaded again
        if (abi in zipName && "$abi/" !in manifestStore.readText()) return InstallableItem.State.PENDING
        //The installed files still match their own old manifest after a package update
        val required = NATIVE_PACKAGES[zipName]?.requiredFile
        if (required != null && required !in manifestStore.readText()) return InstallableItem.State.PENDING
        return super.checkState()
    }

    override suspend fun run() {
        val pkg = NATIVE_PACKAGES[zipName] ?: throw IOException("No package for $abi: $zipName")
        try {
            updateMessage(null)
            val zipFile = File(workDir, zipName)
            Logger.info(TAG, "Downloading ${component.displayName} ($zipName)")
            var downloaded = 0L
            DownloadEngine.download(
                DownloadRequest(
                    urls = listOf("$NATIVE_LIBS_BASE_URL/$zipName"),
                    targetFile = zipFile,
                    sha1 = pkg.sha1,
                    expectedSize = pkg.size
                ),
                sizeCallback = { delta ->
                    downloaded += delta
                    gameTask?.updateProgress(downloaded.toFloat() / pkg.size)
                    gameTask?.updateMessage(
                        androidText(
                            R.string.download_native_libs,
                            component.displayName, formatFileSize(downloaded), formatFileSize(pkg.size)
                        )
                    )
                }
            )
            gameTask?.updateProgress(-1f)
            withContext(Dispatchers.IO) { extract(zipFile) }
            super.run()
            withContext(Dispatchers.IO) {
                manifestStore.parentFile?.mkdirs()
                File(extractDir, ASSET_MANIFEST_FILE).copyTo(manifestStore, overwrite = true)
            }
        } finally {
            runCatching { FileUtils.deleteDirectory(workDir) }
        }
    }

    private fun extract(zipFile: File) {
        FileUtils.deleteDirectory(extractDir)
        extractDir.mkdirs()
        ZipFile(zipFile).use { zip ->
            zip.entries().asSequence().filterNot { it.isDirectory }.forEach { entry ->
                validateComponentPath(entry.name)
                zip.extractEntryToFile(entry, File(extractDir, entry.name))
            }
        }
        if (!File(extractDir, ASSET_MANIFEST_FILE).isFile) {
            throw IOException("Component archive has no manifest: $zipName")
        }
    }

    override suspend fun readManifestJson(): String {
        val extracted = File(extractDir, ASSET_MANIFEST_FILE)
        return (if (extracted.isFile) extracted else manifestStore).readText()
    }

    override suspend fun copyPayload(componentFile: ComponentFile, output: File) {
        withContext(Dispatchers.IO) {
            File(extractDir, componentFile.assetPath).copyTo(output, overwrite = false)
        }
    }
}

/** Installs a remote component when it is missing or damaged, nothing is downloaded when it is already installed */
suspend fun ensureRemoteComponent(context: Context, component: Components, gameTask: Task? = null) {
    val task = RemoteComponentTask(context, component).also { it.gameTask = gameTask }
    if (task.checkState() == InstallableItem.State.FINISHED) return
    task.run()
    check(task.checkState() == InstallableItem.State.FINISHED) {
        "${component.displayName} failed verification after installation"
    }
}

/**
 * Makes sure the optional LWJGL Vulkan binding (only needed by Vulkan mods) is installed.
 * It is downloaded once; when it is already installed and verified nothing is downloaded again.
 * A failed download never blocks the caller, only Vulkan mods are affected.
 */
suspend fun ensureLwjglVulkan(context: Context, versionDir: String, gameTask: Task? = null) {
    val component = Components.entries.first { it.component == "lwjgl-vulkan/$versionDir" }
    try {
        ensureRemoteComponent(context, component, gameTask)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Logger.warning(TAG, "Failed to install ${component.displayName}, Vulkan mods may not work", e)
    }
}

/**
 * Makes sure the launcher jars, the LWJGL jars and natives, the LWJGL Vulkan binding, SPIRV-Cross, OpenAL and the graphics libraries needed by the given game manifests are installed.
 * Used after the game files were downloaded so the first launch does not have to wait for them.
 */
suspend fun ensureLaunchComponents(context: Context, manifests: List<GameManifest>, gameTask: Task? = null) {
    LAUNCHER_JAR_COMPONENTS.forEach { ensureRemoteComponent(context, it, gameTask) }
    val lwjglDirs = manifests.mapTo(linkedSetOf()) { lwjglVersionDir(detectLwjglVersion(it)) }
    lwjglDirs.ifEmpty { setOf(lwjglVersionDir(0)) }.forEach { dir ->
        listOf("lwjgl/$dir", "lwjgl-natives/$dir").forEach { name ->
            ensureRemoteComponent(context, Components.entries.first { it.component == name }, gameTask)
        }
        ensureLwjglVulkan(context, dir, gameTask)
    }
    ensureRemoteComponent(context, Components.SPIRV_CROSS, gameTask)
    ensureRemoteComponent(context, Components.GRAPHICS_LIBS, gameTask)
    ensureRemoteComponent(context, Components.OPENAL, gameTask)
}
