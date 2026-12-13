package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalizationStrings
import com.example.data.UiStrings
import com.example.model.AiMoodPick
import com.example.model.AppLanguage
import com.example.model.DietaryFilter
import com.example.model.Dish
import com.example.model.MoodCategory
import com.example.model.MoodContext
import com.example.ui.components.BlackPillButton
import com.example.ui.components.DishPlateVisual
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.VegNonVegBadge
import com.example.ui.theme.DesiVermilion
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassPillFill
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MutedInk
import com.example.ui.theme.NonVegRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SaffronGoldBg
import com.example.ui.theme.StoneBgBottom
import com.example.ui.theme.StoneBgMid
import com.example.ui.theme.StoneBgTop
import com.example.viewmodel.MoodAiUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoodMatchOverlay(
    language: AppLanguage,
    dietaryFilter: DietaryFilter,
    activeMood: MoodContext?,
    moodAiState: MoodAiUiState,
    favoriteIds: Set<String>,
    strings: UiStrings,
    onSelectMood: (MoodContext) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSelectDish: (Dish, String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(StoneBgTop, StoneBgMid, StoneBgBottom)
                )
            )
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            item {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = DesiVermilion,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.top5Badge,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DesiVermilion,
                                letterSpacing = 0.8.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.moodSheetTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkBlack
                        )
                        Text(
                            text = strings.moodSheetSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkBlack.copy(alpha = 0.78f)
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GlassPillFill)
                            .border(1.dp, GlassBorder, CircleShape)
                            .testTag("close_mood_sheet")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeLabel,
                            tint = InkBlack
                        )
                    }
                }
            }

            // Categorized bouncy mood selector pills
            item {
                FrostedGlassCard(cornerRadius = 32.dp) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        MoodCategory.entries.forEach { category ->
                            val moods = MoodContext.entries.filter { it.category == category }
                            Column {
                                Text(
                                    text = LocalizationStrings.moodCategoryLabel(category, language),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MutedInk,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    moods.forEach { mood ->
                                        val isSelected = mood == activeMood
                                        val scale by animateFloatAsState(
                                            targetValue = if (isSelected) 1.04f else 1f,
                                            animationSpec = spring(dampingRatio = 0.5f, stiffness = 400f),
                                            label = "mood_pill_scale"
                                        )
                                        val bg by animateColorAsState(
                                            targetValue = if (isSelected) InkBlack else GlassPillFill,
                                            label = "mood_pill_bg"
                                        )
                                        val fg by animateColorAsState(
                                            targetValue = if (isSelected) PureWhite else InkBlack,
                                            label = "mood_pill_fg"
                                        )

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .scale(scale)
                                                .defaultMinSize(minHeight = 42.dp)
                                                .clip(CircleShape)
                                                .background(bg)
                                                .border(1.dp, GlassBorder, CircleShape)
                                                .clickable { onSelectMood(mood) }
                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                                .testTag("mood_pill_${mood.id}")
                                        ) {
                                            Text(text = mood.emoji, fontSize = 14.sp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = LocalizationStrings.moodLabel(mood, language),
                                                color = fg,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // AI Result Area (Loading / Error / Top 5 Picks)
            item {
                AnimatedContent(targetState = moodAiState, label = "mood_ai_state") { state ->
                    when (state) {
                        MoodAiUiState.Idle -> {
                            FrostedGlassCard(cornerRadius = 30.dp) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp)
                                ) {
                                    Text(text = "✨", fontSize = 28.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "${strings.moodSheetSubtitle} (${
                                            LocalizationStrings.dietaryLabel(dietaryFilter, strings)
                                        })",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = InkBlack
                                    )
                                }
                            }
                        }

                        is MoodAiUiState.Loading -> {
                            FrostedGlassCard(cornerRadius = 32.dp, strongFill = true) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(22.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = InkBlack,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "${state.mood.emoji} ${LocalizationStrings.moodLabel(state.mood, language)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkBlack
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = strings.aiThinking,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedInk
                                        )
                                    }
                                }
                            }
                        }

                        is MoodAiUiState.Error -> {
                            FrostedGlassCard(cornerRadius = 32.dp, strongFill = true) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp)
                                ) {
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = NonVegRed,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    BlackPillButton(
                                        text = strings.aiErrorRetry,
                                        onClick = { onSelectMood(state.mood) },
                                        testTag = "ai_retry_button"
                                    )
                                }
                            }
                        }

                        is MoodAiUiState.Success -> {
                            // Rendered as individual list items below for smooth scrolling
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp)
                            ) {
                                Text(
                                    text = "${state.mood.emoji} ${LocalizationStrings.moodLabel(state.mood, language)} • Top 5",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkBlack,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                VegNonVegBadge(
                                    pureVeg = dietaryFilter == DietaryFilter.VEG,
                                    strings = strings,
                                    compact = dietaryFilter == DietaryFilter.BOTH
                                )
                            }
                        }
                    }
                }
            }

            if (moodAiState is MoodAiUiState.Success) {
                itemsIndexed(
                    items = moodAiState.picks.take(5),
                    key = { _, pick -> pick.dish.id }
                ) { index, pick ->
                    AiTopPickGlassCard(
                        rank = index + 1,
                        pick = pick,
                        isFavorite = pick.dish.id in favoriteIds,
                        strings = strings,
                        onToggleFavorite = { onToggleFavorite(pick.dish.id) },
                        onSelect = {
                            onSelectDish(
                                pick.dish,
                                LocalizationStrings.moodLabel(moodAiState.mood, language)
                            )
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun AiTopPickGlassCard(
    rank: Int,
    pick: AiMoodPick,
    isFavorite: Boolean,
    strings: UiStrings,
    onToggleFavorite: () -> Unit,
    onSelect: () -> Unit
) {
    val dish = pick.dish
    FrostedGlassCard(
        cornerRadius = 36.dp,
        strongFill = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_pick_card_$rank")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(InkBlack)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "#$rank • ${pick.matchScore}%",
                            color = PureWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    VegNonVegBadge(pureVeg = dish.pureVeg, strings = strings)
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite ${dish.name}",
                        tint = if (isFavorite) NonVegRed else InkBlack
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                DishPlateVisual(
                    dish = dish,
                    size = 94.dp,
                    isFloating = rank == 1
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dish.stateOrOrigin,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedInk,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = dish.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = InkBlack,
                        fontSize = 19.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MutedInk,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = dish.prepTime,
                                fontSize = 12.sp,
                                color = MutedInk,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "₹${dish.priceInr}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkBlack
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Gemini AI explanation box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SaffronGoldBg.copy(alpha = 0.65f))
                    .border(1.dp, SaffronGold.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "✨ ${pick.aiReason}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkBlack,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            BlackPillButton(
                text = strings.addSelectCta,
                onClick = onSelect,
                modifier = Modifier.fillMaxWidth(),
                testTag = "ai_pick_select_$rank"
            )
        }
    }
}
