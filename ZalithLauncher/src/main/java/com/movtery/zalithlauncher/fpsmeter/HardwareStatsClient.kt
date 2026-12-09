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

package com.movtery.zalithlauncher.fpsmeter

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.IBinder
import android.os.SystemClock
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.utils.logging.Logger
import rikka.shizuku.Shizuku

private const val TAG = "HardwareStatsClient"
private const val BIND_RETRY_MS = 5_000L

/** Connects to [HardwareStatsService] when Shizuku allows it */
internal class HardwareStatsClient(context: Context) {
    private val args = Shizuku.UserServiceArgs(
        ComponentName(context.packageName, HardwareStatsService::class.java.name)
    )
        .daemon(false)
        .processNameSuffix("stats")
        .debuggable(BuildConfig.DEBUG)
        .version(BuildConfig.VERSION_CODE)

    @Volatile
    private var service: IHardwareStatsService? = null
    private var lastBindAttempt = 0L
    private var closed = false

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            service = binder?.takeIf { it.pingBinder() }?.let { IHardwareStatsService.Stub.asInterface(it) }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
        }
    }

    /** @return null while the service is not connected */
    fun sample(mask: Int): Bundle? {
        val current = service
        if (current == null) {
            bind()
            return null
        }
        return runCatching { current.sample(mask) }.getOrElse {
            Logger.warning(TAG, "Failed to read the hardware stats.", it)
            service = null
            null
        }
    }

    @Synchronized
    private fun bind() {
        val now = SystemClock.elapsedRealtime()
        if (closed || (lastBindAttempt != 0L && now - lastBindAttempt < BIND_RETRY_MS)) return
        runCatching {
            if (!Shizuku.pingBinder() || Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) return
            lastBindAttempt = now
            Shizuku.bindUserService(args, connection)
        }.onFailure { Logger.warning(TAG, "Failed to start the Shizuku user service.", it) }
    }

    @Synchronized
    fun close() {
        closed = true
        service = null
        if (lastBindAttempt != 0L) {
            runCatching { Shizuku.unbindUserService(args, connection, true) }
        }
    }
}
