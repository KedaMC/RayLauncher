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

package com.movtery.zalithlauncher.ui.screens.content.download.addon.elements

import com.movtery.zalithlauncher.ui.components.glassOutlinedTextFieldColors
import com.movtery.zalithlauncher.ui.components.effectiveBackgroundBlur
import androidx.compose.animation.AnimatedVisibility
import com.movtery.zalithlauncher.ui.components.glassRadioColors
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import com.movtery.zalithlauncher.ui.components.Checkbox
import androidx.compose.material3.Icon
import com.movtery.zalithlauncher.ui.components.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import com.movtery.zalithlauncher.ui.components.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movtery.layer_controller.utils.animateShapeAsState
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.download.addon.platform.Platform
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformDisplayLabel
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformFilterCode
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformSortField
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.components.LittleTextLabel
import com.movtery.zalithlauncher.ui.components.LiquidGlassSurface
import com.movtery.zalithlauncher.ui.components.liquidGlassBackdrop
import com.movtery.zalithlauncher.ui.components.OwnOutlinedTextField
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.animation.getAnimateTween

/**
 * 搜索资源过滤器UI
 * @param enablePlatform 是否允许更改目标平台
 * @param searchPlatform 目标平台
 * @param searchName 搜索名称
 * @param searchedVersions 搜索得到的Minecraft版本号
 * @param gameVersion 游戏版本
 * @param sortField 排序方式
 * @param allCategories 可用资源类别列表
 * @param categories 已选择的资源类别
 * @param enableModLoader 是否启用模组加载器过滤
 * @param modloaders 可用模组加载器列表
 * @param modloader 模组加载器
 * @param onModLoaderChange 模组加载器变更时
 * @param extraFilter 额外的过滤器UI
 */
@OptIn(ExperimentalMaterial3Api::class)
/** True while inside a [DownloadFilterGlass] box, so inner filter layouts don't add a second glass. */
internal val LocalInsideGlassFilter = compositionLocalOf { false }

@Composable
private fun DownloadFilterGlass(content: @Composable () -> Unit) {
    val backdrop = liquidGlassBackdrop()
    if (backdrop != null) {
        // Same glass as the entries in the result list: default blur, card tint, white text
        LiquidGlassSurface(
            backdrop = backdrop,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth(),
            containerColor = cardColor(),
            contentColor = Color.White
        ) {
            CompositionLocalProvider(LocalInsideGlassFilter provides true) {
                content()
            }
        }
    } else {
        content()
    }
}

