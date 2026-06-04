package com.example.threadslite.ui.component

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.threadslite.data.model.Post
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private val REACTION_EMOJIS = listOf("👍", "❤️", "😂", "😮", "😢", "😡")

@Composable
fun PostCard(
    data: Post,
    currentUserId: String? = null,
    currentUserReaction: String? = null,
    onDeleteClick: ((Post) -> Unit)? = null,
    onRepostClick: ((Post) -> Unit)? = null,
    onAuthorClick: ((Post) -> Unit)? = null,
    onReact: ((Post, String) -> Unit)? = null,
    onOpenComments: ((Post) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context      = LocalContext.current
    val relativeTime = remember(data.createdAt) { formatRelativeTime(data.createdAt.toDate()) }

    // Controls visibility of the emoji picker row
    var showReactionPicker by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp)),
        shape          = RoundedCornerShape(12.dp),
        color          = Color.White,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {

            // ── Header ────────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.clickable { onAuthorClick?.invoke(data) }
                ) {
                    AvatarImage(avatarUrl = data.authorAvatarUrl, username = data.authorUsername, size = 32)
                    Column {
                        Text(
                            text       = "@${data.authorUsername.ifBlank { "unknown" }}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize   = 14.sp,
                            color      = Color.Black
                        )
                        if (data.isRepost) {
                            Text(text = "🔁 Repost", fontSize = 11.sp, color = Color(0xFF757575))
                        }
                    }
                }
                Text(text = relativeTime, fontSize = 12.sp, color = Color(0xFF9E9E9E))
            }

            Spacer(Modifier.height(10.dp))

            // ── Content ───────────────────────────────────────────────────────
            if (data.content.isNotBlank()) {
                Text(
                    text     = data.content,
                    fontSize = 15.sp,
                    color    = Color(0xFF212121),
                    maxLines = 10,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // ── Post images ───────────────────────────────────────────────────
            if (data.imageUrls.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                ImageGrid(imageUrls = data.imageUrls)
            }

            // ── Location link ─────────────────────────────────────────────────
            if (data.locationUrl.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                TextButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(data.locationUrl)))
                        }
                    },
                    modifier = Modifier.padding(0.dp)
                ) {
                    Text("📍 Open location", fontSize = 13.sp, color = Color(0xFF1565C0))
                }
            }

            // ── Original post box (repost only) ───────────────────────────────
            if (data.isRepost) {
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF7F7F7), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFDDDDDD), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text       = "Reposted from @${data.originalAuthorUsername.ifBlank { "unknown" }}",
                        fontSize   = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color      = Color(0xFF757575)
                    )
                    if (data.originalContent.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text     = data.originalContent,
                            fontSize = 13.sp,
                            color    = Color(0xFF424242),
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (data.originalImageUrls.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        ImageGrid(imageUrls = data.originalImageUrls)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // ── Reaction emoji picker (shown when tapped) ─────────────────────
            AnimatedVisibility(visible = showReactionPicker) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF5F5F5), RoundedCornerShape(24.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    REACTION_EMOJIS.forEach { emoji ->
                        val isSelected = currentUserReaction == emoji
                        Text(
                            text     = emoji,
                            fontSize = if (isSelected) 22.sp else 18.sp,
                            modifier = Modifier
                                .background(
                                    if (isSelected) Color(0xFFE8E8E8) else Color.Transparent,
                                    RoundedCornerShape(50)
                                )
                                .padding(6.dp)
                                .clickable {
                                    onReact?.invoke(data, emoji)
                                    showReactionPicker = false
                                }
                        )
                    }
                }
            }

            // ── Bottom bar: reaction summary + comment count + actions ─────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: reaction summary + comment count
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Reaction area (tap to open picker)
                    val totalReactions = data.reactions.values.sumOf { it }
                    Row(
                        modifier = Modifier
                            .clickable { if (onReact != null) showReactionPicker = !showReactionPicker }
                            .background(Color(0xFFF0F0F0), RoundedCornerShape(16.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (currentUserReaction != null) {
                            Text(currentUserReaction, fontSize = 14.sp)
                            if (totalReactions > 0) {
                                Text("$totalReactions", fontSize = 12.sp, color = Color(0xFF424242))
                            }
                        } else if (totalReactions > 0) {
                            // Show top reacted emoji + count
                            val topEmoji = data.reactions.maxByOrNull { it.value }?.key ?: "👍"
                            Text(topEmoji, fontSize = 14.sp)
                            Text("$totalReactions", fontSize = 12.sp, color = Color(0xFF424242))
                        } else {
                            Text("+ React", fontSize = 12.sp, color = Color(0xFF757575))
                        }
                    }

                    // Comment count — tappable
                    val commentLabel = if (data.commentsCount > 0) "💬 ${data.commentsCount}" else "💬 Comment"
                    Text(
                        text     = commentLabel,
                        fontSize = 12.sp,
                        color    = if (onOpenComments != null) Color(0xFF424242) else Color(0xFF9E9E9E),
                        modifier = if (onOpenComments != null)
                            Modifier.clickable { onOpenComments(data) }
                        else Modifier
                    )
                }

                // Right: Repost + Delete buttons
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    onRepostClick?.let { callback ->
                        TextButton(onClick = { callback(data) }) {
                            Text("🔁 Repost", fontSize = 12.sp, color = Color(0xFF424242))
                        }
                    }
                    if (currentUserId != null && currentUserId == data.authorId) {
                        onDeleteClick?.let { callback ->
                            TextButton(onClick = { callback(data) }) {
                                Text("🗑", fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─── Legacy overload ──────────────────────────────────────────────────────────
@Composable
fun PostItem(
    data: Post,
    currentUserId: String? = null,
    onDeleteClick: ((Post) -> Unit)? = null,
    onRepostClick: ((Post) -> Unit)? = null,
    onOpenComments: ((Post) -> Unit)? = null,
    modifier: Modifier = Modifier
) = PostCard(data, currentUserId, null, onDeleteClick, onRepostClick, onOpenComments = onOpenComments, modifier = modifier)

// ─── Time helper ──────────────────────────────────────────────────────────────
private fun formatRelativeTime(date: Date): String {
    val diffMs = System.currentTimeMillis() - date.time
    val secs   = TimeUnit.MILLISECONDS.toSeconds(diffMs)
    val mins   = TimeUnit.MILLISECONDS.toMinutes(diffMs)
    val hours  = TimeUnit.MILLISECONDS.toHours(diffMs)
    val days   = TimeUnit.MILLISECONDS.toDays(diffMs)
    return when {
        secs  < 60 -> "Just now"
        mins  < 60 -> "${mins}m ago"
        hours < 24 -> "${hours}h ago"
        days  <  7 -> "${days}d ago"
        else       -> SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(date)
    }
}
