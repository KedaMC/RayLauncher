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

import com.movtery.zalithlauncher.R

enum class Components(
    val component: String,
    val displayName: String,
    val summary: Int,
    val assetsDir: String,
    /** Ray: not bundled in the APK, downloaded the first time it is needed */
    val remote: Boolean = false
) {
    AUTH_LIBS(
        "auth_libs", "authlib-injector", R.string.unpack_screen_authlib_injector,
        assetsDir = "components/auth_libs", remote = true
    ),
    CACIOCAVALLO(
        "caciocavallo", "caciocavallo", R.string.unpack_screen_cacio,
        assetsDir = "components/caciocavallo", remote = true
    ),
    CACIOCAVALLO17(
        "caciocavallo17", "caciocavallo 17", R.string.unpack_screen_cacio,
        assetsDir = "components/caciocavallo17", remote = true
    ),
    LWJGL333(
        "lwjgl/3.3.3", "LWJGL 3.3.3", R.string.unpack_screen_lwjgl,
        assetsDir = "app_runtime/lwjgl/3.3.3", remote = true
    ),
    LWJGL333_NATIVES(
        "lwjgl-natives/3.3.3", "LWJGL 3.3.3 natives", R.string.unpack_screen_lwjgl,
        assetsDir = "app_runtime/lwjgl-natives/3.3.3", remote = true
    ),
    LWJGL341(
        "lwjgl/3.4.1", "LWJGL 3.4.1", R.string.unpack_screen_lwjgl,
        assetsDir = "app_runtime/lwjgl/3.4.1", remote = true
    ),
    LWJGL341_NATIVES(
        "lwjgl-natives/3.4.1", "LWJGL 3.4.1 natives", R.string.unpack_screen_lwjgl,
        assetsDir = "app_runtime/lwjgl-natives/3.4.1", remote = true
    ),
    LWJGL333_VULKAN(
        "lwjgl-vulkan/3.3.3", "LWJGL 3.3.3 Vulkan", R.string.unpack_screen_lwjgl,
        assetsDir = "app_runtime/lwjgl-vulkan/3.3.3", remote = true
    ),
    LWJGL341_VULKAN(
        "lwjgl-vulkan/3.4.1", "LWJGL 3.4.1 Vulkan", R.string.unpack_screen_lwjgl,
        assetsDir = "app_runtime/lwjgl-vulkan/3.4.1", remote = true
    ),
    SPIRV_CROSS(
        "spirv-cross", "SPIRV-Cross", R.string.unpack_screen_lwjgl,
        assetsDir = "components/spirv-cross", remote = true
    ),
    GRAPHICS_LIBS(
        "graphics-libs", "Graphics libraries", R.string.unpack_screen_lwjgl,
        assetsDir = "components/graphics-libs", remote = true
    ),
    OPENAL(
        "openal", "OpenAL", R.string.unpack_screen_lwjgl,
        assetsDir = "components/openal", remote = true
    ),
    LAUNCHER(
        "launcher", "Launcher Components", R.string.unpack_screen_launcher,
        assetsDir = "components/launcher", remote = true
    )
}