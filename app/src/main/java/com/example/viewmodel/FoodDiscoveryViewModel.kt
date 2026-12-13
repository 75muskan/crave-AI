package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.MoodAiRepository
import com.example.data.DishCatalog
import com.example.model.AiMoodPick
import com.example.model.AppLanguage
import com.example.model.DietaryFilter
import com.example.model.Dish
import com.example.model.MoodContext
import com.example.model.RegionGroup
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "FoodDiscoveryVM"

sealed interface MoodAiUiState {
    data object Idle : MoodAiUiState
    data class Loading(val mood: MoodContext) : MoodAiUiState
    data class Success(val mood: MoodContext, val picks: List<AiMoodPick>) : MoodAiUiState
    data class Error(val mood: MoodContext, val message: String) : MoodAiUiState
}

data class SelectedPlate(
    val dish: Dish,
    val variety: String?,
    val moodTag: String
)

data class FoodDiscoveryUiState(
    val language: AppLanguage = AppLanguage.HINGLISH,
    val dietaryFilter: DietaryFilter = DietaryFilter.BOTH,
    val selectedRegion: RegionGroup = RegionGroup.ALL,
    val searchQuery: String = "",
    val dishes: List<Dish> = DishCatalog.allDishes,
    val activeWheelIndex: Int = 0,
    val selectedVarieties: Map<String, String> = emptyMap(),
    val localFavorites: Set<String> = emptySet(),
    val selectedPlates: List<SelectedPlate> = emptyList(),
    val activeMood: MoodContext? = null,
    val moodAiState: MoodAiUiState = MoodAiUiState.Idle,
    val lastAddedBanner: String? = null
)

class FoodDiscoveryViewModel(
    private val aiRepository: MoodAiRepository = MoodAiRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FoodDiscoveryUiState())
    val uiState: StateFlow<FoodDiscoveryUiState> = _uiState.asStateFlow()

    private var aiJob: Job? = null

    fun setLanguage(language: AppLanguage) {
        val currentMood = _uiState.value.activeMood
        val wasSuccessOrError = _uiState.value.moodAiState is MoodAiUiState.Success
        _uiState.update { it.copy(language = language) }
        if (wasSuccessOrError && currentMood != null) {
            fetchTop5MoodPicks(currentMood)
        }
    }

    fun setDietaryFilter(filter: DietaryFilter) {
        _uiState.update { state ->
            val filtered = DishCatalog.filterDishes(
                dietaryFilter = filter,
                regionGroup = state.selectedRegion,
                query = state.searchQuery
            )
            state.copy(
                dietaryFilter = filter,
                dishes = filtered,
                activeWheelIndex = if (filtered.isEmpty()) 0 else state.activeWheelIndex.coerceIn(0, filtered.lastIndex)
            )
        }
        val currentMood = _uiState.value.activeMood
        if (_uiState.value.moodAiState is MoodAiUiState.Success && currentMood != null) {
            fetchTop5MoodPicks(currentMood)
        }
    }

    fun setRegionGroup(regionGroup: RegionGroup) {
        _uiState.update { state ->
            val filtered = DishCatalog.filterDishes(
                dietaryFilter = state.dietaryFilter,
                regionGroup = regionGroup,
                query = state.searchQuery
            )
            state.copy(
                selectedRegion = regionGroup,
                dishes = filtered,
                activeWheelIndex = 0
            )
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { state ->
            val filtered = DishCatalog.filterDishes(
                dietaryFilter = state.dietaryFilter,
                regionGroup = state.selectedRegion,
                query = query
            )
            state.copy(
                searchQuery = query,
                dishes = filtered,
                activeWheelIndex = 0
            )
        }
    }

    fun selectWheelIndex(index: Int) {
        _uiState.update { state ->
            if (state.dishes.isEmpty()) state
            else state.copy(activeWheelIndex = index.coerceIn(0, state.dishes.lastIndex))
        }
    }

    fun selectDishVariety(dishId: String, variety: String) {
        _uiState.update { state ->
            state.copy(selectedVarieties = state.selectedVarieties + (dishId to variety))
        }
    }

    fun toggleLocalFavorite(dishId: String) {
        _uiState.update { state ->
            val next = if (dishId in state.localFavorites) {
                state.localFavorites - dishId
            } else {
                state.localFavorites + dishId
            }
            state.copy(localFavorites = next)
        }
    }

    fun applyCloudPreferences(dietaryFilter: DietaryFilter, language: AppLanguage, favorites: List<String>) {
        _uiState.update { state ->
            val filtered = DishCatalog.filterDishes(
                dietaryFilter = dietaryFilter,
                regionGroup = state.selectedRegion,
                query = state.searchQuery
            )
            state.copy(
                dietaryFilter = dietaryFilter,
                language = language,
                dishes = filtered,
                activeWheelIndex = if (filtered.isEmpty()) 0 else state.activeWheelIndex.coerceIn(0, filtered.lastIndex),
                localFavorites = (state.localFavorites + favorites).toSet()
            )
        }
    }

    fun selectDish(dish: Dish, moodTag: String = "Explore Wheel") {
        val state = _uiState.value
        val variety = state.selectedVarieties[dish.id] ?: dish.varieties.firstOrNull()
        val displayTitle = if (variety != null) "${dish.name} ($variety)" else dish.name
        _uiState.update { current ->
            current.copy(
                selectedPlates = listOf(SelectedPlate(dish, variety, moodTag)) + current.selectedPlates.take(24),
                lastAddedBanner = displayTitle
            )
        }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(lastAddedBanner = null) }
    }

    fun focusDishInWheel(dish: Dish) {
        _uiState.update { state ->
            val list = if (state.dishes.any { it.id == dish.id }) {
                state.dishes
            } else {
                DishCatalog.filterDishes(state.dietaryFilter, RegionGroup.ALL, "")
            }
            val idx = list.indexOfFirst { it.id == dish.id }.coerceAtLeast(0)
            state.copy(
                selectedRegion = if (state.dishes.any { it.id == dish.id }) state.selectedRegion else RegionGroup.ALL,
                searchQuery = if (state.dishes.any { it.id == dish.id }) state.searchQuery else "",
                dishes = list,
                activeWheelIndex = idx
            )
        }
    }

    fun fetchTop5MoodPicks(mood: MoodContext) {
        aiJob?.cancel()
        val state = _uiState.value
        _uiState.update { it.copy(activeMood = mood, moodAiState = MoodAiUiState.Loading(mood)) }

        aiJob = viewModelScope.launch {
            try {
                val picks = aiRepository.getTop5MoodPicks(
                    mood = mood,
                    dietaryFilter = state.dietaryFilter,
                    language = state.language
                )
                _uiState.update { it.copy(moodAiState = MoodAiUiState.Success(mood, picks)) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Mood AI timed out", e)
                _uiState.update {
                    it.copy(
                        moodAiState = MoodAiUiState.Error(
                            mood,
                            "Gemini took too long to plate your Top 5. Tap retry!"
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Mood AI failed", e)
                _uiState.update {
                    it.copy(
                        moodAiState = MoodAiUiState.Error(
                            mood,
                            e.localizedMessage ?: "Failed to fetch AI mood recommendations."
                        )
                    )
                }
            }
        }
    }
}
