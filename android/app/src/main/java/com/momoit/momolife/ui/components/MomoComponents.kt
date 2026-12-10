package com.momoit.momolife.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Note
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.momoit.momolife.R
import com.momoit.momolife.core.AppDestination
import com.momoit.momolife.core.RecordKind
import com.momoit.momolife.ui.theme.LocalMomoColors
import com.momoit.momolife.ui.theme.LocalTouchMin

fun iconForKind(kind: RecordKind): ImageVector = when (kind) {
    RecordKind.RENEWAL -> Icons.Rounded.Autorenew
    RecordKind.LOAN -> Icons.Rounded.CurrencyRupee
    RecordKind.TASK -> Icons.Rounded.CheckBox
    RecordKind.MEMORY -> Icons.AutoMirrored.Rounded.Note
}

@Composable
fun MomoTopBar(
    title: String,
    showBack: Boolean = false,
    onBack: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    val colors = LocalMomoColors.current
    val touchMin = LocalTouchMin.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            if (showBack && onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.sizeIn(minWidth = touchMin, minHeight = touchMin)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                }
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, content = trailing)
    }
}

@Composable
fun MomoTagPill(
    text: String,
    fg: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MomoPrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    useAiAccent: Boolean = false,
    singleLine: Boolean = false,
    compactPadding: Boolean = false
) {
    val colors = LocalMomoColors.current
    val touchMin = LocalTouchMin.current
    val haptics = LocalHapticFeedback.current
    Button(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        contentPadding = if (compactPadding) PaddingValues(horizontal = 8.dp, vertical = 10.dp) else ButtonDefaults.ContentPadding,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (useAiAccent) colors.btnAiBg else colors.btnPrimaryBg,
            contentColor = if (useAiAccent) colors.btnAiFg else colors.btnPrimaryFg
        ),
        modifier = modifier.defaultMinSize(minWidth = touchMin, minHeight = touchMin)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            maxLines = if (singleLine) 1 else Int.MAX_VALUE,
            softWrap = !singleLine
        )
    }
}

@Composable
fun MomoSecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    singleLine: Boolean = false,
    compactPadding: Boolean = false
) {
    val colors = LocalMomoColors.current
    val touchMin = LocalTouchMin.current
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        contentPadding = if (compactPadding) PaddingValues(horizontal = 8.dp, vertical = 10.dp) else ButtonDefaults.ContentPadding,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.btnSecBg,
            contentColor = colors.btnSecFg
        ),
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = modifier.defaultMinSize(minWidth = touchMin, minHeight = touchMin)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            maxLines = if (singleLine) 1 else Int.MAX_VALUE,
            softWrap = !singleLine
        )
    }
}

@Composable
fun MomoDangerButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMomoColors.current
    val touchMin = LocalTouchMin.current
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.btnDangerBg,
            contentColor = colors.btnDangerFg
        ),
        modifier = modifier.defaultMinSize(minWidth = touchMin, minHeight = touchMin)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun MomoComposerBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onSubmit: () -> Unit,
    onVoiceHint: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    submitIcon: ImageVector = Icons.AutoMirrored.Rounded.Send
) {
    val colors = LocalMomoColors.current
    val touchMin = LocalTouchMin.current
    Surface(
        color = colors.bgSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.2.dp, colors.borderStrong),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            TextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = {
                    Text(
                        text = placeholder,
                        color = colors.textMuted,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSubmit() }),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                ),
                modifier = Modifier.weight(1f)
            )
            if (onVoiceHint != null) {
                IconButton(
                    onClick = onVoiceHint,
                    modifier = Modifier.sizeIn(minWidth = touchMin, minHeight = touchMin)
                ) {
                    Icon(Icons.Rounded.MicNone, contentDescription = "Voice preview", tint = colors.textSecondary)
                }
            }
            Surface(
                color = colors.btnAiBg,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .sizeIn(minWidth = touchMin, minHeight = touchMin)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onSubmit)
                    .semantics { contentDescription = "Send" }
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                    Icon(submitIcon, contentDescription = null, tint = colors.btnAiFg)
                }
            }
        }
    }
}

