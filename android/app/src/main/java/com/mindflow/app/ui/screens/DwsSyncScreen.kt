package com.mindflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.mindflow.app.data.dws.DwsConversation
import com.mindflow.app.data.dws.DwsMessage
import com.mindflow.app.data.model.Project
import com.mindflow.app.data.remote.dto.MessageInsightDto
import com.mindflow.app.ui.MindFlowViewModel
import com.mindflow.app.ui.components.Chip
import com.mindflow.app.ui.components.MintSwitch
import com.mindflow.app.ui.components.EmptyHint
import com.mindflow.app.ui.components.GlassOutlinedButton
import com.mindflow.app.ui.components.rememberGlassMessage
import com.mindflow.app.ui.components.MindFlowCard
import com.mindflow.app.ui.components.ProjectPickerSheet
import com.mindflow.app.ui.theme.MindFlowLine
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowRed
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextSecondary
import com.mindflow.app.ui.theme.MindFlowTextTertiary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 钉钉消息采集：入口在「设置 → 连接与通知」。
 * 视觉沿用全局玻璃卡片 + 薄荷主色的风格。
 */
@Composable
fun DwsSyncScreen(
    viewModel: MindFlowViewModel,
    onBack: () -> Unit = {},
) {
    val showGlassMessage = rememberGlassMessage()
    val state by viewModel.dwsState.collectAsStateWithLifecycle()
    val conversations by viewModel.dwsConversations.collectAsStateWithLifecycle(initialValue = emptyList())
    val messages by viewModel.dwsRecentMessages.collectAsStateWithLifecycle(initialValue = emptyList())
    val pending by viewModel.dwsPendingUploads.collectAsStateWithLifecycle(initialValue = 0)
    val failed by viewModel.dwsFailedUploads.collectAsStateWithLifecycle(initialValue = 0)
    val insights by viewModel.dwsInsights.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val bindings by viewModel.conversationBindings.collectAsStateWithLifecycle()

    val enabledCount = conversations.count { it.enabled }
    var pickerConversation by remember { mutableStateOf<DwsConversation?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            StatusCard(
                state = state,
                pending = pending,
                failed = failed,
                onRefresh = { viewModel.refreshDws() },
                onToggleRealtime = {
                    if (state.realtimeActive) viewModel.stopDwsRealtime()
                    else viewModel.startDwsRealtime()
                },
                onUpload = { viewModel.uploadDwsPending() },
            )
        }

        item {
            SectionHeader(
                title = "会话范围",
                subtitle = "只采集已开启的会话，默认全部关闭",
                trailing = if (conversations.isNotEmpty()) "已开启 $enabledCount 个" else null,
            )
        }

        if (conversations.isEmpty()) {
            item { EmptyHint("暂无会话，先刷新连接状态") }
        } else {
            items(conversations, key = { it.id }) { conversation ->
                val binding = bindings.firstOrNull { it.conversationId == conversation.id }
                val boundProjects = binding?.projectIds.orEmpty()
                    .mapNotNull { id -> projects.firstOrNull { it.id == id } }
                    .sortedByDescending { it.id == binding?.primaryProjectId }
                ConversationCard(
                    conversation = conversation,
                    boundProjects = boundProjects,
                    primaryProjectId = binding?.primaryProjectId,
                    onToggle = { enabled ->
                        viewModel.setDwsConversationEnabled(conversation.id, enabled)
                        showGlassMessage(
                            if (enabled) "已开启采集：${conversation.name}" else "已关闭采集：${conversation.name}",
                        )
                    },
                    onSync = { viewModel.syncDwsHistory(conversation.id) },
                    onEditProjects = { pickerConversation = conversation },
                )
            }
        }

        item {
            SectionHeader(
                title = "AI 候选",
                subtitle = if (insights.isEmpty()) "后端分析后在这里出现" else "共 ${insights.size} 条，确认后才会创建任务或记忆",
            )
        }
        if (insights.isEmpty()) {
            item { EmptyHint("暂无候选") }
        } else {
            items(insights, key = { "insight-${it.id}" }) { insight ->
                InsightCard(
                    insight = insight,
                    onConfirm = { viewModel.confirmDwsInsight(insight.id) },
                    onIgnore = { viewModel.ignoreDwsInsight(insight.id) },
                )
            }
        }

        item {
            SectionHeader(
                title = "最近消息",
                subtitle = if (messages.isEmpty()) "暂无已采集消息" else "最近 ${minOf(messages.size, 30)} 条",
            )
        }
        if (messages.isEmpty()) {
            item { EmptyHint("同步后在这里查看已采集的消息") }
        } else {
            items(messages.take(30), key = { it.externalId.ifBlank { "${it.conversationId}-${it.sentAt}" } }) { message ->
                MessageCard(message)
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }

    pickerConversation?.let { conversation ->
        val binding = bindings.firstOrNull { it.conversationId == conversation.id }
        ProjectPickerSheet(
            title = "为「${conversation.name}」选择项目",
            projects = projects,
            initialProjectIds = binding?.projectIds.orEmpty(),
            initialPrimaryId = binding?.primaryProjectId,
            onDismiss = { pickerConversation = null },
            onSave = { projectIds, primaryId ->
                viewModel.setConversationProjects(conversation.id, projectIds, primaryId)
                showGlassMessage(
                    if (projectIds.isEmpty()) "已取消关联项目"
                    else "已为「${conversation.name}」关联 ${projectIds.size} 个项目",
                )
            },
        )
    }
}

@Composable
private fun StatusCard(
    state: com.mindflow.app.data.repository.DwsSyncState,
    pending: Int,
    failed: Int,
    onRefresh: () -> Unit,
    onToggleRealtime: () -> Unit,
    onUpload: () -> Unit,
) {
    val status = state.status
    val connected = status.connected
    MindFlowCard(contentPadding = 20.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(10.dp)
                    .background(if (connected) MindFlowMint else MindFlowTextTertiary, CircleShape),
            )
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    when {
                        status.isMock -> "预览模式"
                        connected -> "钉钉已连接"
                        else -> "钉钉未连接"
                    },
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindFlowText,
                )
                val detail = buildString {
                    if (status.isMock) {
                        append("当前为演示数据，未接入真实钉钉")
                    } else {
                        append("Native DWS")
                        if (status.version.isNotBlank()) append(" v").append(status.version)
                        status.account.displayName?.takeIf { it.isNotBlank() }?.let { append(" · $it") }
                    }
                }
                Text(
                    detail,
                    fontSize = 12.sp,
                    color = MindFlowTextTertiary,
                )
            }
            Chip(
                text = if (state.realtimeActive) "实时采集中" else "未开始实时",
                color = if (state.realtimeActive) MindFlowMint else MindFlowTextTertiary,
            )
        }

        if (status.message.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                status.message,
                style = MaterialTheme.typography.bodySmall,
                color = MindFlowTextSecondary,
            )
        }

        if (state.syncing) {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = MindFlowMint,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "同步中：${state.pagesFetched} 页 / ${state.messagesReceived} 条",
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextSecondary,
                )
            }
        } else {
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    buildString {
                        append("最近同步：")
                        append(state.lastComplete?.let { if (it) "完整" else "不完整" } ?: "无")
                        state.lastStopReason?.let { append(" · $it") }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextTertiary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "待上传 $pending · 失败 $failed",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (failed > 0) MindFlowRed else MindFlowTextTertiary,
                )
            }
        }

        state.lastError?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                it,
                color = MindFlowRed,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MindFlowRed.copy(alpha = 0.09f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }

        Spacer(Modifier.height(14.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = onToggleRealtime,
                shape = RoundedCornerShape(50),
                modifier = Modifier.height(44.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.realtimeActive) MindFlowText else MindFlowMint,
                    contentColor = Color.White,
                ),
            ) {
                Text(
                    if (state.realtimeActive) "停止实时" else "开始实时",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            GlassOutlinedButton(onClick = onRefresh) {
                Text("刷新", fontSize = 13.sp)
            }
            GlassOutlinedButton(onClick = onUpload) {
                Text("上传", fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, start = 4.dp, end = 4.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MindFlowText,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    fontSize = 12.sp,
                    color = MindFlowTextTertiary,
                )
            }
        }
        if (trailing != null) {
            Text(
                trailing,
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
            )
        }
    }
}

