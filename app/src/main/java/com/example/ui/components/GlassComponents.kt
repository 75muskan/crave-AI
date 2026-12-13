package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalizationStrings
import com.example.data.UiStrings
import com.example.model.AppLanguage
import com.example.model.DietaryFilter
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.GlassCardFill
import com.example.ui.theme.GlassCardFillStrong
import com.example.ui.theme.GlassPillFill
import com.example.ui.theme.InkBlack
import com.example.ui.theme.NonVegRed
import com.example.ui.theme.NonVegRedBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StoneDeepShadow
import com.example.ui.theme.VegGreen
import com.example.ui.theme.VegGreenBg

@Composable
fun FrostedGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 36.dp,
    strongFill: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val fillBrush = Brush.verticalGradient(
        colors = if (strongFill) {
            listOf(Color(0xD9FBF8F5), GlassCardFillStrong)
        } else {
            listOf(Color(0x9EF9F6F2), GlassCardFill)
        }
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(GlassBorder, GlassBorderSoft)
    )
    Box(
        modifier = modifier
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = StoneDeepShadow.copy(alpha = 0.35f),
                spotColor = StoneDeepShadow.copy(alpha = 0.35f)
            )
            .clip(shape)
            .background(fillBrush)
            .border(width = 1.2.dp, brush = borderBrush, shape = shape),
        content = content
    )
}

@Composable
fun BlackPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "black_pill_cta",
    containerColor: Color = InkBlack,
    contentColor: Color = PureWhite
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 450f),
        label = "pill_scale"
    )

    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .scale(scale)
            .testTag(testTag)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun VegNonVegBadge(
    pureVeg: Boolean,
    strings: UiStrings,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val accent = if (pureVeg) VegGreen else NonVegRed
    val bg = if (pureVeg) VegGreenBg else NonVegRedBg
    val label = if (pureVeg) strings.pureVegBadge else strings.nonVegBadge

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, accent.copy(alpha = 0.35f), CircleShape)
            .padding(horizontal = if (compact) 7.dp else 10.dp, vertical = 4.dp)
    ) {
        // Authentic FSSAI square-dot indicator
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(13.dp)
                .border(1.4.dp, accent, RoundedCornerShape(3.dp))
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
        }
        if (!compact) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun LanguageSelectorPill(
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .clip(CircleShape)
                .background(GlassPillFill)
                .border(1.dp, GlassBorder, CircleShape)
                .clickable { expanded = true }
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("language_selector_pill")
        ) {
            Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = "Select language",
                tint = InkBlack,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = currentLanguage.nativeShort,
                style = MaterialTheme.typography.labelLarge,
                color = InkBlack,
                fontSize = 12.sp,
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = InkBlack,
                modifier = Modifier.size(16.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color(0xFFF6F2EE))
        ) {
            AppLanguage.entries.forEach { lang ->
                val isSelected = lang == currentLanguage
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = lang.label,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = InkBlack
                            )
                            if (lang.nativeShort != lang.label) {
                                Text(
                                    text = "(${lang.nativeShort})",
                                    fontSize = 12.sp,
                                    color = InkBlack.copy(alpha = 0.65f)
                                )
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        onLanguageSelected(lang)
                    },
                    modifier = Modifier.testTag("lang_option_${lang.code.lowercase()}")
                )
            }
        }
    }
}

@Composable
fun DietaryTogglePill(
    currentFilter: DietaryFilter,
    strings: UiStrings,
    onFilterSelected: (DietaryFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .clip(CircleShape)
            .background(GlassPillFill)
            .border(1.dp, GlassBorder, CircleShape)
            .padding(4.dp)
            .testTag("dietary_filter_group")
    ) {
        DietaryFilter.entries.forEach { option ->
            val selected = option == currentFilter
            val bgColor by animateColorAsState(
                targetValue = when {
                    selected && option == DietaryFilter.VEG -> VegGreen
                    selected && option == DietaryFilter.NON_VEG -> NonVegRed
                    selected -> InkBlack
                    else -> Color.Transparent
                },
                label = "diet_chip_bg"
            )
            val textColor by animateColorAsState(
                targetValue = if (selected) PureWhite else InkBlack,
                label = "diet_chip_fg"
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .clip(CircleShape)
                    .background(bgColor)
                    .clickable { onFilterSelected(option) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("diet_toggle_${option.code.lowercase()}")
            ) {
                if (option != DietaryFilter.BOTH) {
                    val dotColor = when {
                        selected -> PureWhite
                        option == DietaryFilter.VEG -> VegGreen
                        else -> NonVegRed
                    }
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = LocalizationStrings.dietaryLabel(option, strings),
                    color = textColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}