@Composable
fun MomoBottomNavigation(
    current: AppDestination,
    telugu: Boolean,
    onSelect: (AppDestination) -> Unit
) {
    val colors = LocalMomoColors.current
    val touchMin = LocalTouchMin.current
    val items = listOf(
        Triple(AppDestination.TODAY, if (telugu) "ఈ రోజు" else "Today", Icons.Rounded.WbSunny),
        Triple(AppDestination.MOMO_AI, "MOMO AI", null),
        Triple(AppDestination.CAPTURE, if (telugu) "నమోదు" else "Capture", Icons.Rounded.AddCircleOutline),
        Triple(AppDestination.MEMORY, if (telugu) "మెమరీ" else "Memory", Icons.Rounded.Bookmarks)
    )

    Surface(
        color = colors.bgSurface,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (dest, label, icon) ->
                val selected = current == dest
                val bg = if (selected) colors.bgPersonal else Color.Transparent
                val tint = if (selected) colors.accentPrimary else colors.textMuted
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = touchMin)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bg)
                        .clickable { onSelect(dest) }
                        .padding(vertical = 6.dp)
                ) {
                    if (icon == null) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(colors.bgAi)
                                .border(1.dp, colors.accentAi.copy(alpha = 0.45f), CircleShape)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.brand_symbol_color),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(text = label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun MomoNavigationRail(
    current: AppDestination,
    telugu: Boolean,
    onSelect: (AppDestination) -> Unit
) {
    val colors = LocalMomoColors.current
    val items = listOf(
        Triple(AppDestination.TODAY, if (telugu) "ఈ రోజు" else "Today", Icons.Rounded.WbSunny),
        Triple(AppDestination.MOMO_AI, "MOMO AI", null),
        Triple(AppDestination.CAPTURE, if (telugu) "నమోదు" else "Capture", Icons.Rounded.AddCircleOutline),
        Triple(AppDestination.MEMORY, if (telugu) "మెమరీ" else "Memory", Icons.Rounded.Bookmarks)
    )
    NavigationRail(
        containerColor = colors.bgSurface,
        modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(Modifier.height(16.dp))
        items.forEach { (dest, label, icon) ->
            val selected = current == dest
            NavigationRailItem(
                selected = selected,
                onClick = { onSelect(dest) },
                icon = {
                    if (icon == null) {
                        Image(
                            painter = painterResource(R.drawable.brand_symbol_color),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Icon(icon, contentDescription = null)
                    }
                },
                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = colors.accentPrimary,
                    selectedTextColor = colors.accentPrimary,
                    indicatorColor = colors.bgPersonal,
                    unselectedIconColor = colors.textMuted,
                    unselectedTextColor = colors.textMuted
                )
            )
        }
    }
}

/**
 * Shared inspectable local Portable JSON Export preview dialog used by Memory and Quick Prefs.
 */
@Composable
fun MomoPortableJsonDialog(
    jsonText: String,
    telugu: Boolean,
    onDismiss: () -> Unit
) {
    val colors = LocalMomoColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSurface,
        title = {
            Text(
                text = if (telugu) "పోర్టబుల్ JSON ఎగుమతి (స్థానికం)" else "Portable JSON Export (Local Preview)",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (telugu) {
                        "ఇది మీ పరికరంలోని ఎన్‌క్రిప్టెడ్ నిల్వ నుండి స్థానికంగా రూపొందించిన ప్రివ్యూ మాత్రమే — క్లౌడ్‌కు పంపబడదు."
                    } else {
                        "Local on-device preview generated from your vault — zero cloud upload."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                Surface(
                    color = colors.bgSubtle,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 280.dp)
                ) {
                    SelectionContainer {
                        Text(
                            text = jsonText,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = colors.textPrimary,
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            MomoPrimaryButton(
                label = if (telugu) "మూసివేయి" else "Close",
                onClick = onDismiss
            )
        }
    )
}
