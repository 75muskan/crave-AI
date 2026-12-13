package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.LocalizationStrings
import com.example.firebase.UserCloudRepository
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.model.AppLanguage
import com.example.model.DietaryFilter
import com.example.model.MoodOrder
import com.example.ui.BadmoshHomeScreen
import com.example.ui.BadmoshSplashScreen
import com.example.ui.MoodMatchOverlay
import com.example.ui.ProfileModalOverlay
import com.example.ui.theme.BadmoshTheme
import com.example.viewmodel.CloudUiState
import com.example.viewmodel.FoodDiscoveryViewModel
import com.example.viewmodel.UserCloudViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI or Firebase operations
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            BadmoshTheme {
                BadmoshAppRoot()
            }
        }
    }
}

@Composable
fun BadmoshAppRoot() {
    var showSplash by remember { mutableStateOf(true) }
    var showMoodOverlay by remember { mutableStateOf(false) }
    var showProfileModal by remember { mutableStateOf(false) }

    val discoveryViewModel: FoodDiscoveryViewModel = viewModel()
    val uiState by discoveryViewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(uiState.language) { LocalizationStrings.get(uiState.language) }

    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    // Silent auto sign-in check on startup for returning authorized users
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    // Authenticated Firestore sync state — strictly gated behind currentUser != null
    var cloudViewModelRef by remember { mutableStateOf<UserCloudViewModel?>(null) }
    var cloudFavorites by remember { mutableStateOf<List<String>?>(null) }
    var cloudOrdersState by remember { mutableStateOf<CloudUiState<List<MoodOrder>>?>(null) }
    var cloudActionError by remember { mutableStateOf<String?>(null) }

    val user = currentUser
    if (user != null) {
        key(user.uid) {
            val uid = user.uid
            val cloudViewModel: UserCloudViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        UserCloudViewModel(UserCloudRepository(db), uid)
                    }
                }
            )
            cloudViewModelRef = cloudViewModel

            val profileState by cloudViewModel.profileState.collectAsStateWithLifecycle()
            val ordersState by cloudViewModel.ordersState.collectAsStateWithLifecycle()
            val actionError by cloudViewModel.actionError.collectAsStateWithLifecycle()

            LaunchedEffect(uid) {
                cloudViewModel.ensureProfile(
                    displayName = user.displayName.orEmpty(),
                    email = user.email.orEmpty(),
                    dietaryFilter = uiState.dietaryFilter,
                    language = uiState.language
                )
            }

            LaunchedEffect(profileState) {
                val profile = (profileState as? CloudUiState.Success)?.data
                if (profile != null) {
                    cloudFavorites = profile.favoriteDishIds
                    val diet = DietaryFilter.entries.firstOrNull { it.code == profile.dietaryFilter }
                        ?: uiState.dietaryFilter
                    val lang = AppLanguage.entries.firstOrNull { it.code == profile.languageCode }
                        ?: uiState.language
                    discoveryViewModel.applyCloudPreferences(diet, lang, profile.favoriteDishIds)
                }
            }

            LaunchedEffect(ordersState) {
                cloudOrdersState = ordersState
            }

            LaunchedEffect(actionError) {
                cloudActionError = actionError
            }
        }
    } else {
        cloudViewModelRef = null
        cloudFavorites = null
        cloudOrdersState = null
        cloudActionError = null
    }

    val effectiveFavorites = remember(uiState.localFavorites, cloudFavorites) {
        (cloudFavorites.orEmpty() + uiState.localFavorites).toSet()
    }

    val handleLanguageChange: (AppLanguage) -> Unit = { lang ->
        discoveryViewModel.setLanguage(lang)
        cloudViewModelRef?.updatePreferences(uiState.dietaryFilter, lang)
    }

    val handleDietaryChange: (DietaryFilter) -> Unit = { diet ->
        discoveryViewModel.setDietaryFilter(diet)
        cloudViewModelRef?.updatePreferences(diet, uiState.language)
    }

    val handleFavoriteToggle: (String) -> Unit = { dishId ->
        discoveryViewModel.toggleLocalFavorite(dishId)
        val currentCloudFavs = cloudFavorites ?: effectiveFavorites.toList()
        cloudViewModelRef?.toggleFavorite(dishId, currentCloudFavs)
    }

    val handleSelectDish: (com.example.model.Dish, String) -> Unit = { dish, moodTag ->
        discoveryViewModel.selectDish(dish, moodTag)
        val variety = uiState.selectedVarieties[dish.id] ?: dish.varieties.firstOrNull()
        cloudViewModelRef?.recordMoodOrder(dish, variety, moodTag)
    }

    Crossfade(
        targetState = showSplash,
        animationSpec = tween(durationMillis = 550),
        label = "splash_to_home"
    ) { splashActive ->
        if (splashActive) {
            BadmoshSplashScreen(
                subtitle = strings.splashSubtitle,
                onFinished = { showSplash = false }
            )
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                BadmoshHomeScreen(
                    uiState = uiState,
                    effectiveFavorites = effectiveFavorites,
                    currentUser = currentUser,
                    strings = strings,
                    onLanguageSelected = handleLanguageChange,
                    onDietarySelected = handleDietaryChange,
                    onRegionSelected = discoveryViewModel::setRegionGroup,
                    onSearchChanged = discoveryViewModel::setSearchQuery,
                    onWheelIndexChanged = discoveryViewModel::selectWheelIndex,
                    onVarietySelected = discoveryViewModel::selectDishVariety,
                    onToggleFavorite = handleFavoriteToggle,
                    onSelectDish = { dish -> handleSelectDish(dish, "Explore Wheel") },
                    onOpenMoodMatch = { showMoodOverlay = true },
                    onOpenProfile = { showProfileModal = true },
                    onDismissBanner = discoveryViewModel::dismissBanner
                )

                AnimatedVisibility(
                    visible = showMoodOverlay,
                    enter = slideInVertically { it / 2 } + fadeIn(tween(240)),
                    exit = slideOutVertically { it / 2 } + fadeOut(tween(200))
                ) {
                    MoodMatchOverlay(
                        language = uiState.language,
                        dietaryFilter = uiState.dietaryFilter,
                        activeMood = uiState.activeMood,
                        moodAiState = uiState.moodAiState,
                        favoriteIds = effectiveFavorites,
                        strings = strings,
                        onSelectMood = discoveryViewModel::fetchTop5MoodPicks,
                        onToggleFavorite = handleFavoriteToggle,
                        onSelectDish = handleSelectDish,
                        onDismiss = { showMoodOverlay = false }
                    )
                }

                AnimatedVisibility(
                    visible = showProfileModal,
                    enter = slideInVertically { it / 2 } + fadeIn(tween(240)),
                    exit = slideOutVertically { it / 2 } + fadeOut(tween(200))
                ) {
                    ProfileModalOverlay(
                        currentUser = currentUser,
                        language = uiState.language,
                        dietaryFilter = uiState.dietaryFilter,
                        favoriteIds = effectiveFavorites,
                        localOrders = uiState.selectedPlates,
                        cloudOrdersState = cloudOrdersState,
                        cloudActionError = cloudActionError,
                        strings = strings,
                        onJumpToDish = discoveryViewModel::focusDishInWheel,
                        onDismiss = { showProfileModal = false }
                    )
                }
            }
        }
    }
}
