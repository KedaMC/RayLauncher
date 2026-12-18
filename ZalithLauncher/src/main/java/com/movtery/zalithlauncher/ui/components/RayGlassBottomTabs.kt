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

package com.movtery.zalithlauncher.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.styropyr0.prismal.PrismalBackdrop
import com.styropyr0.prismal.PrismalGlass
import com.styropyr0.prismal.PrismalGlassPipeline
import com.styropyr0.prismal.depth.PrismalDepthInset
import com.styropyr0.prismal.depth.PrismalDepthShadow
import com.styropyr0.prismal.drawPrismalGlass
import com.styropyr0.prismal.effects.applyPrismalGlassEffects
import com.styropyr0.prismal.effects.prismalLens
import com.styropyr0.prismal.interactive.PrismalPressRipple
import com.styropyr0.prismal.interactive.PrismalSpringMotion
import com.styropyr0.prismal.shapes.PrismalCapsule
import com.styropyr0.prismal.sources.prismalGlassLayer
import com.styropyr0.prismal.sources.rememberPrismalGlassLayer
import com.styropyr0.prismal.sources.rememberPrismalMergedSource
import com.styropyr0.prismal.sources.rememberPrismalWrappedSource
import com.styropyr0.prismal.specular.PrismalSpecular
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

/**
 * Copy of PrismalAGSL v1.0.8 `PrismalGlassBottomTabs`, with the parts the library hardcodes opened up
 * so the top navigation follows the manual Liquid Glass settings like every other glass surface:
 * the bar tint ([containerColor], the library fixes it to 40% black/white by the *system* theme),
 * brightness, saturation, edge highlight and the lens values. The behaviour (droplet, drag, press
 * glow) is unchanged. Haptics use Compose's own feedback because the library's helper is internal.
 */
