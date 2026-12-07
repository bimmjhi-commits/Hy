package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CopyHistoryItem
import com.example.data.PreviewTextSize
import com.example.domain.FontStyleItem
import com.example.domain.TextDividerCatalog
import com.example.ui.StyleFontUiState
import com.example.ui.components.ScreenHeader
import com.example.ui.components.SoftCard
import com.example.ui.components.pressScale
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.delay

private enum class StyleSubTab {
    ABC,
    FAVORITES,
    DESIGN,
    HISTORY,
}

private data class StyleSheetTarget(
    val id: String,
    val title: String,
    val text: String,
    val canFavorite: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StyleFontScreen(
    uiState: StyleFontUiState,
    themeMode: AppThemeMode,
    previewTextSize: PreviewTextSize,
    favoriteStyleIds: Set<String>,
    copyHistory: List<CopyHistoryItem>,
    isOverlayOpen: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleTheme: () -> Unit,
    onInputChange: (String) -> Unit,
    onCopyStyle: (text: String, styleName: String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var selectedSubTab by rememberSaveable { mutableStateOf(StyleSubTab.ABC) }
    var sheetTarget by remember { mutableStateOf<StyleSheetTarget?>(null) }

    BackHandler(enabled = !isOverlayOpen && sheetTarget == null && selectedSubTab != StyleSubTab.ABC) {
        selectedSubTab = StyleSubTab.ABC
    }

    val favoriteStyles = remember(uiState.styles, favoriteStyleIds) {
        uiState.styles.filter { it.id in favoriteStyleIds }
    }
    val dividers = remember { TextDividerCatalog.dividers }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
        ) {
            // Fixed top section: Header + 1-line 48dp Input + 4 horizontal sub-tabs
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ScreenHeader(
                    title = stringResource(R.string.style_font_title),
                    subtitle = stringResource(R.string.style_font_subtitle),
                    themeMode = themeMode,
                    onOpenDrawer = onOpenDrawer,
                    onToggleTheme = onToggleTheme,
                )

                // Single-line 48dp compact input bar
                SoftCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    cornerRadius = 16.dp,
                    elevation = 10.dp,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (uiState.inputText.isEmpty()) {
                            Text(
                                text = stringResource(R.string.style_font_input_hint),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = uiState.inputText,
                            onValueChange = onInputChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("style_font_input"),
                            singleLine = true,
                            maxLines = 1,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        )
                    }
                }

                // 4 horizontal tabs: ABC, Favorit, Desain, History
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StyleSubTabButton(
                        label = stringResource(R.string.style_tab_abc),
                        icon = null,
                        badgeText = "ABC",
                        selected = selectedSubTab == StyleSubTab.ABC,
                        onClick = { selectedSubTab = StyleSubTab.ABC },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("style_tab_abc"),
                    )

                    StyleSubTabButton(
                        label = stringResource(R.string.style_tab_favorites),
                        icon = Icons.Rounded.Favorite,
                        badgeText = null,
                        selected = selectedSubTab == StyleSubTab.FAVORITES,
                        onClick = { selectedSubTab = StyleSubTab.FAVORITES },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("style_tab_favorites"),
                    )

                    StyleSubTabButton(
                        label = stringResource(R.string.style_tab_design),
                        icon = Icons.Rounded.Star,
                        badgeText = null,
                        selected = selectedSubTab == StyleSubTab.DESIGN,
                        onClick = { selectedSubTab = StyleSubTab.DESIGN },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("style_tab_design"),
                    )

                    StyleSubTabButton(
                        label = stringResource(R.string.style_tab_history),
                        icon = Icons.Rounded.History,
                        badgeText = null,
                        selected = selectedSubTab == StyleSubTab.HISTORY,
                        onClick = { selectedSubTab = StyleSubTab.HISTORY },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("style_tab_history"),
                    )
                }
            }

            // Tab content changes immediately without page reload
            AnimatedContent(
                targetState = selectedSubTab,
                transitionSpec = {
                    fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                },
                label = "style_subtab_content",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) { currentSubTab ->
                when (currentSubTab) {
                    StyleSubTab.ABC -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            itemsIndexed(
                                items = uiState.styles,
                                key = { _, item -> item.id },
                            ) { index, item ->
                                StyleTextCard(
                                    index = index,
                                    item = item,
                                    previewTextSize = previewTextSize,
                                    onCardClick = { onCopyStyle(item.styledText, item.name) },
                                    onMoreClick = {
                                        sheetTarget = StyleSheetTarget(
                                            id = item.id,
                                            title = item.name,
                                            text = item.styledText,
                                            canFavorite = true,
                                        )
                                    },
                                )
                            }

                            item(key = "bottom_spacer_abc") {
                                Spacer(modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    StyleSubTab.FAVORITES -> {
                        if (favoriteStyles.isEmpty()) {
                            EmptySubTabState(
                                message = stringResource(R.string.style_tab_favorites_empty),
                                modifier = Modifier.testTag("favorites_empty_text"),
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                itemsIndexed(
                                    items = favoriteStyles,
                                    key = { _, item -> item.id },
                                ) { index, item ->
                                    StyleTextCard(
                                        index = index,
                                        item = item,
                                        previewTextSize = previewTextSize,
                                        onCardClick = { onCopyStyle(item.styledText, item.name) },
                                        onMoreClick = {
                                            sheetTarget = StyleSheetTarget(
                                                id = item.id,
                                                title = item.name,
                                                text = item.styledText,
                                                canFavorite = true,
                                            )
                                        },
                                    )
                                }

                                item(key = "bottom_spacer_fav") {
                                    Spacer(modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    StyleSubTab.DESIGN -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(
                                items = dividers,
                                key = { it.id },
                            ) { dividerItem ->
                                SimpleTextActionCard(
                                    label = dividerItem.name,
                                    contentText = dividerItem.pattern,
                                    fontSizeSp = previewTextSize.fontSizeSp,
                                    lineHeightSp = previewTextSize.lineHeightSp,
                                    onCardClick = { onCopyStyle(dividerItem.pattern, dividerItem.name) },
                                    onMoreClick = {
                                        sheetTarget = StyleSheetTarget(
                                            id = dividerItem.id,
                                            title = dividerItem.name,
                                            text = dividerItem.pattern,
                                            canFavorite = false,
                                        )
                                    },
                                    testTag = "design_card_${dividerItem.id}",
                                    moreTestTag = "more_options_button_${dividerItem.id}",
                                )
                            }

                            item(key = "bottom_spacer_design") {
                                Spacer(modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    StyleSubTab.HISTORY -> {
                        if (copyHistory.isEmpty()) {
                            EmptySubTabState(
                                message = stringResource(R.string.style_tab_history_empty),
                                modifier = Modifier.testTag("history_tab_empty_text"),
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(
                                    items = copyHistory,
                                    key = { it.id },
                                ) { entry ->
                                    val entryTitle = entry.sourceLabel.ifBlank {
                                        stringResource(R.string.style_tab_history)
                                    }
                                    SimpleTextActionCard(
                                        label = entryTitle,
                                        contentText = entry.text,
                                        fontSizeSp = previewTextSize.fontSizeSp,
                                        lineHeightSp = previewTextSize.lineHeightSp,
                                        onCardClick = { onCopyStyle(entry.text, entryTitle) },
                                        onMoreClick = {
                                            sheetTarget = StyleSheetTarget(
                                                id = entry.id,
                                                title = entryTitle,
                                                text = entry.text,
                                                canFavorite = false,
                                            )
                                        },
                                        testTag = "history_tab_card_${entry.id}",
                                        moreTestTag = "more_options_button_${entry.id}",
                                    )
                                }

                                item(key = "bottom_spacer_history") {
                                    Spacer(modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val activeTarget = sheetTarget
    if (activeTarget != null) {
        BackHandler { sheetTarget = null }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val isFavorite = activeTarget.canFavorite && activeTarget.id in favoriteStyleIds

        ModalBottomSheet(
            onDismissRequest = { sheetTarget = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = activeTarget.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = activeTarget.text,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = previewTextSize.fontSizeSp.sp,
                        lineHeight = previewTextSize.lineHeightSp.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )

                StyleSheetActionRow(
                    icon = Icons.Rounded.Share,
                    label = stringResource(R.string.style_font_action_share),
                    iconTint = MaterialTheme.colorScheme.primary,
                    onClick = {
                        sheetTarget = null
                        shareStyledText(context, activeTarget.text)
                    },
                    modifier = Modifier.testTag("sheet_action_share"),
                )

                StyleSheetActionRow(
                    icon = Icons.Rounded.ContentCopy,
                    label = stringResource(R.string.style_font_action_copy),
                    iconTint = MaterialTheme.colorScheme.primary,
                    onClick = {
                        sheetTarget = null
                        onCopyStyle(activeTarget.text, activeTarget.title)
                    },
                    modifier = Modifier.testTag("sheet_action_copy"),
                )

                if (activeTarget.canFavorite) {
                    StyleSheetActionRow(
                        icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        label = stringResource(R.string.style_font_action_favorite),
                        iconTint = if (isFavorite) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        onClick = {
                            onToggleFavorite(activeTarget.id)
                        },
                        modifier = Modifier.testTag("sheet_action_favorite"),
                    )
                }
            }
        }
    }
}

@Composable
private fun StyleSubTabButton(
    label: String,
    icon: ImageVector?,
    badgeText: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier
            .height(54.dp)
            .pressScale(interactionSource)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick,
            ),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = if (selected) {
            null
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp),
                )
            } else if (badgeText != null) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                    ),
                    color = contentColor,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StyleTextCard(
    index: Int,
    item: FontStyleItem,
    previewTextSize: PreviewTextSize,
    onCardClick: () -> Unit,
    onMoreClick: () -> Unit,
) {
    var visible by remember(item.id) { mutableStateOf(false) }
    LaunchedEffect(item.id) {
        delay((index.coerceAtMost(8) * 28L))
        visible = true
    }

    val itemAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "font_item_alpha",
    )
    val itemOffsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 28f,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "font_item_offset",
    )

    SimpleTextActionCard(
        label = item.name,
        contentText = item.styledText,
        fontSizeSp = previewTextSize.fontSizeSp,
        lineHeightSp = previewTextSize.lineHeightSp,
        onCardClick = onCardClick,
        onMoreClick = onMoreClick,
        testTag = "font_card_${item.id}",
        moreTestTag = "more_options_button_${item.id}",
        modifier = Modifier.graphicsLayer {
            alpha = itemAlpha
            translationY = itemOffsetY
        },
    )
}

@Composable
private fun SimpleTextActionCard(
    label: String,
    contentText: String,
    fontSizeSp: Int,
    lineHeightSp: Int,
    onCardClick: () -> Unit,
    onMoreClick: () -> Unit,
    testTag: String,
    moreTestTag: String,
    modifier: Modifier = Modifier,
) {
    val cardInteraction = remember { MutableInteractionSource() }
    val moreInteraction = remember { MutableInteractionSource() }

    SoftCard(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(cardInteraction)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = cardInteraction,
                indication = ripple(),
                onClick = onCardClick,
            )
            .testTag(testTag),
        cornerRadius = 20.dp,
        elevation = 8.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = contentText,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = fontSizeSp.sp,
                        lineHeight = lineHeightSp.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onMoreClick,
                interactionSource = moreInteraction,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .pressScale(moreInteraction)
                    .testTag(moreTestTag),
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = stringResource(R.string.style_font_more_options_cd),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EmptySubTabState(
    message: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        SoftCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            elevation = 8.dp,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
            )
        }
    }
}

@Composable
private fun StyleSheetActionRow(
    icon: ImageVector,
    label: String,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .pressScale(interactionSource)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick,
            ),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

private fun shareStyledText(context: Context, styledText: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, styledText)
    }
    val chooser = Intent.createChooser(sendIntent, context.getString(R.string.style_font_action_share))
    context.startActivity(chooser)
}
