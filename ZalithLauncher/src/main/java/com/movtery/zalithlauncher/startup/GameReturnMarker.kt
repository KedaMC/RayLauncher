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

package com.movtery.zalithlauncher.startup

import com.movtery.zalithlauncher.path.PathManager
import java.io.File

/**
 * Tells the launcher that it is being shown because the game just exited.
 * A file is used since the game runs in its own process.
 */
object GameReturnMarker {
    private const val VALID_MILLIS = 30_000L

    private val marker: File
        get() = File(PathManager.DIR_FILES_PRIVATE, "game_return")

    fun mark() {
        runCatching { marker.writeText(System.currentTimeMillis().toString()) }
    }

    /** @return whether the game exited a moment ago, the mark is removed */
    fun consume(): Boolean {
        val exitedAt = runCatching { marker.takeIf { it.isFile }?.readText()?.toLongOrNull() }.getOrNull()
            ?: return false
        marker.delete()
        return System.currentTimeMillis() - exitedAt in 0..VALID_MILLIS
    }
}
