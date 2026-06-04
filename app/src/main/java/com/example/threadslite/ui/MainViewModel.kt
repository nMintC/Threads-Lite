package com.example.threadslite.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.threadslite.data.model.User
import com.example.threadslite.data.repository.AuthRepository
import com.example.threadslite.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Single ViewModel for the entire app.
 * Holds all UI state as StateFlow and delegates business logic to repositories.
 * UI layers must never call Firebase directly — only interact through this ViewModel.
 */
class MainViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    // ─── Auth State ────────────────────────────────────────────────────────────

    /** The currently signed-in user's domain model. Null when not logged in. */
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    /** True when a Firebase Auth session is active. */
    private val _isLoggedIn = MutableStateFlow(authRepository.isLoggedIn())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    /**
     * Tracks the state of the current auth operation (register / login).
     * Starts as Idle; transitions through Loading → Success | Error.
     */
    private val _authState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val authState: StateFlow<UiState<Unit>> = _authState.asStateFlow()

    // ─── Auth Operations ───────────────────────────────────────────────────────

    /**
     * Registers a new user account.
     * On success: populates [currentUser] and sets [isLoggedIn] = true.
     * On failure: surfaces a human-readable error via [authState].
     */
    fun register(email: String, password: String, username: String) {
        viewModelScope.launch {
            _authState.value = UiState.Loading

            authRepository.register(email, password, username)
                .onSuccess { user ->
                    _currentUser.value = user
                    _isLoggedIn.value = true
                    _authState.value = UiState.Success(Unit)
                }
                .onFailure { exception ->
                    _authState.value = UiState.Error(
                        exception.message ?: "Registration failed. Please try again."
                    )
                }
        }
    }

    /**
     * Signs in an existing user.
     * On success: sets [isLoggedIn] = true. [currentUser] will be populated by
     * [loadCurrentUser] once UserRepository is implemented (see TODO below).
     * On failure: surfaces a human-readable error via [authState].
     */
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = UiState.Loading

            authRepository.login(email, password)
                .onSuccess { _ ->
                    _isLoggedIn.value = true
                    // TODO (Phase 2.3): Call userRepository.getUser(uid) here
                    //   and populate _currentUser once UserRepository is ready.
                    _authState.value = UiState.Success(Unit)
                }
                .onFailure { exception ->
                    _authState.value = UiState.Error(
                        exception.message ?: "Login failed. Please check your credentials."
                    )
                }
        }
    }

    /**
     * Signs out the current user and clears all auth state.
     */
    fun logout() {
        authRepository.logout()
        _currentUser.value = null
        _isLoggedIn.value = false
        _authState.value = UiState.Idle
    }

    /**
     * Resets [authState] back to [UiState.Idle].
     * Call this after the UI has consumed a Success or Error state
     * (e.g. after showing a Snackbar or navigating away).
     */
    fun resetAuthState() {
        _authState.value = UiState.Idle
    }

    // ─── User Profile (stub — filled in Phase 2.3) ────────────────────────────

    /**
     * Loads the full [User] profile for the currently signed-in uid from Firestore.
     * TODO (Phase 2.3): implement using UserRepository.getUser(uid).
     */
    fun loadCurrentUser() {
        val uid = authRepository.getCurrentUserId() ?: return
        // TODO: _currentUser.value = userRepository.getUser(uid).getOrNull()
    }
}
