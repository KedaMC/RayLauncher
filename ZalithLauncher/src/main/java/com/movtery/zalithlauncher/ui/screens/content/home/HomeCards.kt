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

package com.movtery.zalithlauncher.ui.screens.content.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.movtery.cardgrid.model.CardLimits
import com.movtery.cardgrid.model.CardType
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.screens.content.LaunchCardContent
import com.movtery.zalithlauncher.ui.screens.content.home.music.MusicCardContent
import com.movtery.zalithlauncher.ui.screens.content.home.overlay.OverlayCardContent
import com.movtery.zalithlauncher.ui.screens.content.home.server.ServerCardContent
import com.movtery.zalithlauncher.ui.screens.content.home.version.VersionCardContent
import com.movtery.zalithlauncher.ui.screens.content.home.visualizer.VisualizerCardContent

/** 系统卡片（不可变更），由启动器自行提供并绘制在网格之外 */
class SystemCard(val id: String, val content: @Composable () -> Unit)

/**
 * 用户卡片图标的圆角
 */
val CardIconShape = RoundedCornerShape(percent = 28)

/**
 * 主页卡片注册表
 */
object HomeCards {
    /** 版本卡片的类型 id */
    const val VERSION_CARD_TYPE_ID = "version_card"

    /** 服务器卡片的类型 id */
    const val SERVER_CARD_TYPE_ID = "server_card"

    /** 装饰叠加（图片/视频）卡片的类型 id */
    const val OVERLAY_CARD_TYPE_ID = "overlay_card"

    /** Music card type id */
    const val MUSIC_CARD_TYPE_ID = "music_card"

    /** Spectrum visualizer card type id */
    const val VISUALIZER_CARD_TYPE_ID = "visualizer_card"

    /** Launch card (account, version, launch button) type id */
    const val LAUNCH_CARD_TYPE_ID = "launch_card"

    /** The launch card is unique, so its grid id is fixed */
    const val LAUNCH_CARD_ID = "launch_card"

    /** Size unit (dp) of the card spans and limits below */
    const val CARD_UNIT = 40

    /** Minimum height (dp) of the launch card, room for the skin preview above the account and version cards */
    const val LAUNCH_CARD_HEIGHT = 120

    private val versionCardType = CardType(
        typeId = VERSION_CARD_TYPE_ID,
        defaultSpan = IntOffset(5 * CARD_UNIT, 3 * CARD_UNIT),
        limits = CardLimits(
            minWidth = 5 * CARD_UNIT,
            minHeight = 2 * CARD_UNIT,
            maxHeight = 6 * CARD_UNIT
        ),
        content = { cardId ->
            VersionCardContent(cardId)
        }
    )

    /** 服务器卡片类型 */
    private val serverCardType = CardType(
        typeId = SERVER_CARD_TYPE_ID,
        defaultSpan = IntOffset(5 * CARD_UNIT, 3 * CARD_UNIT),
        limits = CardLimits(
            minWidth = 5 * CARD_UNIT,
            minHeight = 2 * CARD_UNIT,
            maxHeight = 6 * CARD_UNIT
        ),
        content = { cardId ->
            ServerCardContent(cardId)
        }
    )

    /** 装饰叠加卡片类型：无底色，图片/视频直接铺满卡片 */
    private val overlayCardType = CardType(
        typeId = OVERLAY_CARD_TYPE_ID,
        defaultSpan = IntOffset(5 * CARD_UNIT, 4 * CARD_UNIT),
        limits = CardLimits(
            minWidth = 2 * CARD_UNIT,
            minHeight = 2 * CARD_UNIT,
            maxHeight = 20 * CARD_UNIT
        ),
        transparent = true,
        content = { cardId ->
            OverlayCardContent(cardId)
        }
    )

    /** Music card: album artwork, track info, audio visualizer and playback controls */
    private val musicCardType = CardType(
        typeId = MUSIC_CARD_TYPE_ID,
        defaultSpan = IntOffset(9 * CARD_UNIT, 4 * CARD_UNIT),
        limits = CardLimits(
            minWidth = 7 * CARD_UNIT,
            minHeight = 4 * CARD_UNIT,
            maxHeight = 6 * CARD_UNIT
        ),
        content = { _ ->
            MusicCardContent()
        }
    )

    /**
     * Launch card: the former side panel as a grid card. It is drawn by its own content (no container),
     * can be placed and resized anywhere, extra height goes to the launch button, and can not be deleted.
     */
    private val launchCardType = CardType(
        typeId = LAUNCH_CARD_TYPE_ID,
        defaultSpan = IntOffset(6 * CARD_UNIT, LAUNCH_CARD_HEIGHT),
        limits = CardLimits(
            minWidth = 6 * CARD_UNIT,
            minHeight = LAUNCH_CARD_HEIGHT,
            maxHeight = LAUNCH_CARD_HEIGHT
        ),
        transparent = true,
        removable = false,
        resizable = false,
        content = { cardId ->
            LaunchCardContent(cardId)
        }
    )

    /** Spectrum visualizer of the audio that is playing, independent of the Music card */
    private val visualizerCardType = CardType(
        typeId = VISUALIZER_CARD_TYPE_ID,
        defaultSpan = IntOffset(6 * CARD_UNIT, 3 * CARD_UNIT),
        limits = CardLimits(
            minWidth = 2 * CARD_UNIT,
            minHeight = 2 * CARD_UNIT,
            maxHeight = 32 * CARD_UNIT
        ),
        content = { _ ->
            VisualizerCardContent()
        }
    )

    /** Spectrum visualizer card type */
    fun visualizerCardType(): CardType = visualizerCardType

    /** 版本卡片类型 */
    fun versionCardType(): CardType = versionCardType

    /** 服务器卡片类型 */
    fun serverCardType(): CardType = serverCardType

    /** 装饰叠加卡片类型 */
    fun overlayCardType(): CardType = overlayCardType

    /** Music card type */
    fun musicCardType(): CardType = musicCardType

    /** Launch card type */
    fun launchCardType(): CardType = launchCardType

    /** 用户卡片类型注册表 */
    val userCardTypes: List<CardType> = listOf(versionCardType, serverCardType, overlayCardType, musicCardType, launchCardType, visualizerCardType)

    /** 系统卡片（不可变更） */
    fun systemCards(): List<SystemCard> = buildList {
        if (BuildConfig.DEBUG) {
            add(debugWarningCard())
        }
    }

    /**
     * debug版本关不掉的警告，防止有人把测试版当正式版用 XD
     */
    private fun debugWarningCard() = SystemCard(id = "system_debug_warning") {
        BackgroundCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.generic_warning),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(R.string.launcher_version_debug_warning, BuildKeys.LAUNCHER_NAME),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    modifier = Modifier
                        .alpha(0.8f)
                        .align(Alignment.End),
                    text = stringResource(R.string.launcher_version_debug_warning_cant_close),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
