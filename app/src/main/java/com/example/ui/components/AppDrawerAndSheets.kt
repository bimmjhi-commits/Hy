package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.core.net.toUri
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.ui.theme.DarkSoftBackground
import com.example.ui.theme.DarkSoftCardBorder
import com.example.ui.theme.DarkSoftOnSurfaceVariant
import com.example.ui.theme.DarkSoftPrimary
import com.example.ui.theme.DarkSoftSurface
import com.example.ui.theme.DarkSoftSurfaceVariant
import com.example.update.AppUpdateChecker

@Composable
fun StylishDrawerContent(
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onShareApp: () -> Unit,
    onSendFeedback: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val appVersion = AppUpdateChecker.CURRENT_VERSION

    ModalDrawerSheet(
        modifier = modifier
            .widthIn(max = 310.dp)
            .testTag("navigation_drawer_sheet"),
        drawerContainerColor = DarkSoftBackground,
        drawerContentColor = Color.White,
        windowInsets = WindowInsets.safeDrawing,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Small header: StylishKit logo + StylishKit text
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, DarkSoftPrimary.copy(alpha = 0.65f)),
                    color = DarkSoftSurface,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.stylishtext_icon),
                        contentDescription = stringResource(R.string.kamu_avatar_cd),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                    )
                }

                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = DarkSoftCardBorder,
            )

            DrawerMenuItem(
                icon = Icons.Rounded.Settings,
                title = stringResource(R.string.menu_settings_title),
                subtitle = stringResource(R.string.menu_settings_subtitle),
                onClick = onOpenSettings,
                modifier = Modifier.testTag("drawer_menu_settings"),
            )

            DrawerMenuItem(
                icon = Icons.Rounded.Info,
                title = stringResource(R.string.menu_about_title),
                subtitle = stringResource(R.string.menu_about_subtitle, appVersion),
                onClick = onOpenAbout,
                modifier = Modifier.testTag("drawer_menu_about"),
            )

            DrawerMenuItem(
                icon = Icons.Rounded.Share,
                title = stringResource(R.string.menu_share_title),
                subtitle = stringResource(R.string.menu_share_subtitle),
                onClick = onShareApp,
                modifier = Modifier.testTag("drawer_menu_share"),
            )

            DrawerMenuItem(
                icon = Icons.Rounded.Email,
                title = stringResource(R.string.menu_feedback_title),
                subtitle = stringResource(R.string.menu_feedback_subtitle),
                onClick = onSendFeedback,
                modifier = Modifier.testTag("drawer_menu_feedback"),
            )
        }
    }
}

