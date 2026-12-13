package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebase.UserCloudRepository
import com.example.model.AppLanguage
import com.example.model.DietaryFilter
import com.example.model.Dish
import com.example.model.MoodOrder
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

class UserCloudViewModel(
    private val repository: UserCloudRepository,
    private val currentUserId: String
) : ViewModel() {

    val profileState: StateFlow<CloudUiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .map<UserProfile?, CloudUiState<UserProfile?>> { CloudUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing profile", rootError)
                emit(CloudUiState.Error(rootError.message ?: "Failed to load profile"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = CloudUiState.Loading
            )

    val ordersState: StateFlow<CloudUiState<List<MoodOrder>>> =
        repository.observeMoodOrders(currentUserId)
            .map<List<MoodOrder>, CloudUiState<List<MoodOrder>>> { CloudUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing mood orders", rootError)
                emit(CloudUiState.Error(rootError.message ?: "Failed to load orders"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = CloudUiState.Loading
            )

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    fun clearActionError() {
        _actionError.value = null
    }

    fun ensureProfile(
        displayName: String,
        email: String,
        dietaryFilter: DietaryFilter,
        language: AppLanguage
    ) {
        viewModelScope.launch {
            repository.ensureUserProfile(displayName, email, dietaryFilter, language)
                .onFailure { _actionError.value = it.localizedMessage ?: "Profile sync failed" }
        }
    }

    fun updatePreferences(dietaryFilter: DietaryFilter, language: AppLanguage) {
        viewModelScope.launch {
            repository.updatePreferences(dietaryFilter, language)
                .onFailure { _actionError.value = it.localizedMessage ?: "Preference sync failed" }
        }
    }

    fun toggleFavorite(dishId: String, currentFavorites: List<String>) {
        val next = if (dishId in currentFavorites) {
            currentFavorites - dishId
        } else {
            currentFavorites + dishId
        }
        viewModelScope.launch {
            repository.updateFavorites(next)
                .onFailure { _actionError.value = it.localizedMessage ?: "Favorite sync failed" }
        }
    }

    fun recordMoodOrder(dish: Dish, variety: String?, moodTag: String) {
        viewModelScope.launch {
            repository.recordMoodOrder(dish, variety, moodTag)
                .onFailure { _actionError.value = it.localizedMessage ?: "Order sync failed" }
        }
    }

    private companion object {
        const val TAG = "UserCloudVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
