package com.example.threadslite.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.threadslite.ui.MainViewModel
import com.example.threadslite.util.UiState

/**
 * Authentication screen — handles both Login and Register modes.
 * Navigation is driven externally via [MainViewModel.isLoggedIn].
 */
@Composable
fun AuthScreen(vm: MainViewModel) {
    // ── Local UI state ────────────────────────────────────────────────────────
    var isRegisterMode by remember { mutableStateOf(false) }
    var email          by remember { mutableStateOf("") }
    var password       by remember { mutableStateOf("") }
    var username       by remember { mutableStateOf("") }

    // ── Observe ViewModel state ───────────────────────────────────────────────
    val authState by vm.authState.collectAsStateWithLifecycle()

    val isLoading = authState is UiState.Loading
    val errorMsg  = (authState as? UiState.Error)?.message

    // Reset error when user switches mode
    LaunchedEffect(isRegisterMode) { vm.resetAuthState() }

    // ── Layout ────────────────────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // ── App title ─────────────────────────────────────────────────────
            Text(
                text       = "Threads Lite",
                fontSize   = 28.sp,
                fontWeight = FontWeight.Bold,
                color      = Color.Black
            )
            Text(
                text     = if (isRegisterMode) "Create account" else "Welcome back",
                fontSize = 14.sp,
                color    = Color(0xFF757575)
            )

            Spacer(Modifier.height(8.dp))

            // ── Username field (register only) ────────────────────────────────
            AnimatedVisibility(visible = isRegisterMode) {
                AuthTextField(
                    value         = username,
                    onValueChange = { username = it },
                    label         = "Username",
                    enabled       = !isLoading
                )
            }

            // ── Email ─────────────────────────────────────────────────────────
            AuthTextField(
                value           = email,
                onValueChange   = { email = it },
                label           = "Email",
                enabled         = !isLoading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction    = ImeAction.Next
                )
            )

            // ── Password ──────────────────────────────────────────────────────
            AuthTextField(
                value                  = password,
                onValueChange          = { password = it },
                label                  = "Password",
                enabled                = !isLoading,
                isPassword             = true,
                keyboardOptions        = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction    = ImeAction.Done
                )
            )

            // ── Error message ─────────────────────────────────────────────────
            AnimatedVisibility(visible = errorMsg != null) {
                Text(
                    text     = errorMsg ?: "",
                    color    = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(4.dp))

            // ── Primary action button ─────────────────────────────────────────
            Button(
                onClick = {
                    if (isRegisterMode) vm.register(email, password, username)
                    else                vm.login(email, password)
                },
                enabled  = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape  = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor         = Color.Black,
                    contentColor           = Color.White,
                    disabledContainerColor = Color(0xFF424242),
                    disabledContentColor   = Color(0xFFBDBDBD)
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color     = Color.White,
                        modifier  = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text       = if (isRegisterMode) "Register" else "Login",
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 15.sp
                    )
                }
            }

            // ── Switch mode button ────────────────────────────────────────────
            OutlinedButton(
                onClick  = {
                    isRegisterMode = !isRegisterMode
                    email    = ""
                    password = ""
                    username = ""
                },
                enabled  = !isLoading,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape    = RoundedCornerShape(8.dp),
                colors   = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black)
            ) {
                Text(
                    text     = if (isRegisterMode) "Already have an account? Login" else "No account? Register",
                    fontSize = 13.sp
                )
            }
        }
    }
}

// ─── Reusable text field ───────────────────────────────────────────────────────

@Composable
private fun AuthTextField(
    value:           String,
    onValueChange:   (String) -> Unit,
    label:           String,
    enabled:         Boolean,
    isPassword:      Boolean       = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value               = value,
        onValueChange       = onValueChange,
        label               = { Text(label) },
        enabled             = enabled,
        singleLine          = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions     = keyboardOptions,
        modifier            = Modifier.fillMaxWidth(),
        shape               = RoundedCornerShape(8.dp),
        colors              = OutlinedTextFieldDefaults.colors(
            focusedBorderColor   = Color.Black,
            unfocusedBorderColor = Color(0xFFBDBDBD),
            focusedLabelColor    = Color.Black,
            cursorColor          = Color.Black
        )
    )
}
