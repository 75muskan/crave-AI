package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.data.DishCatalog
import com.example.data.LocalizationStrings
import com.example.data.UiStrings
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.signOutGoogle
import com.example.model.AppLanguage
import com.example.model.DietaryFilter
import com.example.model.Dish
import com.example.model.MoodOrder
import com.example.ui.components.DishPlateVisual
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.VegNonVegBadge
import com.example.ui.theme.DesiTeal
import com.example.ui.theme.DesiVermilion
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassPillFill
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MutedInk
import com.example.ui.theme.NonVegRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StoneBgBottom
import com.example.ui.theme.StoneBgMid
import com.example.ui.theme.StoneBgTop
import com.example.viewmodel.CloudUiState
import com.example.viewmodel.SelectedPlate
import com.google.firebase.auth.FirebaseUser

@Composable
fun ProfileModalOverlay(
    currentUser: FirebaseUser?,
    language: AppLanguage,
    dietaryFilter: DietaryFilter,
    favoriteIds: Set<String>,
    localOrders: List<SelectedPlate>,
    cloudOrdersState: CloudUiState<List<MoodOrder>>?,
    cloudActionError: String?,
    strings: UiStrings,
    onJumpToDish: (Dish) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val favoriteDishes = remember(favoriteIds, dietaryFilter) {
        favoriteIds.mapNotNull { DishCatalog.findById(it) }.filter {
            when (dietaryFilter) {
                DietaryFilter.VEG -> it.pureVeg
                DietaryFilter.NON_VEG -> !it.pureVeg
                DietaryFilter.BOTH -> true
            }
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.profileTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkBlack
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GlassPillFill)
                            .border(1.dp, GlassBorder, CircleShape)
                            .testTag("close_profile_modal")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeLabel,
                            tint = InkBlack
                        )
                    }
                }
            }

            // Account / Continue with Gmail Card
            item {
                FrostedGlassCard(cornerRadius = 36.dp, strongFill = true) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(if (currentUser != null) DesiTeal else InkBlack)
                            ) {
                                if (currentUser != null) {
                                    val initial = (currentUser.displayName?.firstOrNull()
                                        ?: currentUser.email?.firstOrNull() ?: 'B').uppercaseChar()
                                    Text(
                                        text = initial.toString(),
                                        color = PureWhite,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountCircle,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                if (currentUser != null) {
                                    Text(
                                        text = currentUser.displayName?.ifBlank { "Badmosh Foodie" } ?: "Badmosh Foodie",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = InkBlack
                                    )
                                    Text(
                                        text = currentUser.email ?: "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedInk
                                    )
                                } else {
                                    Text(
                                        text = "Badmosh Foodie Pass",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = InkBlack
                                    )
                                    Text(
                                        text = "Sync saved plates, dietary vibe & mood history across devices",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedInk
                                    )
                                }
                            }
                        }

                        // Active Dietary + Language Pills
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(GlassPillFill)
                                    .border(1.dp, GlassBorder, CircleShape)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${strings.dietaryPrefLabel}: ${
                                        LocalizationStrings.dietaryLabel(dietaryFilter, strings)
                                    }",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkBlack
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(GlassPillFill)
                                    .border(1.dp, GlassBorder, CircleShape)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = language.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DesiVermilion
                                )
                            }
                        }

                        if (!authError.isNullOrBlank()) {
                            Text(
                                text = authError.orEmpty(),
                                color = NonVegRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (!cloudActionError.isNullOrBlank()) {
                            Text(
                                text = cloudActionError,
                                color = NonVegRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (currentUser == null) {
                            Button(
                                onClick = {
                                    authError = null
                                    isSigningIn = true
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = { isSigningIn = false },
                                        onAuthError = { msg ->
                                            isSigningIn = false
                                            authError = msg
                                        },
                                        scope = scope,
                                        onAuthCancelled = { isSigningIn = false }
                                    )
                                },
                                enabled = !isSigningIn,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = InkBlack,
                                    contentColor = PureWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 50.dp)
                                    .testTag("continue_with_gmail_button")
                            ) {
                                if (isSigningIn) {
                                    CircularProgressIndicator(
                                        color = PureWhite,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    Text(
                                        text = strings.continueWithGmail,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    signOutGoogle(credentialManager, scope)
                                },
                                shape = CircleShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("sign_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = null,
                                    tint = InkBlack,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.signOut,
                                    color = InkBlack,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Saved Favorites Section
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = NonVegRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${strings.savedFavorites} (${favoriteDishes.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkBlack
                    )
                }
            }

            if (favoriteDishes.isEmpty()) {
                item {
                    FrostedGlassCard(cornerRadius = 28.dp) {
                        Text(
                            text = strings.noFavoritesYet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedInk,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(favoriteDishes, key = { "fav_${it.id}" }) { dish ->
                    FrostedGlassCard(
                        cornerRadius = 28.dp,
                        strongFill = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onJumpToDish(dish)
                                onDismiss()
                            }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(14.dp)
                        ) {
                            DishPlateVisual(dish = dish, size = 56.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = dish.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkBlack
                                )
                                Text(
                                    text = "${dish.stateOrOrigin} • ₹${dish.priceInr}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedInk
                                )
                            }
                            VegNonVegBadge(pureVeg = dish.pureVeg, strings = strings, compact = true)
                        }
                    }
                }
            }

            // Past Mood Orders Section (Cloud synced when signed in, session tray fallback when guest)
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = InkBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.pastMoodOrders,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkBlack
                    )
                }
            }

            if (currentUser != null && cloudOrdersState != null) {
                when (cloudOrdersState) {
                    CloudUiState.Loading -> {
                        item {
                            FrostedGlassCard(cornerRadius = 28.dp) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(18.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = InkBlack,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Syncing orders...",
                                        color = MutedInk
                                    )
                                }
                            }
                        }
                    }
                    is CloudUiState.Error -> {
                        item {
                            FrostedGlassCard(cornerRadius = 28.dp) {
                                Text(
                                    text = cloudOrdersState.message,
                                    color = NonVegRed,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    }
                    is CloudUiState.Success -> {
                        val orders = cloudOrdersState.data
                        if (orders.isEmpty()) {
                            item {
                                FrostedGlassCard(cornerRadius = 28.dp) {
                                    Text(
                                        text = strings.noOrdersYet,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedInk,
                                        modifier = Modifier.padding(18.dp)
                                    )
                                }
                            }
                        } else {
                            items(orders, key = { it.id }) { order ->
                                FrostedGlassCard(cornerRadius = 28.dp, strongFill = true) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            val title = if (order.dishVariety.isNotBlank()) {
                                                "${order.dishName} (${order.dishVariety})"
                                            } else order.dishName
                                            Text(
                                                text = title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = InkBlack
                                            )
                                            Text(
                                                text = "${order.moodTag} • ${order.region}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MutedInk
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            VegNonVegBadge(
                                                pureVeg = order.pureVeg,
                                                strings = strings,
                                                compact = true
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "₹${order.priceInr}",
                                                fontWeight = FontWeight.Bold,
                                                color = InkBlack
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (localOrders.isEmpty()) {
                    item {
                        FrostedGlassCard(cornerRadius = 28.dp) {
                            Text(
                                text = strings.noOrdersYet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedInk,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                } else {
                    items(localOrders) { plate ->
                        FrostedGlassCard(cornerRadius = 28.dp, strongFill = true) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val title = if (!plate.variety.isNullOrBlank()) {
                                        "${plate.dish.name} (${plate.variety})"
                                    } else plate.dish.name
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = InkBlack
                                    )
                                    Text(
                                        text = "${plate.moodTag} • ${plate.dish.stateOrOrigin}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedInk
                                    )
                                }
                                Text(
                                    text = "₹${plate.dish.priceInr}",
                                    fontWeight = FontWeight.Bold,
                                    color = InkBlack
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}
