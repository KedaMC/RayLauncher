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

package com.movtery.zalithlauncher.game.addons.mirror

private const val NEOFORGED_MAVEN_ROOT = "https://maven.neoforged.net"
private const val NEOFORGE_CDN_ROOT = "https://neoforged.forgecdn.net"

/**
 * NeoForge 始终保留 CurseForge CDN 作为备用源
 */
fun String.withCdnFallback(): List<String> {
    val neoForgeCDNUrl = takeIf {
        startsWith(NEOFORGED_MAVEN_ROOT)
    }?.replaceFirst(NEOFORGED_MAVEN_ROOT, NEOFORGE_CDN_ROOT)

    return listOfNotNull(this, neoForgeCDNUrl)
}
