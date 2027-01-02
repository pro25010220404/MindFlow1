package com.mindflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindflow.app.data.model.DeviceKind
import com.mindflow.app.data.model.Task
import com.mindflow.app.data.model.TaskStatus
import com.mindflow.app.ui.MindFlowViewModel
import com.mindflow.app.ui.components.GlassOutlinedButton
import com.mindflow.app.ui.components.*
import com.mindflow.app.ui.theme.*
import com.mindflow.app.util.formatDateTime
import com.mindflow.app.util.timeAgo

@Composable
fun ExecutionScreen(
    viewModel: MindFlowViewModel,
    onOpenTask: (String) -> Unit,
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val devices by viewModel.devices.collectAsStateWithLifecycle()
    val worker = devices.firstOrNull { it.kind == DeviceKind.WORKER }

    val candidates = tasks.filter {
        it.execution != null && (it.execution.logs.isNotEmpty() || it.status in ACTIVE_STATUSES)
    }
    var selectedId by remember {
        mutableStateOf(
            candidates.firstOrNull { it.status == TaskStatus.RUNNING }?.id
                ?: candidates.firstOrNull()?.id,
        )
    }
    val selected = tasks.firstOrNull { it.id == selectedId } ?: candidates.firstOrNull()

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            MindFlowCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.Computer,
                        contentDescription = null,
                        tint = MindFlowGreen,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text(worker?.name ?: "Windows Worker", style = MaterialTheme.typography.titleMedium, color = MindFlowText)
                        Text(
                            worker?.version ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MindFlowTextTertiary,
                        )
                    }
                    Chip("隔离工作区", MindFlowGreen)
                }
                Spacer(Modifier.height(10.dp))
                worker?.metrics?.forEach { metric ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            metric.label,
                            color = MindFlowTextTertiary,
                            fontSize = 11.sp,
                            modifier = Modifier.width(70.dp),
                        )
                        LinearProgressIndicator(
                            progress = { metric.percent / 100f },
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp),
                            color = MindFlowCyan,
                            trackColor = MindFlowLine,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(metric.value, color = MindFlowTextSecondary, fontSize = 11.sp)
                    }
                    Spacer(Modifier.height(5.dp))
                }
                Text(
                    "心跳 ${worker?.lastSeen?.let { timeAgo(it) } ?: "刚刚"} · WSS / TLS 1.3 · 未授权操作 0 次",
                    style = MaterialTheme.typography.labelSmall,
                    color = MindFlowTextTertiary,
                )
            }
        }

        item {
            Text(
                "执行队列",
                style = MaterialTheme.typography.titleMedium,
                color = MindFlowText,
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (candidates.isEmpty()) {
                    Text("当前没有执行记录", color = MindFlowTextTertiary, fontSize = 12.sp)
                }
                candidates.forEach { task ->
                    FilterChip(
                        selected = selected?.id == task.id,
                        onClick = { selectedId = task.id },
                        label = {
                            Text(
                                "${task.id} · ${task.status.label}",
                                fontSize = 11.sp,
                                maxLines = 1,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MindFlowCyan.copy(alpha = 0.16f),
                            selectedLabelColor = MindFlowCyan,
                            labelColor = MindFlowTextTertiary,
                            containerColor = Color(0xFFF3FAF6),
                        ),
                    )
                }
            }
        }

        item {
            val current = selected
            if (current == null) {
                MindFlowCard { EmptyHint("选择一个执行记录查看日志") }
            } else {
                ConsoleCard(
                    task = current,
                    onOpenTask = { onOpenTask(current.id) },
                    onCancel = {
                        viewModel.cancelTask(current.id)
                    },
                )
            }
        }

        item {
            MindFlowCard {
                SectionTitle("最近完成")
                Spacer(Modifier.height(6.dp))
                val finished = tasks.filter {
                    it.execution?.finishedAt != null &&
                        it.status in setOf(TaskStatus.WAITING_REVIEW, TaskStatus.DELIVERED, TaskStatus.FAILED)
                }
                if (finished.isEmpty()) {
                    EmptyHint("暂无完成记录")
                }
                finished.forEachIndexed { index, task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                task.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MindFlowText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "${task.id} · ${task.execution?.finishedAt?.let { formatDateTime(it) } ?: ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MindFlowTextTertiary,
                            )
                        }
                        StatusChip(task.status)
                        TextButton(onClick = { selectedId = task.id }) {
                            Text("日志", color = MindFlowCyan, fontSize = 11.sp)
                        }
                    }
                    if (index < finished.lastIndex) HorizontalDivider(color = MindFlowLine.copy(alpha = 0.5f))
                }
            }
        }

        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
private fun ConsoleCard(
    task: Task,
    onOpenTask: () -> Unit,
    onCancel: () -> Unit,
) {
    val execution = task.execution ?: return
    MindFlowCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(task.title, style = MaterialTheme.typography.titleMedium, color = MindFlowText)
                Text(
                    "${task.id} · ${execution.branch}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MindFlowTextTertiary,
                )
            }
            StatusChip(task.status)
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { execution.progress / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp),
            color = if (task.status == TaskStatus.VERIFYING) MindFlowViolet else MindFlowCyan,
            trackColor = MindFlowLine,
        )
        Spacer(Modifier.height(4.dp))
        Row {
            Text(
                "${execution.progress}% · ${execution.workerId}",
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
                fontFamily = FontFamily.Monospace,
            )
            Spacer(Modifier.weight(1f))
            Text(
                execution.stats?.let { "${it.passed}/${it.tests} tests" } ?: "运行中",
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
            )
        }
        Spacer(Modifier.height(10.dp))
        LogPane(logs = execution.logs, live = task.status == TaskStatus.RUNNING)
        Spacer(Modifier.height(10.dp))
        Text(
            execution.workspace,
            style = MaterialTheme.typography.labelSmall,
            color = MindFlowTextTertiary,
            fontFamily = FontFamily.Monospace,
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Button(
                onClick = onOpenTask,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MindFlowCyan,
                    contentColor = Color.White,
                ),
            ) { Text("打开任务", fontSize = 12.sp) }
            if (task.status in ACTIVE_STATUSES) {
                GlassOutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                    Text("终止", color = MindFlowRed, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MindFlowGreen.copy(alpha = 0.06f), RoundedCornerShape(8.dp))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Outlined.Shield,
                contentDescription = null,
                tint = MindFlowGreen,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "仅执行白名单命令 · 未提交、未推送 · 审计记录已开启",
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextSecondary,
            )
        }
    }
}
