package com.example.threadslite.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.threadslite.data.model.Post
import com.example.threadslite.ui.MainViewModel
import com.example.threadslite.ui.component.AvatarImage
import com.example.threadslite.ui.component.ConfirmDialog
import com.example.threadslite.ui.component.EmptyState
import com.example.threadslite.ui.component.PostCard
import com.example.threadslite.util.UiState

@Composable
fun ProfileScreen(
    vm: MainViewModel,
    userId: String,
    currentUserId: String,
    onBack: () -> Unit
) {
    val selectedUser  by vm.selectedUser.collectAsStateWithLifecycle()
    val userPosts     by vm.selectedUserPosts.collectAsStateWithLifecycle()
    val currentUser   by vm.currentUser.collectAsStateWithLifecycle()
    val profileState  by vm.profileState.collectAsStateWithLifecycle()

    val isFollowing             by vm.isFollowingSelectedUser.collectAsStateWithLifecycle()
    val isBlockedByMe           by vm.isSelectedUserBlockedByMe.collectAsStateWithLifecycle()
    val isBlockedByTarget       by vm.isCurrentUserBlockedBySelectedUser.collectAsStateWithLifecycle()
    val profileBlockMessage     by vm.profileBlockMessage.collectAsStateWithLifecycle()
    // Legacy compat — keep for existing feed filter
    val isBlocked               by vm.isSelectedUserBlocked.collectAsStateWithLifecycle()

    val isOwner       = userId == currentUserId
    val displayUser   = if (isOwner) currentUser else selectedUser

    var newUsername   by remember { mutableStateOf("") }
    var profileError  by remember { mutableStateOf<String?>(null) }

    var postToDelete   by remember { mutableStateOf<Post?>(null) }
    var postToRepost   by remember { mutableStateOf<Post?>(null) }
    var repostContent  by remember { mutableStateOf("") }
    var showBlockConfirm by remember { mutableStateOf(false) }

    val isSaving = profileState is UiState.Loading

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.updateAvatarUrl(uri)
    }

    LaunchedEffect(userId) {
        if (!isOwner) vm.openProfileEnhanced(userId)
        else vm.observePostsByUser(userId)
    }

    LaunchedEffect(profileState) {
        when (val s = profileState) {
            is UiState.Success -> {
                newUsername  = ""
                profileError = null
                vm.resetProfileState()
            }
            is UiState.Error -> {
                profileError = s.message
                vm.resetProfileState()
            }
            else -> {}
        }
    }

    postToDelete?.let { post ->
        ConfirmDialog(
            title = "Delete post", message = "Delete this post permanently?", confirmText = "Delete",
            onConfirm = { vm.deletePost(post) }, onDismiss = { postToDelete = null }
        )
    }

    // Block confirm
    if (showBlockConfirm && displayUser != null) {
        ConfirmDialog(
            title       = "Block @${displayUser!!.username}?",
            message     = "You will no longer see this user's posts or profile.",
            confirmText = "Block",
            dismissText = "Cancel",
            onConfirm   = { vm.blockUser(userId); showBlockConfirm = false },
            onDismiss   = { showBlockConfirm = false }
        )
    }

    postToRepost?.let { post ->
        AlertDialog(
            onDismissRequest = { postToRepost = null },
            title  = { Text("Repost", fontWeight = FontWeight.Bold) },
            text   = {
                Column {
                    Text("↩ @${post.authorUsername}: ${post.content}", fontSize = 12.sp, color = Color(0xFF757575), maxLines = 2)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = repostContent, onValueChange = { repostContent = it },
                        placeholder = { Text("Add comment...", color = Color(0xFFBDBDBD)) },
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), minLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { vm.repost(post, repostContent); postToRepost = null }) {
                    Text("Repost", color = Color.Black, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { postToRepost = null; repostContent = "" }) { Text("Cancel", color = Color(0xFF757575)) }
            },
            containerColor = Color.White
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F8F8)).statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("← Back", color = Color.Black, fontWeight = FontWeight.Medium) }
            Spacer(Modifier.weight(1f))
            Text(if (isOwner) "My Profile" else "Profile", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(60.dp))
        }

        HorizontalDivider(color = Color(0xFFE0E0E0))

        // ── Block/access guard ─────────────────────────────────────────────────
        if (!isOwner && isBlockedByTarget) {
            EmptyState(message = profileBlockMessage ?: "You cannot view this profile.")
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AvatarImage(avatarUrl = displayUser?.avatarUrl ?: "", username = displayUser?.username ?: "", size = 72)
                    Spacer(Modifier.height(12.dp))
                    Text("@${displayUser?.username ?: "Loading..."}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    if (!displayUser?.email.isNullOrBlank()) {
                        Text(displayUser!!.email, fontSize = 13.sp, color = Color(0xFF757575))
                    }
                    
                    if (!isOwner && displayUser != null) {
                        Spacer(Modifier.height(16.dp))

                        // If I blocked this user
                        if (isBlockedByMe) {
                            Text(
                                profileBlockMessage ?: "You have blocked this user.",
                                fontSize = 13.sp, color = Color(0xFF757575),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Button(
                                onClick = { vm.unblockUser(userId) },
                                colors  = ButtonDefaults.buttonColors(containerColor = Color(0xFFF5F5F5), contentColor = Color.Black),
                                shape   = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()
                            ) { Text("Unblock") }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { vm.toggleFollow(userId) },
                                    colors  = ButtonDefaults.buttonColors(
                                        containerColor = if (isFollowing) Color.White else Color.Black,
                                        contentColor   = if (isFollowing) Color.Black else Color.White
                                    ),
                                    border = if (isFollowing) androidx.compose.foundation.BorderStroke(1.dp, Color.Black) else null,
                                    shape  = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f)
                                ) { Text(if (isFollowing) "Following" else "Follow") }

                                Button(
                                    onClick = { showBlockConfirm = true },
                                    colors  = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFF5F5F5),
                                        contentColor   = Color(0xFFD32F2F)
                                    ),
                                    shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f)
                                ) { Text("Block") }
                            }
                        }
                    }
                }
            }

            if (isOwner) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Edit Profile", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color.Black)
                        
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Avatar", fontSize = 14.sp)
                            TextButton(onClick = { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                                Text("Change Photo", color = Color(0xFF1565C0))
                            }
                        }

                        OutlinedTextField(
                            value = newUsername, onValueChange = { newUsername = it },
                            placeholder = { Text("New username", color = Color(0xFFBDBDBD)) },
                            enabled = !isSaving, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Black, unfocusedBorderColor = Color(0xFFE0E0E0), cursorColor = Color.Black)
                        )

                        profileError?.let { Text(it, color = Color(0xFFB00020), fontSize = 12.sp) }

                        Button(
                            onClick = { if (newUsername.isNotBlank()) vm.updateUsername(newUsername) },
                            enabled = newUsername.isNotBlank() && !isSaving,
                            modifier = Modifier.fillMaxWidth().height(44.dp), shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White, disabledContainerColor = Color(0xFFBDBDBD))
                        ) {
                            if (isSaving) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            else Text("Save Username", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            item { Text("Posts", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.Black, modifier = Modifier.padding(vertical = 4.dp)) }

            if (userPosts.isEmpty()) {
                item { EmptyState("No posts yet.") }
            } else {
                items(userPosts, key = { it.postId }) { post ->
                    PostCard(
                        data = post, currentUserId = currentUserId,
                        onDeleteClick = { postToDelete = it }, onRepostClick = { postToRepost = it; repostContent = "" }
                    )
                }
            }
        }
    }
}
