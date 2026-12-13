package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalizationStrings
import com.example.data.UiStrings
import com.example.model.AppLanguage
import com.example.model.DietaryFilter
import com.example.model.Dish
import com.example.model.RegionGroup
import com.example.ui.components.BlackPillButton
import com.example.ui.components.DietaryTogglePill
import com.example.ui.components.DishPlateVisual
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.LanguageSelectorPill
import com.example.ui.components.VegNonVegBadge
import com.example.ui.components.WheelExplorerSection
import com.example.ui.theme.DesiTeal
import com.example.ui.theme.DesiVermilion
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassPillFill
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MutedInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StoneBgBottom
import com.example.ui.theme.StoneBgMid
import com.example.ui.theme.StoneBgTop
import com.example.ui.theme.VegGreen
import com.example.viewmodel.FoodDiscoveryUiState
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.delay

@Composable
fun BadmoshHomeScreen(
    uiState: FoodDiscoveryUiState,
    effectiveFavorites: Set<String>,
    currentUser: FirebaseUser?,
    strings: UiStrings,
    onLanguageSelected: (AppLanguage) -> Unit,
    onDietarySelected: (DietaryFilter) -> Unit,
    onRegionSelected: (RegionGroup) -> Unit,
    onSearchChanged: (String) -> Unit,
    onWheelIndexChanged: (Int) -> Unit,
    onVarietySelected: (String, String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSelectDish: (Dish) -> Unit,
    onOpenMoodMatch: () -> Unit,
    onOpenProfile: () -> Unit,
    onDismissBanner: () -> Unit
) {
    LaunchedEffect(uiState.lastAddedBanner) {
        if (uiState.lastAddedBanner != null) {
            delay(2600L)
            onDismissBanner()
        }
    }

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
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // 1. Top Header Bar: 5-Language Pill + Dietary Filter + Gmail Profile Avatar
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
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
                            Text(
                                text = "BADMOSH",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkBlack,
                                letterSpacing = 0.8.sp
                            )
                            LanguageSelectorPill(
                                currentLanguage = uiState.language,
                                onLanguageSelected = onLanguageSelected
                            )
                        }

                        // Top-right User Profile & Gmail Avatar Icon
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (currentUser != null) DesiTeal else GlassPillFill)
                                .border(1.5.dp, GlassBorder, CircleShape)
                                .clickable(onClick = onOpenProfile)
                                .testTag("profile_avatar_button")
                        ) {
                            if (currentUser != null) {
                                val initial = (currentUser.displayName?.firstOrNull()
                                    ?: currentUser.email?.firstOrNull() ?: 'B').uppercaseChar()
                                Text(
                                    text = initial.toString(),
                                    color = PureWhite,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(3.dp)
                                        .size(11.dp)
                                        .clip(CircleShape)
                                        .background(VegGreen)
                                        .border(1.5.dp, PureWhite, CircleShape)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = "Open Profile & Gmail Sign-In",
                                    tint = InkBlack,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    // Strict Dietary Filter Toggle (Veg | Non-Veg | Both)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DietaryTogglePill(
                            currentFilter = uiState.dietaryFilter,
                            strings = strings,
                            onFilterSelected = onDietarySelected
                        )
                        Text(
                            text = "${uiState.dishes.size} ${strings.dishesCountSuffix}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkBlack.copy(alpha = 0.78f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 2. Greeting + Prominent "Mood & Vibe Match" Trigger Card
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = strings.homeGreeting,
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkBlack
                    )
                    Text(
                        text = strings.homeSubGreeting,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkBlack.copy(alpha = 0.78f)
                    )

                    FrostedGlassCard(
                        cornerRadius = 30.dp,
                        strongFill = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenMoodMatch)
                            .testTag("mood_vibe_match_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(DesiVermilion)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = strings.moodMatchCta,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = InkBlack,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = strings.moodMatchSub,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedInk
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(InkBlack)
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "AI Match",
                                    color = PureWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 3. Rotating Wheel Interface (Sleek Dark Left-Side Semi-Circle Arc + Active Dish Card)
            item {
                WheelExplorerSection(
                    dishes = uiState.dishes,
                    activeIndex = uiState.activeWheelIndex,
                    selectedVarieties = uiState.selectedVarieties,
                    favoriteIds = effectiveFavorites,
                    strings = strings,
                    onIndexChanged = onWheelIndexChanged,
                    onVarietySelected = onVarietySelected,
                    onToggleFavorite = onToggleFavorite,
                    onSelectDish = onSelectDish
                )
            }

            // 4. Frosted Search Bar + All 28 States & Global Region Filter Chips
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Frosted Search Bar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(CircleShape)
                            .background(GlassPillFill)
                            .border(1.dp, GlassBorder, CircleShape)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = MutedInk,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (uiState.searchQuery.isEmpty()) {
                                Text(
                                    text = strings.searchPlaceholder,
                                    color = MutedInk.copy(alpha = 0.78f),
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = uiState.searchQuery,
                                onValueChange = onSearchChanged,
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = InkBlack,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(InkBlack),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dish_search_input")
                            )
                        }
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChanged("") },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = InkBlack,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // Horizontal Region / State Filter Pills
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp)
                    ) {
                        RegionGroup.entries.forEach { region ->
                            val selected = region == uiState.selectedRegion
                            val bg by animateColorAsState(
                                targetValue = if (selected) InkBlack else GlassPillFill,
                                label = "region_bg"
                            )
                            val fg by animateColorAsState(
                                targetValue = if (selected) PureWhite else InkBlack,
                                label = "region_fg"
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(CircleShape)
                                    .background(bg)
                                    .border(1.dp, GlassBorder, CircleShape)
                                    .clickable { onRegionSelected(region) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .testTag("region_chip_${region.name.lowercase()}")
                            ) {
                                Text(
                                    text = LocalizationStrings.regionLabel(region, uiState.language),
                                    color = fg,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 5. Horizontal Quick-Browse Frosted Dish Cards across 28 States & Global
            if (uiState.dishes.isNotEmpty()) {
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(
                            items = uiState.dishes,
                            key = { _, d -> "card_${d.id}" }
                        ) { index, dish ->
                            val isActive = index == uiState.activeWheelIndex
                            CompactCatalogGlassCard(
                                dish = dish,
                                isFocused = isActive,
                                strings = strings,
                                onFocusWheel = { onWheelIndexChanged(index) },
                                onSelectDish = { onSelectDish(dish) }
                            )
                        }
                    }
                }
            }
        }

        // Selected Dish Toast Banner at bottom
        AnimatedVisibility(
            visible = uiState.lastAddedBanner != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(InkBlack)
                    .border(1.dp, GlassBorder, CircleShape)
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = VegGreen,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "${strings.addedToastPrefix} ${uiState.lastAddedBanner.orEmpty()}",
                    color = PureWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CompactCatalogGlassCard(
    dish: Dish,
    isFocused: Boolean,
    strings: UiStrings,
    onFocusWheel: () -> Unit,
    onSelectDish: () -> Unit
) {
    FrostedGlassCard(
        cornerRadius = 32.dp,
        strongFill = isFocused,
        modifier = Modifier
            .width(210.dp)
            .clickable(onClick = onFocusWheel)
            .testTag("catalog_card_${dish.id}")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                VegNonVegBadge(pureVeg = dish.pureVeg, strings = strings, compact = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MutedInk,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = dish.prepTime,
                        fontSize = 10.sp,
                        color = MutedInk,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                DishPlateVisual(dish = dish, size = 84.dp)
            }

            Column {
                Text(
                    text = dish.stateOrOrigin,
                    fontSize = 10.sp,
                    color = MutedInk,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = dish.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkBlack,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "₹${dish.priceInr}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkBlack
                )
            }

            BlackPillButton(
                text = strings.addSelectCta,
                onClick = onSelectDish,
                modifier = Modifier.fillMaxWidth(),
                testTag = "catalog_add_${dish.id}"
            )
        }
    }
}
