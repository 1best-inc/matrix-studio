package ru.dsudomoin.claudecodegui.ui.compose.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import org.jetbrains.jewel.ui.component.Text
import ru.dsudomoin.claudecodegui.UcuBundle
import ru.dsudomoin.claudecodegui.service.SettingsService
import ru.dsudomoin.claudecodegui.ui.compose.theme.LocalClaudeColors
import ru.dsudomoin.claudecodegui.ui.compose.theme.scaledSp

/**
 * Compact title bar above the message list.
 * Shows session title with inline edit on pencil click.
 */
@Composable
fun ComposeChatTitleBar(
    title: String,
    onTitleChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    showProviderSelector: Boolean = true,
) {
    val colors = LocalClaudeColors.current
    var isEditing by remember { mutableStateOf(false) }
    var editValue by remember(title) { mutableStateOf(TextFieldValue(title, TextRange(title.length))) }
    val focusRequester = remember { FocusRequester() }
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    // Provider switching
    val settingsService = SettingsService.getInstance()
    var currentProvider by remember { mutableStateOf(settingsService.state.providerId) }
    var showProviderMenu by remember { mutableStateOf(false) }

    val providers = listOf(
        "matrix" to "Matrix",
        "claude" to "Claude"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(32.dp)
            .hoverable(interactionSource)
            .padding(horizontal = 12.dp),
    ) {
        // Provider selector
        if (showProviderSelector) {
            Box {
                val providerInteraction = remember { MutableInteractionSource() }
                val providerHovered by providerInteraction.collectIsHoveredAsState()

                Text(
                    text = providers.find { it.first == currentProvider }?.second ?: currentProvider,
                    style = TextStyle(
                        fontSize = scaledSp(11),
                        fontWeight = FontWeight.Medium,
                        color = if (providerHovered) colors.textPrimary else colors.textSecondary,
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (providerHovered) colors.hoverOverlay else Color.Transparent)
                        .hoverable(providerInteraction)
                        .clickable(onClick = { showProviderMenu = !showProviderMenu })
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .pointerHoverIcon(PointerIcon.Hand)
                )

                // Provider dropdown menu (overlay)
                if (showProviderMenu) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .zIndex(100f)
                            .offset(x = (-8).dp, y = 24.dp)
                            .background(colors.surfacePrimary, RoundedCornerShape(6.dp))
                            .clip(RoundedCornerShape(6.dp))
                            .padding(4.dp)
                    ) {
                        Column {
                            providers.forEach { (id, name) ->
                                val itemInteraction = remember { MutableInteractionSource() }
                                val itemHovered by itemInteraction.collectIsHoveredAsState()

                                Text(
                                    text = name,
                                    style = TextStyle(
                                        fontSize = scaledSp(12),
                                        color = if (id == currentProvider) colors.textPrimary else colors.textSecondary,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (itemHovered) colors.hoverOverlay else Color.Transparent)
                                        .hoverable(itemInteraction)
                                        .clickable(onClick = {
                                            currentProvider = id
                                            settingsService.state.providerId = id
                                            showProviderMenu = false
                                        })
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                        .pointerHoverIcon(PointerIcon.Hand)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.width(8.dp))
        }

        if (isEditing) {
            // Edit mode: text field + save/cancel buttons
            BasicTextField(
                value = editValue,
                onValueChange = { newValue ->
                    if (newValue.text.length <= 50) editValue = newValue
                },
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = scaledSp(13),
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                ),
                cursorBrush = SolidColor(colors.textPrimary),
                modifier = Modifier
                    .weight(1f)
                    .height(24.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(colors.surfacePrimary)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .focusRequester(focusRequester)
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            when (event.key) {
                                Key.Enter -> {
                                    val trimmed = editValue.text.trim()
                                    if (trimmed.isNotEmpty() && trimmed != title) {
                                        onTitleChange(trimmed)
                                    }
                                    isEditing = false
                                    true
                                }
                                Key.Escape -> {
                                    editValue = TextFieldValue(title, TextRange(title.length))
                                    isEditing = false
                                    true
                                }
                                else -> false
                            }
                        } else false
                    },
            )

            Spacer(Modifier.width(4.dp))

            // Save button ✓
            TitleActionButton(
                icon = "\u2713",
                onClick = {
                    val trimmed = editValue.text.trim()
                    if (trimmed.isNotEmpty() && trimmed != title) {
                        onTitleChange(trimmed)
                    }
                    isEditing = false
                },
            )
            Spacer(Modifier.width(2.dp))
            // Cancel button ✕
            TitleActionButton(
                icon = "\u2715",
                onClick = {
                    editValue = TextFieldValue(title, TextRange(title.length))
                    isEditing = false
                },
            )

            // Auto-focus when entering edit mode
            LaunchedEffect(Unit) {
                focusRequester.requestFocus()
            }
        } else {
            // Display mode: title text + pencil on hover
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontSize = scaledSp(13),
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                ),
                modifier = Modifier.weight(1f),
            )

            if (isHovered) {
                Spacer(Modifier.width(4.dp))
                TitleActionButton(
                    icon = "\u270E", // ✎
                    onClick = {
                        editValue = TextFieldValue(title, TextRange(title.length))
                        isEditing = true
                    },
                    tooltip = UcuBundle.message("chat.titleEdit"),
                )
            }
        }
    }
}

@Composable
private fun TitleActionButton(
    icon: String,
    onClick: () -> Unit,
    tooltip: String? = null,
    modifier: Modifier = Modifier,
) {
    val colors = LocalClaudeColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(22.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (isHovered) colors.hoverOverlay else Color.Transparent)
            .hoverable(interactionSource)
            .clickable(onClick = onClick)
            .pointerHoverIcon(PointerIcon.Hand),
    ) {
        Text(
            text = icon,
            style = TextStyle(fontSize = scaledSp(12), color = colors.textSecondary),
        )
    }
}
