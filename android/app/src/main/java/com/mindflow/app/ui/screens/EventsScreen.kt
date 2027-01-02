package com.mindflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindflow.app.data.model.EventItem
import com.mindflow.app.data.model.EventStatus
import com.mindflow.app.data.model.SourceType
import com.mindflow.app.ui.MindFlowViewModel
import com.mindflow.app.ui.components.Chip
import com.mindflow.app.ui.components.glassTextFieldColors
import com.mindflow.app.ui.components.MindFlowCard
import com.mindflow.app.ui.components.MintFilterChip
import com.mindflow.app.ui.components.SourceChip
import com.mindflow.app.ui.theme.MindFlowBg
import com.mindflow.app.ui.theme.MindFlowLineSoft
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowSurface
import com.mindflow.app.ui.theme.MindFlowSurfaceHigh
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextSecondary
import com.mindflow.app.ui.theme.MindFlowTextTertiary
import com.mindflow.app.util.timeAgo

@Composable
fun MessagesScreen(
    viewModel: MindFlowViewModel,
    onOpenTask: (String) -> Unit,
    onNavigate: (String) -> Unit,
) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    var sourceFilter by remember { mutableStateOf<SourceType?>(null) }
    var query by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<String?>(null) }

    val filtered = events
        .filter { sourceFilter == null || it.source == sourceFilter }
        .filter {
            query.isBlank() ||
                it.title.contains(query, ignoreCase = true) ||
                it.summary.contains(query, ignoreCase = true) ||
                it.app.contains(query, ignoreCase = true)
        }
        .sortedByDescending { it.receivedAt }
    val unread = events.count { it.status == EventStatus.PENDING }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .size(40.dp)
                        .background(MindFlowSurfaceHigh, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Outlined.MarkEmailRead,
                        contentDescription = null,
                        tint = MindFlowTextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("搜索消息、发送人、平台", color = MindFlowTextTertiary, fontSize = 12.sp) },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = MindFlowTextTertiary)
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = glassTextFieldColors(),
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = sourceFilter == null,
                    onClick = { sourceFilter = null },
                    label = { Text("全部", fontSize = 11.sp) },
                    colors = messageChipColors(),
                )
                SourceType.entries.forEach { source ->
                    MintFilterChip(
                        text = source.label,
                        selected = sourceFilter == source,
                        onClick = { sourceFilter = source },
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { event ->
            MessageCard(
                event = event,
                expanded = expandedId == event.id,
                onToggle = { expandedId = if (expandedId == event.id) null else event.id },
                onOpenTask = onOpenTask,
                onConvert = {
                    viewModel.convertEvent(event.id) { taskId -> onOpenTask(taskId) }
                },
                onIgnore = { viewModel.ignoreEvent(event.id) },
            )
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun messageChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MindFlowMint,
    selectedLabelColor = Color.White,
    labelColor = MindFlowTextTertiary,
    containerColor = Color(0xFFF3FAF6),
)

@Composable
private fun MessageCard(
    event: EventItem,
    expanded: Boolean,
    onToggle: () -> Unit,
    onOpenTask: (String) -> Unit,
    onConvert: () -> Unit,
    onIgnore: () -> Unit,
) {
    val important = event.status == EventStatus.PENDING || event.tags.any { it == "P0" || it.contains("重要") }
    MindFlowCard(onClick = onToggle) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SourceChip(event.source)
            Spacer(Modifier.width(8.dp))
            if (important) {
                Box(
                    Modifier
                        .size(6.dp)
                        .background(MindFlowMint, CircleShape),
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                timeAgo(event.receivedAt),
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            event.title,
            style = MaterialTheme.typography.titleMedium,
            color = MindFlowText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            event.summary,
            style = MaterialTheme.typography.bodySmall,
            color = MindFlowTextTertiary,
            maxLines = if (expanded) 10 else 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${event.app} · ${event.project ?: "未关联项目"}",
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
                modifier = Modifier.weight(1f),
            )
            if (event.relatedTaskId != null) {
                Chip("已提取 ${event.relatedTaskId}", MindFlowMint)
            } else if (event.status == EventStatus.PENDING) {
                Chip("待处理", MindFlowTextSecondary)
            }
        }

        if (expanded) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MindFlowLineSoft)
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .border(1.dp, MindFlowMint.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
            ) {
                Text(
                    event.raw ?: event.summary,
                    style = MaterialTheme.typography.labelSmall,
                    color = MindFlowTextSecondary,
                    fontFamily = FontFamily.Monospace,
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = MindFlowMint,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "AI 摘要：${event.summary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextSecondary,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (event.relatedTaskId != null) {
                    Button(
                        onClick = { onOpenTask(event.relatedTaskId) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MindFlowMint,
                            contentColor = Color.White,
                        ),
                    ) { Text("查看任务", fontSize = 12.sp) }
                } else if (event.status == EventStatus.PENDING) {
                    Button(
                        onClick = onConvert,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MindFlowMint,
                            contentColor = Color.White,
                        ),
                    ) { Text("提取任务", fontSize = 12.sp) }
                }
                TextButton(onClick = onIgnore) {
                    Text("忽略", color = MindFlowTextTertiary, fontSize = 12.sp)
                }
            }
        }
    }
}
