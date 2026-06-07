package com.example.securebrowser.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.securebrowser.data.db.HistoryEntity
import com.example.securebrowser.viewmodel.HistoryViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onUrlClick: (String) -> Unit,
    historyViewModel: HistoryViewModel
) {
    val historyList by historyViewModel.historyList.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        // ── Top Bar ───────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "History",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            // Clear button — sirf tab dikhao jab history ho
            if (historyList.isNotEmpty()) {
                IconButton(onClick = {
                    historyViewModel.clearAllHistory()
                }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear History",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // ── Content ───────────────────────────────
        if (historyList.isEmpty()) {

            // Empty State
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🌐", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No browsing history found",
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 16.sp
                    )
                }
            }

        } else {

            // Group karo — Today, Yesterday, Earlier
            val grouped = groupHistoryByDate(historyList)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                grouped.forEach { (label, items) ->

                    // Date Header
                    item {
                        Text(
                            text = label,  // TODAY / YESTERDAY / EARLIER
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    // History Items
                    items(items) { history ->
                        HistoryItem(
                            history = history,
                            onClick = { onUrlClick(history.url) }
                        )
                    }
                }
            }
        }
    }
}

// ── Single History Item ───────────────────────────
@Composable
fun HistoryItem(
    history: HistoryEntity,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ── First Letter Avatar ───────────────
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    // Title ka pehla letter
                    text = history.title.firstOrNull()?.uppercase() ?: "W",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // ── Title aur URL ─────────────────────
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = history.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = history.url,
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // ── Time aur Visit Count ──────────────
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatTime(history.lastVisitedTime),
                    color = MaterialTheme.colorScheme.secondary,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (history.visitCount > 1) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${history.visitCount}x",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

// ── Helper — Time format karo ─────────────────────
fun formatTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp

    return when {
        diff < 60 * 60 * 1000 -> {
            // 1 ghante se kam — "2h ago"
            val mins = diff / (60 * 1000)
            if (mins < 1) "Just now" else "${mins}m ago"
        }
        diff < 24 * 60 * 60 * 1000 -> {
            val hours = diff / (60 * 60 * 1000)
            "${hours}h ago"
        }
        else -> {
            // Iske alawa date dikhao
            SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(timestamp))
        }
    }
}

// ── Helper — Group by date ────────────────────────
fun groupHistoryByDate(
    list: List<HistoryEntity>
): Map<String, List<HistoryEntity>> {

    val now = Calendar.getInstance()
    val today = now.get(Calendar.DAY_OF_YEAR)
    val year = now.get(Calendar.YEAR)

    // LinkedHashMap — order maintain karta hai
    val result = LinkedHashMap<String, MutableList<HistoryEntity>>()

    list.forEach { item ->
        val cal = Calendar.getInstance()
        cal.timeInMillis = item.lastVisitedTime

        val label = when {
            cal.get(Calendar.YEAR) == year &&
                    cal.get(Calendar.DAY_OF_YEAR) == today -> "TODAY"

            cal.get(Calendar.YEAR) == year &&
                    cal.get(Calendar.DAY_OF_YEAR) == today - 1 -> "YESTERDAY"

            else -> "EARLIER"
        }

        result.getOrPut(label) { mutableListOf() }.add(item)
    }

    return result
}