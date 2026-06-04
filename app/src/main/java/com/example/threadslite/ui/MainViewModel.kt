package com.example.threadslite.ui

import android.util.Log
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
 */
class MainViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    companion object {
        private const val TAG = "MainViewModel"
    }

    // ─── Auth State ────────────────────────────────────────────────────────────

    /** The currently signed-in user's domain model. Null when not logged in. */
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    /**
     * True when a Firebase Auth session is active.
     * Initialized from [AuthRepository.isLoggedIn] so an existing session
     * (e.g. app restart) is reflected immediately.
     */
    private val _isLoggedIn = MutableStateFlow(authRepository.isLoggedIn())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    /**
     * Tracks the state of the current auth operation (register / login).
     * Idle → Loading → Success(Unit) | Error(message)
     */
    private val _authState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val authState: StateFlow<UiState<Unit>> = _authState.asStateFlow()

    // ─── Auth Operations ───────────────────────────────────────────────────────

    /**
     * Registers a new user.
     * Success → set [currentUser], [isLoggedIn] = true, [authState] = Success.
     * Failure → [authState] = Error, [isLoggedIn] stays false.
     */
    fun register(email: String, password: String, username: String) {
        viewModelScope.launch {
            Log.d(TAG, "register() called email=$email")
            _authState.value = UiState.Loading

            authRepository.register(email, password, username)
                .onSuccess { user ->
                    Log.d(TAG, "register() SUCCESS uid=${user.uid}")
                    _currentUser.value = user
                    _isLoggedIn.value  = true
                    _authState.value   = UiState.Success(Unit)
                }
                .onFailure { exception ->
                    val msg = exception.message ?: "Registration failed. Please try again."
                    Log.e(TAG, "register() FAILURE: $msg", exception)
                    _isLoggedIn.value = false
                    _authState.value  = UiState.Error(msg)
                }
        }
    }

    /**
     * Signs in an existing user.
     * Success → [isLoggedIn] = true, [authState] = Success.
     * Failure → [authState] = Error.
     */
    fun login(email: String, password: String) {
        viewModelScope.launch {
            Log.d(TAG, "login() called email=$email")
            _authState.value = UiState.Loading

            authRepository.login(email, password)
                .onSuccess { firebaseUser ->
                    Log.d(TAG, "login() SUCCESS uid=${firebaseUser.uid}")
                    _isLoggedIn.value = true
                    // TODO (Phase 2.4): load full user profile via UserRepository
                    _authState.value  = UiState.Success(Unit)
                }
                .onFailure { exception ->
                    val msg = exception.message ?: "Login failed. Please check your credentials."
                    Log.e(TAG, "login() FAILURE: $msg", exception)
                    _isLoggedIn.value = false
                    _authState.value  = UiState.Error(msg)
                }
        }
    }

    /** Signs out and clears all auth-related state. */
    fun logout() {
        Log.d(TAG, "logout()")
        authRepository.logout()
        _currentUser.value = null
        _isLoggedIn.value  = false
        _authState.value   = UiState.Idle
    }

    /**
     * Resets [authState] to [UiState.Idle].
     * Call after the UI has consumed a Success or Error (e.g. after showing a Snackbar).
     */
    fun resetAuthState() {
        _authState.value = UiState.Idle
    }

    // ─── User profile (stub — Phase 2.4) ──────────────────────────────────────

    /** Loads the full [User] profile from Firestore. TODO: implement in Phase 2.4. */
    fun loadCurrentUser() {
        val uid = authRepository.getCurrentUserId() ?: return
        Log.d(TAG, "loadCurrentUser() uid=$uid — TODO: call UserRepository")
        // TODO: _currentUser.value = userRepository.getUser(uid).getOrNull()
    }
}
