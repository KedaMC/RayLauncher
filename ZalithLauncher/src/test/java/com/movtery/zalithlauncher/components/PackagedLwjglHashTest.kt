package com.movtery.zalithlauncher.components

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.security.MessageDigest

/** Ray: the pinned hashes must follow the committed LWJGL packages, or updates never reach devices */
class PackagedLwjglHashTest {
    private val root = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "native-libs").isDirectory }

    private fun sha1(path: String) = MessageDigest.getInstance("SHA-1")
        .digest(File(root, path).readBytes())
        .joinToString("") { "%02x".format(it) }

    @Test
    fun `pinned hashes match the committed packages`() {
        val source = File(root, "ZalithLauncher/src/main/java/com/movtery/zalithlauncher/components/RemoteComponentTask.kt").readText()
        listOf("3.3.3", "3.4.1").forEach { version ->
            listOf("native-libs/lwjgl-$version-jars.zip", "LWJGL/dist/$version/lwjgl.jar").forEach {
                assertTrue("$it is not pinned", sha1(it) in source)
            }
        }
    }
}
