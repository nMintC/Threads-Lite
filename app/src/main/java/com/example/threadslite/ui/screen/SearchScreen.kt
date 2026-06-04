package com.example.threadslite.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.threadslite.ui.MainViewModel
import com.example.threadslite.ui.component.EmptyState
import com.example.threadslite.ui.component.UserListItem
import com.example.threadslite.util.UiState

@Composable
fun SearchScreen(
    vm: MainViewModel,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit
) {
    val searchResults  by vm.searchResults.collectAsStateWithLifecycle()
    val searchState    by vm.searchState.collectAsStateWithLifecycle()
    val recentSearches by vm.recentSearches.collectAsStateWithLifecycle()

    var query       by remember { mutableStateOf("") }
    var hasSearched by remember { mutableStateOf(false) }
    val isSearching = searchState is UiState.Loading

    // Show recent section when query is blank
    val showRecent = query.isBlank()

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF8F8F8)).statusBarsPadding()
    ) {
        // ── Top bar ───────────────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth().background(Color.White)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { vm.clearSearch(); onBack() }) {
                Text("← Back", color = Color.Black, fontWeight = FontWeight.Medium)
            }
            Text(
                "Search Users", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black,
                modifier = Modifier.weight(1f).padding(start = 8.dp)
            )
        }

        HorizontalDivider(color = Color(0xFFE0E0E0))

        // ── Search input row ──────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth().background(Color.White)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it; if (it.isBlank()) hasSearched = false },
                placeholder = { Text("Search by username...", color = Color(0xFFBDBDBD)) },
                singleLine = true, enabled = !isSearching,
                modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = Color.Black,
                    unfocusedBorderColor = Color(0xFFE0E0E0),
                    cursorColor          = Color.Black
                )
            )
            Button(
                onClick = { hasSearched = true; vm.searchUsers(query) },
                enabled = query.isNotBlank() && !isSearching,
                shape = RoundedCornerShape(8.dp), modifier = Modifier.height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor          = Color.Black,
                    contentColor            = Color.White,
                    disabledContainerColor  = Color(0xFFBDBDBD)
                )
            ) {
                if (isSearching) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("Search", fontWeight = FontWeight.SemiBold)
            }
        }

        HorizontalDivider(color = Color(0xFFEEEEEE))

        // ── Content area ──────────────────────────────────────────────────────
        if (showRecent) {
            // Recent searches section
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Recent searches",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                        if (recentSearches.isNotEmpty()) {
                            TextButton(onClick = { vm.clearRecentSearches() }) {
                                Text("Clear", fontSize = 13.sp, color = Color(0xFF757575))
                            }
                        }
                    }
                }
                if (recentSearches.isEmpty()) {
                    item {
                        EmptyState("No recent searches yet.")
                    }
                } else {
                    items(recentSearches, key = { it.uid }) { user ->
                        UserListItem(user = user, onClick = {
                            vm.addRecentSearch(user)
                            onOpenProfile(user.uid)
                        })
                    }
                }
            }
        } else if (!hasSearched || searchResults.isEmpty()) {
            EmptyState(
                message = if (!hasSearched) "Enter a username to search."
                          else "No users found for \"$query\"."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        "${searchResults.size} result${if (searchResults.size > 1) "s" else ""}",
                        fontSize = 13.sp, color = Color(0xFF757575),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                items(searchResults, key = { it.uid }) { user ->
                    UserListItem(user = user, onClick = {
                        vm.addRecentSearch(user)
                        onOpenProfile(user.uid)
                    })
                }
            }
        }
    }
}
