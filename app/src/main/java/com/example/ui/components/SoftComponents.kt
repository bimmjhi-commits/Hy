package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalSoftColors
import kotlinx.coroutines.delay

fun Modifier.pressScale(interactionSource: MutableInteractionSource): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "press_scale",
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    elevation: Dp = 10.dp,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit,
) {
    val softColors = LocalSoftColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val cardModifier = if (elevation > 0.dp) {
        modifier.shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = softColors.softShadow,
            spotColor = softColors.softShadow,
        )
    } else {
        modifier
    }
    Surface(
        modifier = cardModifier,
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, softColors.cardBorder),
    ) {
        Column(content = content)
    }
}

@Composable
fun ThemeToggleButton(
    themeMode: AppThemeMode,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val softColors = LocalSoftColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = softColors.themeToggleBg,
        animationSpec = tween(durationMillis = 220),
        label = "theme_toggle_bg",
    )
    val iconColor by animateColorAsState(
        targetValue = softColors.themeToggleIcon,
        animationSpec = tween(durationMillis = 220),
        label = "theme_toggle_icon",
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .pressScale(interactionSource),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onToggleTheme,
                )
                .testTag("top_theme_toggle_button"),
            shape = CircleShape,
            color = bgColor,
        ) {
            Box(contentAlignment = Alignment.Center) {
                AnimatedContent(
                    targetState = themeMode,
                    transitionSpec = {
                        (scaleIn(initialScale = 0.7f, animationSpec = tween(220)) + fadeIn(tween(200)))
                            .togetherWith(
                                scaleOut(targetScale = 0.7f, animationSpec = tween(180)) + fadeOut(tween(150)),
                            )
                    },
                    label = "theme_icon_switch",
                ) { mode ->
                    Icon(
                        imageVector = if (mode == AppThemeMode.DARK_SOFT) {
                            Icons.Rounded.WbSunny
                        } else {
                            Icons.Rounded.NightsStay
                        },
                        contentDescription = stringResource(
                            if (mode == AppThemeMode.DARK_SOFT) {
                                R.string.toggle_theme_to_light_cd
                            } else {
                                R.string.toggle_theme_to_dark_cd
                            },
                        ),
                        tint = iconColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun MenuDrawerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val softColors = LocalSoftColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = softColors.themeToggleBg,
        animationSpec = tween(durationMillis = 220),
        label = "drawer_btn_bg",
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .pressScale(interactionSource),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick,
                )
                .testTag("top_menu_drawer_button"),
            shape = CircleShape,
            color = bgColor,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = stringResource(R.string.open_drawer_cd),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(21.dp),
                )
            }
        }
    }
}

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String,
    themeMode: AppThemeMode,
    onOpenDrawer: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        MenuDrawerButton(onClick = onOpenDrawer)

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        ThemeToggleButton(
            themeMode = themeMode,
            onToggleTheme = onToggleTheme,
        )
    }
}

@Composable
fun CopyActionButton(
    onCopyClick: () -> Unit,
    canCopy: Boolean = true,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    defaultContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    defaultContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    showIconOnDefault: Boolean = true,
) {
    val softColors = LocalSoftColors.current
    val interactionSource = remember { MutableInteractionSource() }
    var copiedTick by remember { mutableIntStateOf(0) }
    var isCopied by remember { mutableStateOf(false) }

    LaunchedEffect(copiedTick) {
        if (copiedTick > 0) {
            isCopied = true
            delay(1100L)
            isCopied = false
        }
    }

    val containerColor by animateColorAsState(
        targetValue = if (isCopied) softColors.copySuccessBg else defaultContainerColor,
        animationSpec = tween(durationMillis = 200),
        label = "copy_btn_bg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isCopied) softColors.copySuccessContent else defaultContentColor,
        animationSpec = tween(durationMillis = 200),
        label = "copy_btn_fg",
    )

    Button(
        onClick = {
            if (canCopy) {
                copiedTick++
            }
            onCopyClick()
        },
        modifier = modifier.pressScale(interactionSource),
        interactionSource = interactionSource,
        shape = shape,
        contentPadding = contentPadding,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
    ) {
        AnimatedContent(
            targetState = isCopied,
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(150))
            },
            label = "copy_btn_label",
        ) { copied ->
            if (copied) {
                Text(
                    text = stringResource(R.string.action_copied_check),
                    style = MaterialTheme.typography.labelMedium,
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (showIconOnDefault) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.action_copy),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = stringResource(R.string.action_copy),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
fun CopiedFloatingToast(
    message: String?,
    modifier: Modifier = Modifier,
) {
    val softColors = LocalSoftColors.current
    AnimatedVisibility(
        visible = message != null,
        modifier = modifier,
        enter = slideInVertically(
            initialOffsetY = { it / 2 },
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        ) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
    ) {
        Surface(
            shape = CircleShape,
            color = softColors.toastBackground,
            shadowElevation = 8.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = softColors.toastContent,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = message.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = softColors.toastContent,
                )
            }
        }
    }
}