@Composable
fun SearchFilter(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    enablePlatform: Boolean = true,
    searchPlatform: Platform,
    onPlatformChange: (Platform) -> Unit = {},
    searchName: String,
    onSearchNameChange: (String) -> Unit = {},
    onSearch: () -> Unit,
    searchedVersions: List<String>,
    gameVersion: String,
    onGameVersionChange: (String) -> Unit = {},
    sortField: PlatformSortField,
    onSortFieldChange: (PlatformSortField) -> Unit = {},
    allCategories: List<PlatformFilterCode>,
    categories: List<PlatformFilterCode>,
    onCategoryChanged: (List<PlatformFilterCode>) -> Unit = {},
    enableModLoader: Boolean = true,
    modloaders: List<PlatformDisplayLabel> = emptyList(),
    modloader: PlatformDisplayLabel? = null,
    onModLoaderChange: (PlatformDisplayLabel?) -> Unit = {},
    extraFilter: (LazyListScope.() -> Unit)? = null
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DownloadFilterGlass {
            SuggestionsText(
                value = searchName,
                onValueChange = onSearchNameChange,
                label = stringResource(R.string.download_addon_filter_search_name),
                onSearch = onSearch,
                suggestions = emptyList<String>(),
                suggestionLabel = {},
                onSuggestionClick = {}
            )
            }
        }

        item {
            DownloadFilterGlass {
            SuggestionsText(
                value = gameVersion,
                onValueChange = onGameVersionChange,
                label = stringResource(R.string.download_addon_filter_game_version),
                onSearch = onSearch,
                suggestions = searchedVersions,
                suggestionLabel = { item ->
                    Text(
                        text = item,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                onSuggestionClick = { item ->
                    onGameVersionChange(item)
                    onSearch()
                }
            )
            }
        }

        extraFilter?.invoke(this@LazyColumn)

        if (enablePlatform) {
            item {
            DownloadFilterGlass {
                PlatformListLayout(
                    modifier = Modifier.fillMaxWidth(),
                    searchPlatform = searchPlatform,
                    onPlatformChange = onPlatformChange,
                )
            }
            }
        }

        item {
            DownloadFilterGlass {
            FilterListLayout(
                modifier = Modifier.fillMaxWidth(),
                items = PlatformSortField.entries,
                selectionMode = FilterSelectionMode.Single,
                selectedItems = listOfNotNull(sortField),
                onSelectionChange = { new ->
                    new.first().takeIf { it != sortField }?.let { value ->
                        onSortFieldChange(value)
                    }
                },
                getItemLabel = { item ->
                    stringResource(item.getDisplayName())
                },
                title = stringResource(R.string.sort_by),
                cancelable = false
            )
            }
        }

        item {
            DownloadFilterGlass {
            FilterListLayout(
                modifier = Modifier.fillMaxWidth(),
                items = allCategories,
                selectionMode = FilterSelectionMode.Multiple,
                selectedItems = categories,
                onSelectionChange = { news ->
                    news.takeIf { it.toSet() != categories.toSet() }?.let { value ->
                        onCategoryChanged(value)
                    }
                },
                getItemLabel = { item ->
                    stringResource(item.getDisplayName())
                },
                title = stringResource(R.string.download_addon_filter_category)
            )
            }
        }

        if (enableModLoader) {
            item {
            DownloadFilterGlass {
                FilterListLayout(
                    modifier = Modifier.fillMaxWidth(),
                    items = modloaders,
                    selectionMode = FilterSelectionMode.Single,
                    selectedItems = listOfNotNull(modloader),
                    onSelectionChange = { new ->
                        val value = new.firstOrNull()
                        if (value != modloader) onModLoaderChange(value)
                    },
                    getItemLabel = { item ->
                        item.getDisplayName()
                    },
                    title = stringResource(R.string.download_addon_filter_modloader)
                )
            }
            }
        }
    }
}



enum class FilterSelectionMode {
    /**
     * 一次性只能选择一个项
     */
    Single,

    /**
     * 支持选择更多项
     */
    Multiple
}

/**
 * 输入框与推荐列表共用的圆角半径，列表的描边需要据此补全轮廓
 */
private val SuggestionCornerSize = 16.dp

/**
 * 带推荐列表的输入框，推荐列表在输入框下方于布局内展开，并与输入框共用同一段外轮廓
 */