@Composable
fun RayGlassBottomTabs(
    selectedTabIndex: () -> Int,
    onTabSelected: (index: Int) -> Unit,
    backdrop: PrismalBackdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    adaptiveLuminance: Boolean = false,
    luminance: () -> Float = { 0.5f },
    tintDropletContent: Boolean = true,
    dropletContentTint: Color? = null,
    containerColor: Color,
    isLightTheme: Boolean,
    specular: (() -> PrismalSpecular?)? = null,
    blurRadius: Dp = 4.dp,
    refractionHeight: Dp = 16.dp,
    refractionAmount: Dp = 28.dp,
    brightness: Float = 0f,
    saturation: Float = 1.5f,
    dropletBlurRadius: Dp? = null,
    dropletChromaticAberration: Float = 0.45f,
    dropletRefractionHeight: Dp = 14.dp,
    dropletRefractionAmount: Dp = 14.dp,
    dropletSpecularWidth: Dp = 0.5f.dp,
    pressGlow: Float = 0.7f,
    dropletContentScaleY: Float = 0.92f,
    dropletContentScaleX: Float = 0.92f,
    renderWithLowOverhead: Boolean = true,
    hapticFeedback: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val effectiveDropletTint = dropletContentTint ?: if (isLightTheme) Color(0xFF007AFF) else Color(0xFF409CFF)

    val tabsBackdrop = rememberPrismalGlassLayer()

    tabsBackdrop.readSamplingState()
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier,
        contentAlignment = Alignment.CenterStart
    ) {
        val tabWidth = with(density) {
            (constraints.maxWidth.toFloat() - 8.dp.toPx()) / tabsCount
        }

        val offsetAnimation = remember { Animatable(0f) }
        val panelOffset by remember(density) {
            derivedStateOf {
                val fraction = (offsetAnimation.value / constraints.maxWidth).fastCoerceIn(-1f, 1f)
                with(density) {
                    4.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction))
                }
            }
        }

        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val animationScope = rememberCoroutineScope()
        var currentIndex by remember(selectedTabIndex) {
            mutableIntStateOf(selectedTabIndex())
        }
        var dragHighlightIndex by remember { mutableStateOf<Int?>(null) }
        val highlightedTabIndex = dragHighlightIndex ?: selectedTabIndex()
        val dampedDragAnimation = remember(animationScope, tabsCount, tabWidth, isLtr) {
            PrismalSpringMotion(
                animationScope = animationScope,
                initialValue = selectedTabIndex().toFloat(),
                valueRange = 0f..(tabsCount - 1).toFloat(),
                visibilityThreshold = 0.001f,
                initialScale = 1f,
                pressedScale = DropletPressedScale,
                onDragStarted = {
                    dragHighlightIndex = value.fastRoundToInt().coerceIn(0, tabsCount - 1)
                },
                onDragStopped = {
                    val targetIndex = targetValue.fastRoundToInt().coerceIn(0, tabsCount - 1)
                    dragHighlightIndex = targetIndex
                    currentIndex = targetIndex
                    animateToValue(targetIndex.toFloat())
                    animationScope.launch {
                        offsetAnimation.animateTo(
                            0f,
                            spring(1f, 300f, 0.5f)
                        )
                    }
                },
                onDrag = { _, dragAmount ->
                    val nextValue =
                        (targetValue + dragAmount.x / tabWidth * if (isLtr) 1f else -1f).fastCoerceIn(
                            0f,
                            (tabsCount - 1).toFloat()
                        )
                    updateValue(nextValue)
                    dragHighlightIndex = nextValue.fastRoundToInt()
                    animationScope.launch {
                        offsetAnimation.snapTo(offsetAnimation.value + dragAmount.x)
                    }
                }
            )
        }
        val haptic = LocalHapticFeedback.current
        val hapticOn by rememberUpdatedState(hapticFeedback)
        LaunchedEffect(haptic) {
            snapshotFlow { dragHighlightIndex ?: currentIndex }
                .drop(1)
                .collect {
                    if (hapticOn) runCatching { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                }
        }
        LaunchedEffect(selectedTabIndex) {
            snapshotFlow { selectedTabIndex() }
                .collectLatest { index ->
                    currentIndex = index
                    dragHighlightIndex = null
                }
        }
        LaunchedEffect(dampedDragAnimation) {
            snapshotFlow { currentIndex }
                .drop(1)
                .collectLatest { index ->
                    dampedDragAnimation.animateToValue(index.toFloat())
                    onTabSelected(index)
                }
        }

        val lensAvailable = PrismalGlass.pipeline == PrismalGlassPipeline.Liquid
        val dropletContentShrink = if (lensAvailable) {
            ((dropletContentScaleX + dropletContentScaleY) / 2f).fastCoerceIn(0.5f, 1f)
        } else {
            1f
        }
        val shrunkTabsBackdrop = rememberPrismalWrappedSource(tabsBackdrop) { drawTabs ->
            val progress = if (lensAvailable) dampedDragAnimation.pressProgress else 0f
            scale(
                scaleX = lerp(1f, dropletContentScaleX.fastCoerceIn(0f, 1f), progress),
                scaleY = lerp(1f, dropletContentScaleY.fastCoerceIn(0f, 1f), progress)
            ) {
                drawTabs()
            }
        }
        val mergedDropletBackdrop = rememberPrismalMergedSource(backdrop, shrunkTabsBackdrop)
        val dropletBackdrop = if (PrismalGlass.pipeline == PrismalGlassPipeline.Legacy) shrunkTabsBackdrop else mergedDropletBackdrop

        val interactivePrismalSpecular = remember(animationScope, tabWidth, isLtr, pressGlow) {
            PrismalPressRipple(
                animationScope = animationScope,
                intensity = pressGlow,
                position = { size, _ ->
                    Offset(
                        if (isLtr) (dampedDragAnimation.value + 0.5f) * tabWidth + panelOffset
                        else size.width - (dampedDragAnimation.value + 0.5f) * tabWidth + panelOffset,
                        size.height / 2f
                    )
                }
            )
        }

        CompositionLocalProvider(
            LocalRayTabScale provides {
                lerp(1f, 1.05f, dampedDragAnimation.pressProgress)
            }
        ) {
            Row(
                Modifier
                    .graphicsLayer {
                        translationX = panelOffset
                    }
                    .drawPrismalGlass(
                        backdrop = backdrop,
                        shape = { PrismalCapsule() },
                        specular = specular,
                        effects = {
                            applyPrismalGlassEffects(
                                density = density,
                                adaptiveLuminance = adaptiveLuminance,
                                luminance = luminance(),
                                blurRadiusPx = with(density) { blurRadius.toPx() },
                                refractionHeightPx = with(density) { refractionHeight.toPx() },
                                refractionAmountPx = with(density) { refractionAmount.toPx() },
                                brightness = brightness,
                                saturation = saturation
                            )
                        },
                        layerBlock = {
                            val progress = dampedDragAnimation.pressProgress
                            val scale = lerp(1f, 1f + 16.dp.toPx() / size.width, progress)
                            scaleX = scale
                            scaleY = scale
                        },
                        onDrawSurface = { drawRect(containerColor) }
                    )
                    .height(64.dp)
                    .fillMaxWidth()
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )

            CompositionLocalProvider(
                LocalRayTabScale provides {
                    lerp(1f, DropletIconScale / dropletContentShrink, dampedDragAnimation.pressProgress)
                }
            ) {
                Row(
                    Modifier
                        .clearAndSetSemantics {}
                        .alpha(0f)
                        .prismalGlassLayer(tabsBackdrop)
                        .graphicsLayer {
                            translationX = panelOffset
                        }
                        .drawPrismalGlass(
                            backdrop = backdrop,
                            shape = { PrismalCapsule() },
                            effects = {
                                applyPrismalGlassEffects(
                                    density = density,
                                    adaptiveLuminance = adaptiveLuminance,
                                    luminance = luminance(),
                                    blurRadiusPx = with(density) { (dropletBlurRadius ?: blurRadius).toPx() }.let {
                                        if (adaptiveLuminance) it.coerceAtLeast(0.01f) else it
                                    },
                                    refractionHeightPx = with(density) { refractionHeight.toPx() },
                                    refractionAmountPx = with(density) { refractionAmount.toPx() },
                                    brightness = brightness,
                                    saturation = saturation
                                )
                            },
                            specular = {
                                val progress = dampedDragAnimation.pressProgress
                                PrismalSpecular.Default.copy(width = dropletSpecularWidth, alpha = progress)
                            },
                            onDrawSurface = { drawRect(containerColor) }
                        )
                        .then(interactivePrismalSpecular.modifier)
                        .height(56.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .then(
                            if (tintDropletContent) {
                                Modifier.drawWithContent {
                                    val paint = Paint().apply {
                                        colorFilter = ColorFilter.tint(effectiveDropletTint)
                                    }
                                    drawContext.canvas.saveLayer(
                                        Rect(0f, 0f, size.width, size.height),
                                        paint
                                    )
                                    drawContent()
                                    drawContext.canvas.restore()
                                }
                            } else {
                                Modifier
                            }
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }

        Box(
            Modifier
                .padding(horizontal = 4.dp)
                .graphicsLayer {
                    val x = if (isLtr) dampedDragAnimation.value * tabWidth + panelOffset else size.width - (dampedDragAnimation.value + 1f) * tabWidth + panelOffset
                    translationX = if (renderWithLowOverhead) x else x.fastRoundToInt().toFloat()
                }
                .then(interactivePrismalSpecular.gestureModifier)
                .then(dampedDragAnimation.modifier)
                .height(56.dp)
                .fillMaxWidth(1f / tabsCount)
                .then(
                    if (renderWithLowOverhead) {
                        Modifier
                    } else {
                        Modifier.layout { measurable, constraints ->
                            val w = constraints.maxWidth
                            val h = constraints.maxHeight
                            val (sx, sy) = dropletScale(dampedDragAnimation)
                            val pw = (w * sx).fastRoundToInt()
                            val ph = (h * sy).fastRoundToInt()
                            val placeable = measurable.measure(Constraints.fixed(pw, ph))
                            layout(w, h) {
                                placeable.place((w - pw) / 2, (h - ph) / 2)
                            }
                        }
                    }
                )
                .drawPrismalGlass(
                    backdrop = dropletBackdrop,
                    shape = { PrismalCapsule() },
                    effects = {
                        val progress = dampedDragAnimation.pressProgress
                        val effectScale = if (renderWithLowOverhead) 1f else dampedDragAnimation.scaleY
                        prismalLens(
                            refractionHeight = with(density) { dropletRefractionHeight.toPx() } * effectScale * progress,
                            refractionAmount = with(density) { dropletRefractionAmount.toPx() } * effectScale * progress,
                            depthEffect = true,
                            chromaticAberration = dropletChromaticAberration.coerceAtLeast(0f)
                        )
                    },
                    specular = {
                        val progress = dampedDragAnimation.pressProgress
                        PrismalSpecular.Default.copy(width = dropletSpecularWidth, alpha = progress)
                    },
                    depthShadow = {
                        val progress = dampedDragAnimation.pressProgress
                        PrismalDepthShadow(alpha = progress)
                    },
                    depthInset = {
                        val progress = dampedDragAnimation.pressProgress
                        PrismalDepthInset(
                            radius = 8.dp * lerp(RestingInsetRadiusFraction, 1f, progress) *
                                if (renderWithLowOverhead) 1f else dampedDragAnimation.scaleY,
                            alpha = lerp(RestingInsetAlpha, 1f, progress)
                        )
                    },
                    layerBlock = if (renderWithLowOverhead) {
                        {
                            val (sx, sy) = dropletScale(dampedDragAnimation)
                            scaleX = sx
                            scaleY = sy
                        }
                    }
                    else null,
                    onDrawSurface = {
                        val progress = dampedDragAnimation.pressProgress
                        drawRect(
                            if (isLightTheme) Color.Black.copy(0.1f)
                            else Color.White.copy(0.1f),
                            alpha = 1f - progress
                        )
                        drawRect(Color.Black.copy(alpha = 0.03f * progress))
                        val glow = progress * pressGlow.fastCoerceIn(0f, 1f)
                        if (glow > 0f) {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.30f * glow),
                                        Color.White.copy(alpha = 0.06f * glow)
                                    )
                                ),
                                blendMode = BlendMode.Plus
                            )
                        }
                    }
                )
        )
    }
}

private const val DropletPressedScale = 78f / 56f
private const val DropletIconScale = 1.05f
private const val RestingInsetAlpha = 0.5f
private const val RestingInsetRadiusFraction = 0.75f

private fun dropletScale(motion: PrismalSpringMotion): Pair<Float, Float> {
    val velocity = motion.velocity / 10f
    val sx = motion.scaleX / (1f - (velocity * 0.75f).fastCoerceIn(-0.2f, 0.2f))
    val sy = motion.scaleY * (1f - (velocity * 0.25f).fastCoerceIn(-0.2f, 0.2f))
    return sx to sy
}

/** Scale applied to the tab content while the droplet is pressed (the library's own is internal). */
private val LocalRayTabScale = staticCompositionLocalOf<() -> Float> { { 1f } }

/** Single tab item for [RayGlassBottomTabs]. */
@Composable
fun RowScope.RayGlassBottomTab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val scale = LocalRayTabScale.current
    Column(
        modifier
            .clip(PrismalCapsule())
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .fillMaxHeight()
            .weight(1f)
            .graphicsLayer {
                val s = scale()
                scaleX = s
                scaleY = s
            },
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

