package com.example.threadslite.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController

/**
 * Root composable that owns the NavController and sets up the NavHost.
 * TODO: Implement full navigation graph in Phase 4.
 */
@Composable
fun ThreadsLiteApp() {
    val navController = rememberNavController()
    // Navigation host will be wired up in Phase 4
    // Placeholder: show a blank scaffold for now
}