@Composable
private fun <E> SuggestionsText(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    onSearch: () -> Unit,
    suggestions: List<E>,
    suggestionLabel: @Composable FlowRowScope.(E) -> Unit,
    onSuggestionClick: (E) -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused = interactionSource.collectIsFocusedAsState().value

    var expanded by remember { mutableStateOf(false) }
    val showSuggestions = expanded && suggestions.isNotEmpty()

    val colors = OutlinedTextFieldDefaults.colors()
    val borderWidth by animateDpAsState(
        if (isFocused) 2.dp else 1.dp
    )
    val borderColor by animateColorAsState(
        if (isFocused) colors.focusedIndicatorColor else colors.unfocusedIndicatorColor
    )

    val fieldShape by animateShapeAsState(
        if (showSuggestions) RoundedCornerShape(
            topStart = SuggestionCornerSize, topEnd = SuggestionCornerSize,
            bottomStart = 0.dp, bottomEnd = 0.dp
        )
        else RoundedCornerShape(SuggestionCornerSize)
    )
    val listShape = RoundedCornerShape(
        bottomStart = SuggestionCornerSize, bottomEnd = SuggestionCornerSize
    )

    //No outline around the suggestion list on glass
    val drawOutline = liquidGlassBackdrop() == null

    Column(modifier = modifier.fillMaxWidth()) {
        OwnOutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = value,
            onValueChange = onValueChange,
            shape = fieldShape,
            //Borderless on the glass box; stock outlined field otherwise
            colors = if (liquidGlassBackdrop() != null) {
                glassOutlinedTextFieldColors().copy(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    errorContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.White.copy(alpha = 0.45f),
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent
                )
            } else colors,
            label = {
                Text(text = label)
            },
            trailingIcon = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    CompositionLocalProvider(
                        LocalMinimumInteractiveComponentSize provides 0.dp
                    ) {
                        //展开/收起推荐列表
                        if (suggestions.isNotEmpty()) {
                            IconButton(
                                modifier = Modifier.size(36.dp),
                                enabled = suggestions.isNotEmpty(),
                                onClick = { expanded = !expanded }
                            ) {
                                val rotation by animateFloatAsState(
                                    targetValue = if (showSuggestions) -180f else 0f,
                                    animationSpec = getAnimateTween()
                                )
                                Icon(
                                    modifier = Modifier.rotate(rotation),
                                    painter = painterResource(R.drawable.ic_arrow_drop_down_rounded),
                                    contentDescription = stringResource(
                                        if (expanded) R.string.generic_collapse else R.string.generic_expand
                                    )
                                )
                            }
                        }

                        IconButton(
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .size(36.dp),
                            onClick = onSearch
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_search),
                                contentDescription = stringResource(R.string.generic_search)
                            )
                        }
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(
                onSearch = {
                    onSearch()
                }
            ),
            interactionSource = interactionSource
        )

        AnimatedVisibility(
            visible = showSuggestions,
            enter = expandVertically(expandFrom = Alignment.Top, animationSpec = getAnimateTween()),
            exit = shrinkVertically(animationSpec = getAnimateTween()) + fadeOut()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawWithContent {
                        drawContent()
                        if (drawOutline) drawSuggestionListOutline(borderWidth.toPx(), borderColor, SuggestionCornerSize)
                    }
                    .clip(listShape)
                    .heightIn(max = 200.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(suggestions) { item ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(
                                onClick = {
                                    onSuggestionClick(item)
                                    expanded = false
                                }
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            suggestionLabel(item)
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawSuggestionListOutline(width: Float, color: Color, cornerSize: Dp) {
    val half = width / 2
    val corner = cornerSize.toPx()
    val radius = corner - half
    val sideEnd = size.height - corner
    val path = Path().apply {
        moveTo(half, 0f)
        lineTo(half, sideEnd)
        arcTo(Rect(half, sideEnd - radius, half + radius * 2, size.height - half), 180f, -90f, false)
        lineTo(size.width - corner, size.height - half)
        arcTo(
            Rect(size.width - half - radius * 2, sideEnd - radius, size.width - half, size.height - half),
            90f, -90f, false
        )
        lineTo(size.width - half, 0f)
    }
    drawPath(path, color, style = Stroke(width))
}

/**
 * 基础过滤器UI，已经配置好合适的颜色和形状
 */
@Composable
fun BaseFilterLayout(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    influencedByBackground: Boolean = true,
    color: Color = cardColor(influencedByBackground),
    contentColor: Color = onCardColor(),
    blur: Int = effectiveBackgroundBlur(),
    glassBlur: Dp = 8.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    @Composable
    fun Content(glass: Boolean = false) {
        Column(
            modifier = if (glass) Modifier else Modifier.backgroundGlass(blur, color, influencedByBackground)
        ) { content() }
    }

    val glassBackdrop = liquidGlassBackdrop()
    if (glassBackdrop != null && LocalInsideGlassFilter.current) {
        // Already inside a filter glass box: no second glass layer
        Box(modifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier) {
            Content(glass = true)
        }
    } else if (glassBackdrop != null) {
        LiquidGlassSurface(
            backdrop = glassBackdrop,
            shape = shape,
            modifier = modifier,
            containerColor = color,
            contentColor = Color.White,
            blurRadius = glassBlur,
            onClick = onClick
        ) {
            Content(glass = true)
        }
    } else if (onClick != null) {
        Surface(
            modifier = modifier,
            shape = shape,
            color = color,
            contentColor = contentColor,
            onClick = onClick,
        ) { Content() }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = color,
            contentColor = contentColor,
        ) { Content() }
    }
}

/**
 * 列表过滤器UI
 */
@Composable
fun <E> FilterListLayout(
    title: String,
    items: List<E>,
    selectionMode: FilterSelectionMode,
    selectedItems: List<E>,
    onSelectionChange: (List<E>) -> Unit,
    getItemLabel: @Composable (E) -> String,
    modifier: Modifier = Modifier,
    selectedLabel: @Composable FlowRowScope.(E) -> Unit = { item ->
        LittleTextLabel(
            text = getItemLabel(item),
            shape = MaterialTheme.shapes.small
        )
    },
    itemLayout: @Composable (E) -> Unit = { item ->
        Text(
            text = getItemLabel(item),
            style = MaterialTheme.typography.labelMedium
        )
    },
    cancelable: Boolean = true,
    maxListHeight: Dp = 200.dp
) {
    var expanded by remember { mutableStateOf(false) }

    val selected = selectedItems.isNotEmpty()
    val isSingle = selectionMode == FilterSelectionMode.Single

    BaseFilterLayout(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth()) {
            FilterHeader(
                title = title,
                expanded = expanded,
                selected = selected,
                selectedLabels = {
                    if (selectedItems.isEmpty()) {
                        LittleTextLabel(
                            text = stringResource(R.string.download_addon_filter_none),
                            shape = MaterialTheme.shapes.small
                        )
                    } else {
                        selectedItems.forEach { item ->
                            selectedLabel(item)
                        }
                    }
                },
                cancelable = cancelable,
                onExpandToggle = { expanded = !expanded },
                onClear = { onSelectionChange(emptyList()) }
            )

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = getAnimateTween()),
                exit = shrinkVertically(animationSpec = getAnimateTween()) + fadeOut()
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxListHeight)
                        .padding(vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    items(items) { item ->
                        val isSelected = selectedItems.contains(item)
                        FilterListItem(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(all = 4.dp),
                            selected = isSelected,
                            selectionMode = selectionMode,
                            onCheckedChange = { checked ->
                                val newSelection = when {
                                    isSingle && checked -> listOf(item)
                                    !isSingle && checked -> selectedItems + item
                                    !isSingle && !checked -> selectedItems - item
                                    else -> emptyList()
                                }
                                onSelectionChange(newSelection)
                            },
                            itemLayout = {
                                itemLayout(item)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlatformListLayout(
    searchPlatform: Platform,
    onPlatformChange: (Platform) -> Unit,
    modifier: Modifier = Modifier
) {
    FilterListLayout(
        modifier = modifier,
        items = Platform.entries,
        selectionMode = FilterSelectionMode.Single,
        selectedItems = listOfNotNull(searchPlatform),
        onSelectionChange = { new ->
            new.first().takeIf { it != searchPlatform }?.let { value ->
                onPlatformChange(value)
            }
        },
        getItemLabel = { item ->
            item.displayName
        },
        selectedLabel = { item ->
            PlatformIdentifier(
                platform = item,
                shape = MaterialTheme.shapes.small
            )
        },
        itemLayout = { platform ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    modifier = Modifier.size(14.dp),
                    painter = painterResource(platform.getDrawable()),
                    contentDescription = platform.displayName
                )
                Text(
                    text = platform.displayName,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        },
        title = stringResource(R.string.download_addon_filter_search_platform),
        cancelable = false
    )
}

@Composable
private fun FilterHeader(
    title: String,
    expanded: Boolean,
    selected: Boolean,
    selectedLabels: @Composable FlowRowScope.() -> Unit,
    cancelable: Boolean,
    onExpandToggle: () -> Unit,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .clickable(onClick = onExpandToggle)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            FlowRow(
                modifier = Modifier.animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                content = selectedLabels
            )
        }

        Row(
            modifier = Modifier.padding(end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val rotation by animateFloatAsState(
                targetValue = if (expanded) -180f else 0f,
                animationSpec = getAnimateTween()
            )
            Icon(
                modifier = Modifier
                    .size(28.dp)
                    .rotate(rotation),
                painter = painterResource(R.drawable.ic_arrow_drop_down_rounded),
                contentDescription = null
            )
            AnimatedVisibility(
                visible = selected && cancelable
            ) {
                IconButton(
                    onClick = {
                        if (selected && cancelable) onClear()
                    }
                ) {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = painterResource(R.drawable.ic_deselect),
                        contentDescription = stringResource(R.string.generic_clear)
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterListItem(
    modifier: Modifier = Modifier,
    selected: Boolean,
    selectionMode: FilterSelectionMode,
    itemLayout: @Composable () -> Unit,
    onCheckedChange: (Boolean) -> Unit
) {
    val onClick = {
        val newValue = selectionMode != FilterSelectionMode.Multiple || !selected
        onCheckedChange(newValue)
    }

    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (selectionMode) {
            FilterSelectionMode.Single -> RadioButton(selected = selected, onClick = onClick, colors = glassRadioColors())
            FilterSelectionMode.Multiple -> Checkbox(checked = selected, onCheckedChange = onCheckedChange)
        }
        itemLayout()
    }
}
