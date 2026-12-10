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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import com.movtery.cardgrid.ui.CardDecorator
import com.movtery.zalithlauncher.ui.components.LocalLiquidGlassSampler
import com.movtery.zalithlauncher.ui.components.liquidGlassBackdrop
import com.styropyr0.prismal.sources.PrismalGlassLayer
import com.styropyr0.prismal.sources.prismalGlassLayer
import com.styropyr0.prismal.sources.rememberPrismalGlassLayer
import com.styropyr0.prismal.sources.rememberPrismalMergedSource

/**
 * Liquid Glass reflection between stacked home cards: every card is recorded into its own glass
 * layer, and the glass of a card samples the wallpaper plus the layers of the cards it covers.
 * A card only ever samples cards below it, so the layers never reference each other in a loop.
 *
 * @param excludedIds cards that are never recorded
 */
@Composable
fun rememberCardReflection(excludedIds: Set<String>): CardDecorator {
    val layers = remember { mutableStateMapOf<String, PrismalGlassLayer>() }
    val excluded = rememberUpdatedState(excludedIds)

    return remember {
        val decorator: CardDecorator = { cardId, underIds, content ->
            val base = liquidGlassBackdrop()
            var decoration: Modifier = Modifier
            var sampler = LocalLiquidGlassSampler.current

            if (base != null) {
                if (cardId !in excluded.value) {
                    //The card is drawn once into this layer, the screen and the glass layer both reuse it
                    val contentLayer = rememberGraphicsLayer()
                    val onDraw = remember(contentLayer) {
                        val draw: ContentDrawScope.() -> Unit = { drawLayer(contentLayer) }
                        draw
                    }
                    val layer = rememberPrismalGlassLayer(onDraw = onDraw)
                    DisposableEffect(cardId, layer) {
                        layers[cardId] = layer
                        onDispose { layers.remove(cardId) }
                    }
                    decoration = Modifier
                        .prismalGlassLayer(layer)
                        .drawWithContent {
                            contentLayer.record { this@drawWithContent.drawContent() }
                            drawLayer(contentLayer)
                        }
                }

                //The merged source casts all its sources to one type and crashes while drawing on a
                //mix, so cards only merge sources of the same class and otherwise sample the wallpaper
                val under = underIds.mapNotNull { layers[it] }
                    .filter { it.javaClass == base.javaClass }
                if (under.isNotEmpty()) {
                    sampler = rememberPrismalMergedSource(*(listOf(base) + under).toTypedArray())
                }
            }

            CompositionLocalProvider(LocalLiquidGlassSampler provides sampler) {
                content(decoration)
            }
        }
        decorator
    }
}
