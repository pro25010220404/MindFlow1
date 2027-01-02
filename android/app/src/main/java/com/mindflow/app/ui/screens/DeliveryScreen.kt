package com.mindflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindflow.app.data.model.Task
import com.mindflow.app.data.model.TaskStatus
import com.mindflow.app.ui.MindFlowViewModel
import com.mindflow.app.ui.components.GlassOutlinedButton
import com.mindflow.app.ui.components.*
import com.mindflow.app.ui.theme.*
import com.mindflow.app.util.formatDateTime

@Composable
fun DeliveryScreen(
    viewModel: MindFlowViewModel,
    onOpenTask: (String) -> Unit,
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val candidates = tasks.filter {
        it.execution != null &&
            it.status in setOf(TaskStatus.WAITING_REVIEW, TaskStatus.DELIVERED, TaskStatus.FAILED)
    }
    var selectedId by remember {
        mutableStateOf(
            candidates.firstOrNull { it.status == TaskStatus.WAITING_REVIEW }?.id
                ?: candidates.firstOrNull()?.id,
        )
    }
    val selected = tasks.firstOrNull { it.id == selectedId } ?: candidates.firstOrNull()

    var confirmAccept by remember { mutableStateOf(false) }
    var rejectOpen by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(
                    "待审核",
                    tasks.count { it.status == TaskStatus.WAITING_REVIEW }.toString(),
                    "需人工确认",
                    MindFlowViolet,
                    Modifier.weight(1f),
                )
                StatTile(
                    "已交付",
                    tasks.count { it.status == TaskStatus.DELIVERED }.toString(),
                    "写入记忆",
                    MindFlowGreen,
                    Modifier.weight(1f),
                )
                StatTile(
                    "失败",
                    tasks.count { it.status == TaskStatus.FAILED }.toString(),
                    "保留证据",
                    MindFlowRed,
                    Modifier.weight(1f),
                )
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                candidates.forEach { task ->
                    FilterChip(
                        selected = selected?.id == task.id,
                        onClick = { selectedId = task.id },
                        label = { Text("${task.id} · ${task.status.label}", fontSize = 11.sp) },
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
                MindFlowCard { EmptyHint("没有可审核的执行结果") }
            } else {
                DeliveryContent(
                    task = current,
                    onOpenTask = { onOpenTask(current.id) },
                    onAccept = { confirmAccept = true },
                    onReject = {
                        note = ""
                        rejectOpen = true
                    },
                )
            }
        }

        item { Spacer(Modifier.height(10.dp)) }
    }

    val task = selected
    if (task != null && confirmAccept) {
        GlassAlertDialog(
            onDismissRequest = { confirmAccept = false },
            title = { Text("确认交付？") },
            text = {
                Text(
                    "请确认差异、测试与产物符合验收条件。交付后结果会归档并写入项目记忆；默认未提交、未推送。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.reviewTask(task.id, accept = true)
                        confirmAccept = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MindFlowCyan,
                        contentColor = Color.White,
                    ),
                ) { Text("确认交付") }
            },
            dismissButton = { TextButton(onClick = { confirmAccept = false }) { Text("再看看") } },
            containerColor = Color(0xFFF3FAF6),
        )
    }

    if (task != null && rejectOpen) {
        GlassAlertDialog(
            onDismissRequest = { rejectOpen = false },
            title = { Text("驳回执行结果") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "任务会回到执行中，Worker 复用隔离工作区重新验证。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MindFlowTextSecondary,
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("驳回原因") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        colors = glassTextFieldColors(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.reviewTask(task.id, accept = false, note = note)
                        rejectOpen = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MindFlowRed),
                ) { Text("确认驳回") }
            },
            dismissButton = { TextButton(onClick = { rejectOpen = false }) { Text("返回") } },
            containerColor = Color(0xFFF3FAF6),
        )
    }
}

@Composable
private fun DeliveryContent(
    task: Task,
    onOpenTask: () -> Unit,
    onAccept: () -> Unit,
    onReject: () -> Unit,
) {
    val execution = task.execution ?: return
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MindFlowCard(onClick = onOpenTask) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(task.title, style = MaterialTheme.typography.titleMedium, color = MindFlowText)
                    Text(
                        "${task.id} · ${task.execution?.branch ?: ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MindFlowTextTertiary,
                    )
                }
                StatusChip(task.status)
            }
            Spacer(Modifier.height(8.dp))
            Text(task.summary, style = MaterialTheme.typography.bodySmall, color = MindFlowTextTertiary, maxLines = 2)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                execution.stats?.let { stats ->
                    Chip("${stats.files} 文件", MindFlowTextSecondary)
                    Chip("+${stats.additions}/-${stats.deletions}", MindFlowCyan)
                    Chip("${stats.passed}/${stats.tests} tests", MindFlowGreen)
                }
            }
        }

        when (task.status) {
            TaskStatus.WAITING_REVIEW -> MindFlowCard {
                Text("执行结果等待你审核", style = MaterialTheme.typography.titleMedium, color = MindFlowAmber)
                Spacer(Modifier.height(4.dp))
                Text(
                    "风险等级：${task.risk.label}。自动测试通过不等于业务正确，请检查差异与产物。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextSecondary,
                )
                Spacer(Modifier.height(9.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onAccept,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MindFlowCyan,
                            contentColor = Color.White,
                        ),
                    ) { Text("通过并交付", fontSize = 12.sp) }
                    GlassOutlinedButton(onClick = onReject, modifier = Modifier.weight(1f)) {
                        Text("驳回重做", fontSize = 12.sp)
                    }
                }
            }

            TaskStatus.DELIVERED -> MindFlowCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CheckCircle, null, tint = MindFlowGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("已交付并写入项目记忆", style = MaterialTheme.typography.titleMedium, color = MindFlowGreen)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "${task.reviewer ?: "你"} 于 ${formatDateTime(task.updatedAt)} 审核通过，默认未提交、未推送。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextSecondary,
                )
            }

            TaskStatus.FAILED -> MindFlowCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.ErrorOutline, null, tint = MindFlowRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("执行失败，证据已保留", style = MaterialTheme.typography.titleMedium, color = MindFlowRed)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "系统不会无条件自动重试，请检查失败原因后决定是否重试或人工接管。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextSecondary,
                )
            }

            else -> Unit
        }

        if (execution.tests.isNotEmpty()) {
            MindFlowCard {
                SectionTitle("测试结果", "自动测试仅作为验证证据")
                Spacer(Modifier.height(6.dp))
                execution.tests.forEach { TestResultRow(it) }
            }
        }

        if (execution.diff.isNotBlank()) {
            MindFlowCard {
                SectionTitle("代码差异", "仅展示工作区变更")
                Spacer(Modifier.height(8.dp))
                val horizontal = rememberScrollState()
                val vertical = rememberScrollState()
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                        .background(Color(0xFF04070D), RoundedCornerShape(9.dp))
                        .horizontalScroll(horizontal)
                        .padding(10.dp),
                ) {
                    Text(
                        text = execution.diff,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFB9C7C4),
                        fontFamily = FontFamily.Monospace,
                        softWrap = false,
                        modifier = Modifier.verticalScroll(vertical),
                    )
                }
            }
        }

        if (execution.artifacts.isNotEmpty()) {
            MindFlowCard {
                SectionTitle("执行产物")
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    execution.artifacts.forEach { artifact ->
                        Chip("${artifact.name} · ${artifact.size}", MindFlowTextSecondary)
                    }
                }
            }
        }
    }
}