@Composable
private fun ConversationCard(
    conversation: DwsConversation,
    boundProjects: List<Project>,
    primaryProjectId: String?,
    onToggle: (Boolean) -> Unit,
    onSync: () -> Unit,
    onEditProjects: () -> Unit,
) {
    MindFlowCard(contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    conversation.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MindFlowText,
                    maxLines = 1,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    buildString {
                        append(
                            when (conversation.type) {
                                "group" -> "群聊"
                                "direct" -> "单聊"
                                else -> "会话"
                            },
                        )
                        append(" · ")
                        append(conversation.lastSyncAt?.let { "上次同步 ${formatTime(it)}" } ?: "尚未同步")
                    },
                    fontSize = 12.sp,
                    color = MindFlowTextTertiary,
                )
            }
            MintSwitch(checked = conversation.enabled, onCheckedChange = onToggle)
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (boundProjects.isEmpty()) {
                Text(
                    "未关联项目",
                    fontSize = 12.sp,
                    color = MindFlowTextTertiary,
                    modifier = Modifier.weight(1f),
                )
            } else {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    boundProjects.take(2).forEach { project ->
                        val isPrimary = project.id == primaryProjectId
                        Chip(
                            if (isPrimary) "${project.name} ★" else project.name,
                            if (isPrimary) MindFlowMint else MindFlowTextSecondary,
                        )
                    }
                    if (boundProjects.size > 2) {
                        Chip("+${boundProjects.size - 2}", MindFlowTextTertiary)
                    }
                }
            }
            TextButton(
                onClick = onEditProjects,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    if (boundProjects.isEmpty()) "关联项目" else "编辑",
                    fontSize = 12.sp,
                    color = MindFlowMint,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (conversation.enabled) "已授权，仅采集此会话" else "未开启，不采集此会话",
                fontSize = 12.sp,
                color = if (conversation.enabled) MindFlowMint else MindFlowTextTertiary,
                modifier = Modifier.weight(1f),
            )
            GlassOutlinedButton(onClick = onSync, enabled = conversation.enabled) {
                Text("同步历史", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun InsightCard(
    insight: MessageInsightDto,
    onConfirm: () -> Unit,
    onIgnore: () -> Unit,
) {
    val kindLabel = when (insight.kind) {
        "task" -> "任务"
        "important" -> "重要"
        "memory" -> "记忆"
        "project" -> "项目"
        else -> insight.kind
    }
    MindFlowCard(contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Chip(kindLabel, MindFlowMint)
            Spacer(Modifier.weight(1f))
            Text(
                "置信度 ${(insight.confidence * 100).toInt()}%",
                fontSize = 12.sp,
                color = MindFlowTextTertiary,
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            insight.title.ifBlank { kindLabel },
            style = MaterialTheme.typography.titleMedium,
            color = MindFlowText,
        )
        if (insight.content.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                insight.content,
                style = MaterialTheme.typography.bodySmall,
                color = MindFlowTextSecondary,
            )
        }
        if (insight.reason.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                insight.reason,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MindFlowTextTertiary,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(50),
                modifier = Modifier.height(44.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MindFlowMint,
                    contentColor = Color.White,
                ),
            ) {
                Text(
                    if (insight.kind == "memory") "记住" else "采纳",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            Spacer(Modifier.width(4.dp))
            TextButton(onClick = onIgnore) {
                Text("忽略", fontSize = 13.sp, color = MindFlowTextTertiary)
            }
        }
    }
}

@Composable
private fun MessageCard(message: DwsMessage) {
    MindFlowCard(contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${message.conversationName.ifBlank { message.conversationId }} · " +
                    (message.senderName ?: "未知发送者"),
                fontSize = 12.sp,
                color = MindFlowTextTertiary,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            Text(
                formatTime(message.sentAt),
                fontSize = 12.sp,
                color = MindFlowTextTertiary,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            message.content.ifBlank { "[${message.messageType}]" },
            style = MaterialTheme.typography.bodyMedium,
            color = MindFlowText,
        )
        if (message.contentStatus.isNotBlank() && message.contentStatus != "normal") {
            Spacer(Modifier.height(6.dp))
            Text(
                when (message.contentStatus) {
                    "encrypted" -> "加密消息，暂无法读取正文"
                    "unsupported" -> "暂不支持的消息类型"
                    else -> message.contentStatus
                },
                fontSize = 12.sp,
                color = MindFlowTextTertiary,
            )
        }
    }
}

private fun formatTime(epochMillis: Long): String =
    SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(epochMillis))
