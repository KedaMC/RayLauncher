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

package com.movtery.zalithlauncher.ui.screens.game.elements

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.movtery.zalithlauncher.game.control.zl1.Zl1ControlActions
import com.movtery.zalithlauncher.game.control.zl1.Zl1ControlLayout
import com.movtery.zalithlauncher.game.control.zl1.Zl1LayoutLoader
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private const val TAG = "Zl1ControlHost"

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Hosts the ported Zalith Launcher 1 control engine, which is made of regular Views.
 * The engine layout lives above the Compose content (as a native overlay) and only
 * consumes touches that land on a control, everything else reaches the layers below.
 *
 * @param enabled false hides the controls (game menu, editor, ...)
 * @param opacity global opacity, multiplied with the opacity of each control
 */
@Composable
fun Zl1ControlHost(
    layoutFile: File,
    enabled: Boolean,
    isGrabbing: Boolean,
    opacity: Float,
    onSwitchKeyboard: () -> Unit,
    onToggleMouse: () -> Unit,
    onOpenMenu: () -> Unit
) {
    val context = LocalContext.current
    val composeView = LocalView.current
    val layout = remember { Zl1ControlLayout(context) }

    val switchKeyboard by rememberUpdatedState(onSwitchKeyboard)
    val toggleMouse by rememberUpdatedState(onToggleMouse)
    val openMenu by rememberUpdatedState(onOpenMenu)

    DisposableEffect(layout) {
        layout.setActions(object : Zl1ControlActions {
            override fun onSwitchKeyboard() = switchKeyboard()
            override fun onToggleMouse() = toggleMouse()
            override fun onOpenMenu() = openMenu()
        })
        layout.setPassThroughTarget(composeView)
        context.findActivity()?.addContentView(
            layout,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
        onDispose {
            layout.releaseAll()
            (layout.parent as? ViewGroup)?.removeView(layout)
        }
    }

    LaunchedEffect(layout, layoutFile) {
        val parsed = withContext(Dispatchers.IO) {
            runCatching { Zl1LayoutLoader.parse(layoutFile.readText()) }
                .onFailure { Logger.warning(TAG, "Failed to load Zalith 1 layout: $layoutFile", it) }
                .getOrNull()
        }
        layout.loadLayout(parsed)
        layout.setGrabbing(isGrabbing)
    }

    LaunchedEffect(layout, enabled) {
        if (!enabled) layout.releaseAll()
    }

    SideEffect {
        layout.visibility = if (enabled) android.view.View.VISIBLE else android.view.View.GONE
        layout.alpha = opacity
        layout.setGrabbing(isGrabbing)
    }
}