@Composable
private fun DrawerMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interactionSource)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                onClick = onClick,
            ),
        shape = RoundedCornerShape(18.dp),
        color = DarkSoftSurface,
        border = BorderStroke(1.dp, DarkSoftCardBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(12.dp),
                color = DarkSoftSurfaceVariant,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = DarkSoftPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkSoftOnSurfaceVariant,
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = DarkSoftOnSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppModalSheets(
    showSettingsSheet: Boolean,
    showHistorySheet: Boolean,
    showFavoritesSheet: Boolean,
    showAboutSheet: Boolean,
    previewTextSize: PreviewTextSize,
    favoriteStyles: List<FontStyleItem>,
    copyHistory: List<CopyHistoryItem>,
    isCheckingUpdate: Boolean,
    onDismissSettings: () -> Unit,
    onOpenHistory: () -> Unit,
    onDismissHistory: () -> Unit,
    onOpenFavorites: () -> Unit,
    onDismissFavorites: () -> Unit,
    onDismissAbout: () -> Unit,
    onPreviewTextSizeChange: (PreviewTextSize) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCopyText: (text: String, sourceLabel: String) -> Unit,
    onClearHistory: () -> Unit,
    onCheckForUpdate: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val appVersion = AppUpdateChecker.CURRENT_VERSION

    if (showSettingsSheet) {
        BackHandler { onDismissSettings() }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val closeInteraction = remember { MutableInteractionSource() }
        ModalBottomSheet(
            onDismissRequest = onDismissSettings,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = stringResource(R.string.settings_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text = stringResource(R.string.settings_preview_size_section),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PreviewSizePill(
                        label = stringResource(R.string.preview_size_small),
                        selected = previewTextSize == PreviewTextSize.SMALL,
                        onClick = { onPreviewTextSizeChange(PreviewTextSize.SMALL) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preview_size_small"),
                    )
                    PreviewSizePill(
                        label = stringResource(R.string.preview_size_medium),
                        selected = previewTextSize == PreviewTextSize.MEDIUM,
                        onClick = { onPreviewTextSizeChange(PreviewTextSize.MEDIUM) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preview_size_medium"),
                    )
                    PreviewSizePill(
                        label = stringResource(R.string.preview_size_large),
                        selected = previewTextSize == PreviewTextSize.LARGE,
                        onClick = { onPreviewTextSizeChange(PreviewTextSize.LARGE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preview_size_large"),
                    )
                }

                Text(
                    text = stringResource(R.string.settings_more_section),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp),
                )

                SettingsActionRowCard(
                    icon = Icons.Rounded.History,
                    title = stringResource(R.string.settings_history_title),
                    subtitle = if (copyHistory.isEmpty()) {
                        stringResource(R.string.settings_history_subtitle_empty)
                    } else {
                        stringResource(R.string.settings_history_subtitle_count, copyHistory.size)
                    },
                    onClick = onOpenHistory,
                    modifier = Modifier.testTag("settings_menu_history"),
                )

                SettingsActionRowCard(
                    icon = Icons.Rounded.Favorite,
                    title = stringResource(R.string.settings_favorites_title),
                    subtitle = if (favoriteStyles.isEmpty()) {
                        stringResource(R.string.settings_favorites_subtitle_empty)
                    } else {
                        stringResource(R.string.settings_favorites_subtitle_count, favoriteStyles.size)
                    },
                    onClick = onOpenFavorites,
                    modifier = Modifier.testTag("settings_menu_favorites"),
                )

                SettingsActionRowCard(
                    icon = Icons.Rounded.SystemUpdate,
                    title = stringResource(R.string.update_check_title),
                    subtitle = if (isCheckingUpdate) {
                        stringResource(R.string.update_checking_msg)
                    } else {
                        stringResource(R.string.update_check_subtitle)
                    },
                    onClick = {
                        if (!isCheckingUpdate) onCheckForUpdate()
                    },
                    modifier = Modifier.testTag("settings_menu_check_update"),
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onDismissSettings,
                    interactionSource = closeInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .pressScale(closeInteraction),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }

    if (showHistorySheet) {
        BackHandler { onDismissHistory() }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val clearAllInteraction = remember { MutableInteractionSource() }
        val closeInteraction = remember { MutableInteractionSource() }
        ModalBottomSheet(
            onDismissRequest = onDismissHistory,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.history_sheet_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FilledTonalButton(
                        onClick = {
                            onClearHistory()
                            onShowMessage(context.getString(R.string.history_cleared_toast))
                        },
                        enabled = copyHistory.isNotEmpty(),
                        interactionSource = clearAllInteraction,
                        modifier = Modifier
                            .pressScale(clearAllInteraction)
                            .testTag("history_clear_all_button"),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.primary,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = stringResource(R.string.history_clear_all),
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.history_clear_all),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }

                if (copyHistory.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            text = stringResource(R.string.history_empty_message),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 28.dp),
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(
                            items = copyHistory,
                            key = { it.id },
                        ) { entry ->
                            HistoryItemCard(
                                item = entry,
                                onClick = { onCopyText(entry.text, entry.sourceLabel) },
                            )
                        }
                    }
                }

                Button(
                    onClick = onDismissHistory,
                    interactionSource = closeInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .pressScale(closeInteraction),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }

    if (showFavoritesSheet) {
        BackHandler { onDismissFavorites() }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val closeInteraction = remember { MutableInteractionSource() }
        ModalBottomSheet(
            onDismissRequest = onDismissFavorites,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.favorites_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                if (favoriteStyles.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            text = stringResource(R.string.favorites_empty_message),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 28.dp),
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(
                            items = favoriteStyles,
                            key = { it.id },
                        ) { styleItem ->
                            FavoriteStyleCard(
                                item = styleItem,
                                previewTextSize = previewTextSize,
                                onRemoveFavorite = { onToggleFavorite(styleItem.id) },
                                onCopyClick = { onCopyText(styleItem.styledText, styleItem.name) },
                            )
                        }
                    }
                }

                Button(
                    onClick = onDismissFavorites,
                    interactionSource = closeInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .pressScale(closeInteraction),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }

    if (showAboutSheet) {
        BackHandler { onDismissAbout() }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val closeInteraction = remember { MutableInteractionSource() }
        ModalBottomSheet(
            onDismissRequest = onDismissAbout,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.stylishtext_icon),
                        contentDescription = stringResource(R.string.kamu_avatar_cd),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = stringResource(R.string.about_version_label, appVersion),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )

                Text(
                    text = stringResource(R.string.about_details),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(4.dp))

                FilledTonalButton(
                    onClick = {
                        if (!isCheckingUpdate) onCheckForUpdate()
                    },
                    enabled = !isCheckingUpdate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("about_check_update_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        text = if (isCheckingUpdate) {
                            stringResource(R.string.update_checking_msg)
                        } else {
                            stringResource(R.string.update_check_title)
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Button(
                    onClick = onDismissAbout,
                    interactionSource = closeInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .pressScale(closeInteraction),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewSizePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .height(48.dp)
            .pressScale(interactionSource)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick,
            ),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@Composable
private fun SettingsActionRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interactionSource)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick,
            ),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HistoryItemCard(
    item: CopyHistoryItem,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick,
            )
            .testTag("history_item_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (item.sourceLabel.isNotBlank()) {
                    Text(
                        text = item.sourceLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = item.text,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.history_tap_to_copy),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = stringResource(R.string.action_copy),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun FavoriteStyleCard(
    item: FontStyleItem,
    previewTextSize: PreviewTextSize,
    onRemoveFavorite: () -> Unit,
    onCopyClick: () -> Unit,
) {
    val starInteraction = remember { MutableInteractionSource() }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("favorite_item_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = item.styledText,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = previewTextSize.fontSizeSp.sp,
                        lineHeight = previewTextSize.lineHeightSp.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onRemoveFavorite,
                interactionSource = starInteraction,
                modifier = Modifier
                    .pressScale(starInteraction)
                    .testTag("favorite_sheet_remove_${item.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = stringResource(R.string.favorite_remove_cd),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }

            CopyActionButton(
                onCopyClick = onCopyClick,
            )
        }
    }
}

fun shareApp(context: Context) {
    val shareText = context.getString(R.string.share_message)
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name))
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    val chooser = Intent.createChooser(sendIntent, context.getString(R.string.share_chooser_title))
    context.startActivity(chooser)
}

fun sendFeedbackEmail(context: Context): Boolean {
    val email = context.getString(R.string.feedback_email)
    val subject = context.getString(R.string.feedback_subject)
    val body = context.getString(R.string.feedback_body)

    val mailtoUri =
        "mailto:${Uri.encode(email)}?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}"
            .toUri()
    val emailIntent = Intent(Intent.ACTION_SENDTO, mailtoUri).apply {
        putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    return try {
        context.startActivity(emailIntent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
