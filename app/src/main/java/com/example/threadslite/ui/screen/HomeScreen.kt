package com.example.threadslite.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.threadslite.ui.MainViewModel

/**
 * Temporary Home screen placeholder — used while the full feed is not yet implemented.
 * Will be replaced with the real HomeScreen in Phase 5.
 */
@Composable
fun HomeScreen(vm: MainViewModel, onNavigate: (String) -> Unit = {}) {
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text       = "Threads Lite",
            fontSize   = 32.sp,
            fontWeight = FontWeight.Bold,
            color      = Color.Black
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text     = "You are logged in",
            fontSize = 16.sp,
            color    = Color(0xFF757575)
        )

        currentUser?.let { user ->
            Spacer(Modifier.height(6.dp))
            Text(
                text       = "@${user.username}",
                fontSize   = 14.sp,
                fontWeight = FontWeight.Medium,
                color      = Color.Black
            )
        }

        Spacer(Modifier.height(40.dp))

        // Logout button
        Button(
            onClick  = { vm.logout() },
            shape    = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor   = Color.White
            )
        ) {
            Text(
                text       = "Logout",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
