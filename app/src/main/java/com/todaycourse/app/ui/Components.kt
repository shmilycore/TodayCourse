package com.todaycourse.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.todaycourse.app.ui.theme.AppTheme

data class DialogSpec(
    val title: String,
    val summary: String,
    val confirmLabel: String = "知道了",
    val dismissLabel: String? = null,
    val destructive: Boolean = false,
    val onConfirm: (() -> Unit)? = null,
    val onDismiss: (() -> Unit)? = null,
)

/**
 * Shared Miuix dialog host. Must be placed inside a Miuix Scaffold.
 * Keeps the last dialog while the exit motion plays.
 */
@Composable
fun AppDialogHost(dialog: DialogSpec?, clear: () -> Unit) {
    var last by remember { mutableStateOf(dialog) }
    LaunchedEffect(dialog) {
        if (dialog != null) last = dialog
    }
    val current = dialog ?: last
    val colors = AppTheme.colors
    val haptics = LocalAppHaptics.current
    OverlayDialog(
        show = dialog != null,
        title = current?.title,
        summary = current?.summary,
        onDismissRequest = {
            haptics.tap()
            current?.onDismiss?.invoke()
            clear()
        },
    ) {
        if (current == null) return@OverlayDialog
        val confirm: () -> Unit = {
            if (current.destructive) haptics.reject() else haptics.confirm()
            clear()
            current.onConfirm?.invoke()
        }
        val dismiss: () -> Unit = {
            haptics.tap()
            clear()
            current.onDismiss?.invoke()
        }
        if (current.dismissLabel != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    text = current.dismissLabel,
                    onClick = dismiss,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColors(),
                )
                TextButton(
                    text = current.confirmLabel,
                    onClick = confirm,
                    modifier = Modifier.weight(1f),
                    colors = if (current.destructive) {
                        ButtonDefaults.textButtonColors(
                            color = colors.dangerSoft,
                            textColor = colors.danger,
                        )
                    } else {
                        ButtonDefaults.textButtonColorsPrimary()
                    },
                )
            }
        } else {
            Button(
                onClick = confirm,
                modifier = Modifier.fillMaxWidth(),
                colors = if (current.destructive) {
                    ButtonDefaults.buttonColors(
                        color = colors.dangerSoft,
                        contentColor = colors.danger,
                    )
                } else {
                    ButtonDefaults.buttonColorsPrimary()
                },
            ) {
                Text(current.confirmLabel, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(start = 4.dp, top = 24.dp, bottom = 8.dp),
        color = AppTheme.colors.inkMuted,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium,
    )
}

@Composable
fun PageTitle(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            color = AppTheme.colors.ink,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
        )
        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                modifier = Modifier.padding(top = 4.dp),
                color = AppTheme.colors.inkMuted,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Normal,
            )
        }
    }
}

@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 16,
    insidePadding: Int = 16,
    color: Color = AppTheme.colors.card,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        cornerRadius = cornerRadius.dp,
        insideMargin = PaddingValues(insidePadding.dp),
        colors = CardDefaults.defaultColors(
            color = color,
            contentColor = AppTheme.colors.ink,
        ),
        content = content,
    )
}

@Composable
fun EmptyStateCard(
    title: String,
    body: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 20) {
        Text(
            text = title,
            color = AppTheme.colors.ink,
            fontSize = 18.sp,
            lineHeight = 25.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = body,
            modifier = Modifier.padding(top = 8.dp),
            color = AppTheme.colors.inkSoft,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Normal,
        )
        if (actionLabel != null && onAction != null) {
            val haptics = LocalAppHaptics.current
            Button(
                onClick = {
                    haptics.tap()
                    onAction()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                colors = ButtonDefaults.buttonColorsPrimary(),
            ) {
                Text(actionLabel, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val haptics = LocalAppHaptics.current
    Button(
        onClick = {
            haptics.tap()
            onClick()
        },
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.buttonColorsPrimary(),
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
) {
    val colors = AppTheme.colors
    val haptics = LocalAppHaptics.current
    TextButton(
        text = text,
        onClick = {
            haptics.tap()
            onClick()
        },
        modifier = modifier,
        enabled = enabled,
        colors = if (destructive) {
            ButtonDefaults.textButtonColors(color = colors.dangerSoft, textColor = colors.danger)
        } else {
            ButtonDefaults.textButtonColors()
        },
    )
}

@Composable
fun StatusPill(text: String, positive: Boolean) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .padding(start = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Miuix Badge-like label drawn as text on a soft container; kept as a tiny status marker.
        Text(
            text = text,
            color = if (positive) colors.accent else colors.inkMuted,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        )
    }
}