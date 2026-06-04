package com.example.threadslite.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.threadslite.ui.screen.AuthScreen
import com.example.threadslite.ui.screen.HomeScreen

/**
 * Root composable that owns the [MainViewModel] and decides which top-level
 * screen to display based on the current auth state.
 *
 * Navigation strategy (Phase 2.3):
 *   isLoggedIn == false  →  AuthScreen
 *   isLoggedIn == true   →  HomeScreen (placeholder)
 *
 * TODO (Phase 4): Replace this simple conditional with a full Navigation Compose
 *   NavHost once all screens are implemented.
 */
@Composable
fun ThreadsLiteApp(vm: MainViewModel = viewModel()) {
    val isLoggedIn by vm.isLoggedIn.collectAsStateWithLifecycle()

    if (isLoggedIn) {
        HomeScreen(vm = vm)
    } else {
        AuthScreen(vm = vm)
    }
}
