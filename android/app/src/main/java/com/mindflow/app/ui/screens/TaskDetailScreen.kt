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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindflow.app.data.model.*
import com.mindflow.app.ui.MindFlowViewModel
import com.mindflow.app.ui.components.GlassOutlinedButton
import com.mindflow.app.ui.components.*
import com.mindflow.app.ui.theme.*
import com.mindflow.app.util.formatDateTime
import com.mindflow.app.util.percent
import com.mindflow.app.util.timeAgo

private enum class TaskDialog {
    APPROVE, REJECT, CANCEL, REVIEW_ACCEPT, REVIEW_REJECT
}

@Composable
fun TaskDetailScreen(
    taskId: String,
    viewModel: MindFlowViewModel,
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val allMemories by viewModel.memories.collectAsStateWithLifecycle()
    val task = tasks.firstOrNull { it.id == taskId }

    if (task == null) {
        Column(Modifier.padding(20.dp)) {
            Text("未找到该任务", style = MaterialTheme.typography.titleLarge, color = MindFlowText)
            Text("任务可能已被删除，或链接中的任务 ID 不正确。", color = MindFlowTextTertiary)
        }
        return
    }

    var tab by remember(task.id) { mutableIntStateOf(0) }
    var dialog by remember { mutableStateOf<TaskDialog?>(null) }
    var note by remember { mutableStateOf("") }
    val tabs = listOf(
        "概览",
        "影响 ${task.impacts.size}",
        "执行",
        "交付",
        "记忆 ${task.memories.size}",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SourceChip(task.source)
            Spacer(Modifier.width(5.dp))
            StatusChip(task.status)
            Spacer(Modifier.width(5.dp))
            PriorityChip(task.priority)
            Spacer(Modifier.weight(1f))
            Text(task.id, style = MaterialTheme.typography.labelSmall, color = MindFlowTextTertiary)
        }
        Spacer(Modifier.height(2.dp))
        Text(task.title, style = MaterialTheme.typography.headlineMedium, color = MindFlowText)
        Text(
            task.summary,
            style = MaterialTheme.typography.bodyMedium,
            color = MindFlowTextSecondary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Chip(task.project, MindFlowCyan)
            Chip(task.repo, MindFlowTextSecondary)
            Chip(task.targetDevice, MindFlowViolet)
            RiskChip(task.risk)
        }
        Text(
            "来源：${task.sourceLabel} · ${timeAgo(task.updatedAt)} 更新",
            style = MaterialTheme.typography.labelSmall,
            color = MindFlowTextTertiary,
        )

        when (task.status) {
            TaskStatus.WAITING_CONFIRMATION -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { dialog = TaskDialog.APPROVE },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MindFlowCyan,
                            contentColor = Color.White,
                        ),
                    ) { Text("授权执行") }
                    GlassOutlinedButton(
                        onClick = { dialog = TaskDialog.REJECT },
                        modifier = Modifier.weight(1f),
                    ) { Text("拒绝") }
                }
            }

            TaskStatus.WAITING_REVIEW -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { dialog = TaskDialog.REVIEW_ACCEPT },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MindFlowCyan,
                            contentColor = Color.White,
                        ),
                    ) { Text("通过并交付") }
                    GlassOutlinedButton(
                        onClick = {
                            note = ""
                            dialog = TaskDialog.REVIEW_REJECT
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text("驳回重做") }
                }
            }

            TaskStatus.RUNNING,
            TaskStatus.READY,
            TaskStatus.VERIFYING -> {
                GlassOutlinedButton(
                    onClick = { dialog = TaskDialog.CANCEL },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("取消任务", color = MindFlowRed) }
            }

            TaskStatus.FAILED -> {
                Button(
                    onClick = { viewModel.retryTask(task.id) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MindFlowCyan,
                        contentColor = Color.White,
                    ),
                ) { Text("重试执行") }
            }

            else -> Unit
        }

        ScrollableTabRow(
            selectedTabIndex = tab,
            containerColor = Color.Transparent,
            contentColor = MindFlowCyan,
            edgePadding = 0.dp,
            divider = { HorizontalDivider(color = MindFlowLine) },
        ) {
            tabs.forEachIndexed { index, label ->
                Tab(
                    selected = tab == index,
                    onClick = { tab = index },
                    text = {
                        Text(
                            label,
                            fontSize = 12.sp,
                            color = if (tab == index) MindFlowText else MindFlowTextTertiary,
                        )
                    },
                )
            }
        }

        when (tab) {
            0 -> OverviewTab(task)
            1 -> ImpactTab(task)
            2 -> ExecutionTab(task, viewModel)
            3 -> DeliveryTab(task, viewModel)
            4 -> MemoryTab(task, allMemories)
        }

        Spacer(Modifier.height(12.dp))
    }

    when (dialog) {
        TaskDialog.APPROVE -> GlassAlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("确认任务计划与权限") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "授权后任务会调度到 Windows Worker，在隔离工作区中执行。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MindFlowTextSecondary,
                    )
                    task.permissions.filter { it.granted }.take(4).forEach {
                        Text("✓ ${it.label}", color = MindFlowGreen, fontSize = 12.sp)
                    }
                    Text(
                        "默认不提交、不推送、不部署；标记为待确认的影响项仍需人工判断。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MindFlowAmber,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.approveTask(task.id)
                        dialog = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MindFlowCyan,
                        contentColor = Color.White,
                    ),
                ) { Text("确认授权") }
            },
            dismissButton = {
                TextButton(onClick = { dialog = null }) { Text("返回") }
            },
            containerColor = Color(0xFFF3FAF6),
        )

        TaskDialog.REJECT, TaskDialog.REVIEW_REJECT -> GlassAlertDialog(
            onDismissRequest = { dialog = null },
            title = {
                Text(if (dialog == TaskDialog.REJECT) "拒绝授权" else "驳回执行结果")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (dialog == TaskDialog.REJECT) {
                            "任务不会下发到 Worker。请说明原因，便于后续修正计划。"
                        } else {
                            "任务会回到执行中，Worker 复用隔离工作区重新验证。"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MindFlowTextSecondary,
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("原因（可选）") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        colors = glassTextFieldColors(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (dialog == TaskDialog.REJECT) {
                            viewModel.rejectTask(task.id, note)
                        } else {
                            viewModel.reviewTask(task.id, accept = false, note = note)
                        }
                        dialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MindFlowRed),
                ) { Text("确认") }
            },
            dismissButton = {
                TextButton(onClick = { dialog = null }) { Text("返回") }
            },
            containerColor = Color(0xFFF3FAF6),
        )

        TaskDialog.CANCEL -> GlassAlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("取消执行中的任务？") },
            text = {
                Text(
                    "Worker 会收到终止指令，当前工作区保留待清理，不会推送远程变更。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.cancelTask(task.id)
                        dialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MindFlowRed),
                ) { Text("确认取消") }
            },
            dismissButton = {
                TextButton(onClick = { dialog = null }) { Text("返回") }
            },
            containerColor = Color(0xFFF3FAF6),
        )

        TaskDialog.REVIEW_ACCEPT -> GlassAlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("确认交付？") },
            text = {
                Text(
                    "自动测试通过不代表业务正确。确认差异、测试与产物符合验收条件后，结果会归档并写入项目记忆。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.reviewTask(task.id, accept = true)
                        dialog = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MindFlowCyan,
                        contentColor = Color.White,
                    ),
                ) { Text("确认交付") }
            },
            dismissButton = {
                TextButton(onClick = { dialog = null }) { Text("再看看") }
            },
            containerColor = Color(0xFFF3FAF6),
        )

        null -> Unit
    }
}

@Composable
private fun OverviewTab(task: Task) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MindFlowCard {
            SectionTitle("执行计划", "计划由云端生成，每一步都限定在已授权的范围内。")
            Spacer(Modifier.height(10.dp))
            if (task.plan.isEmpty()) {
                EmptyHint("正在生成执行计划…")
            }
            task.plan.forEachIndexed { index, step ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 7.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    when (step.status) {
                        "done" -> Icon(Icons.Outlined.CheckCircle, null, tint = MindFlowGreen, modifier = Modifier.size(17.dp))
                        "running" -> CircularProgressIndicator(
                            modifier = Modifier.size(15.dp),
                            strokeWidth = 1.5.dp,
                            color = MindFlowCyan,
                        )
                        "failed" -> Icon(Icons.Outlined.ErrorOutline, null, tint = MindFlowRed, modifier = Modifier.size(17.dp))
                        else -> Icon(Icons.Outlined.Circle, null, tint = MindFlowTextTertiary, modifier = Modifier.size(15.dp))
                    }
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text(step.title, style = MaterialTheme.typography.bodyMedium, color = MindFlowText)
                        Text(step.detail, style = MaterialTheme.typography.labelSmall, color = MindFlowTextTertiary)
                    }
                    Text(
                        when (step.status) {
                            "done" -> "完成"
                            "running" -> "进行中"
                            "failed" -> "失败"
                            else -> "等待"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when (step.status) {
                            "done" -> MindFlowGreen
                            "running" -> MindFlowCyan
                            "failed" -> MindFlowRed
                            else -> MindFlowTextTertiary
                        },
                    )
                }
                if (index < task.plan.lastIndex) HorizontalDivider(color = MindFlowLine.copy(alpha = 0.55f))
            }
        }

        if (task.requirementChange != null) {
            MindFlowCard {
                SectionTitle("需求变化", "Change Impact Analysis")
                Spacer(Modifier.height(8.dp))
                Text("变更前", style = MaterialTheme.typography.labelSmall, color = MindFlowTextTertiary)
                Text(
                    task.requirementChange.before,
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextTertiary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MindFlowRed.copy(alpha = 0.06f), RoundedCornerShape(8.dp))
                        .padding(9.dp),
                )
                Spacer(Modifier.height(6.dp))
                Text("变更后", style = MaterialTheme.typography.labelSmall, color = MindFlowTextTertiary)
                Text(
                    task.requirementChange.after,
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MindFlowGreen.copy(alpha = 0.06f), RoundedCornerShape(8.dp))
                        .padding(9.dp),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    task.requirementChange.summary,
                    style = MaterialTheme.typography.labelSmall,
                    color = MindFlowTextTertiary,
                )
            }
        }

        MindFlowCard {
            SectionTitle("权限范围", "最小权限原则；高风险操作默认关闭。")
            Spacer(Modifier.height(4.dp))
            task.permissions.forEach { PermissionRow(it) }
        }

        MindFlowCard {
            SectionTitle("审计时间线", "每一步都可追溯。")
            Spacer(Modifier.height(8.dp))
            task.timeline.takeLast(6).reversed().forEach { item ->
                Row(Modifier.padding(vertical = 5.dp)) {
                    Box(
                        Modifier
                            .padding(top = 4.dp)
                            .size(6.dp)
                            .background(
                                when (item.tone) {
                                    "success" -> MindFlowGreen
                                    "warn" -> MindFlowAmber
                                    "danger" -> MindFlowRed
                                    "info" -> MindFlowCyan
                                    else -> MindFlowTextTertiary
                                },
                                RoundedCornerShape(999.dp),
                            ),
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "${item.actor} · ${item.action}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MindFlowText,
                        )
                        item.detail?.let {
                            Text(it, style = MaterialTheme.typography.labelSmall, color = MindFlowTextTertiary)
                        }
                        Text(
                            formatDateTime(item.time),
                            style = MaterialTheme.typography.labelSmall,
                            color = MindFlowTextTertiary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ImpactTab(task: Task) {
    val confirmed = task.impacts.count { it.relation == ImpactRelation.CONFIRMED }
    val suspected = task.impacts.count { it.relation == ImpactRelation.SUSPECTED }
    val pending = task.impacts.count { it.relation == ImpactRelation.PENDING }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MindFlowCard {
            SectionTitle("需求变化影响分析", "沿“需求 → 任务 → 模块 → 接口 → 测试”传播影响。")
            Spacer(Modifier.height(10.dp))
            Row {
                ImpactCount(task.impacts.size.toString(), "候选项", Modifier.weight(1f))
                ImpactCount(confirmed.toString(), "已确认", Modifier.weight(1f), MindFlowGreen)
                ImpactCount(suspected.toString(), "推测", Modifier.weight(1f), MindFlowAmber)
                ImpactCount(pending.toString(), "待确认", Modifier.weight(1f), MindFlowTextTertiary)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "推测关系必须由用户确认，不能当作确定依赖；结果只用于辅助识别潜在影响。",
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
            )
        }

        if (task.impacts.isEmpty()) {
            EmptyHint("影响分析尚未生成")
        }
        task.impacts.forEach { ImpactItemCard(it) }

        MindFlowCard {
            SectionTitle("影响传播路径")
            Spacer(Modifier.height(8.dp))
            Text(
                "需求 v2.4 → RefundService → POST /api/v1/refunds → test_refund_api.py → 待确认影响",
                style = MaterialTheme.typography.bodySmall,
                color = MindFlowCyan,
                fontFamily = FontFamily.Monospace,
            )
        }
    }
}

@Composable
private fun ImpactCount(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    color: Color = MindFlowText,
) {
    Column(modifier) {
        Text(value, color = color, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text(label, color = MindFlowTextTertiary, fontSize = 11.sp)
    }
}

@Composable
private fun ExecutionTab(task: Task, viewModel: MindFlowViewModel) {
    val execution = task.execution
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (execution == null) {
            MindFlowCard {
                EmptyHint(
                    if (task.status == TaskStatus.WAITING_CONFIRMATION) {
                        "授权后，任务会调度到 Windows Worker 并在此显示实时日志。"
                    } else {
                        "任务尚未开始执行。"
                    },
                )
            }
            return@Column
        }

        MindFlowCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(execution.workerName, style = MaterialTheme.typography.titleMedium, color = MindFlowText)
                    Text(
                        execution.branch,
                        style = MaterialTheme.typography.labelSmall,
                        color = MindFlowTextTertiary,
                        fontFamily = FontFamily.Monospace,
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
                    "${execution.progress}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MindFlowTextTertiary,
                    fontFamily = FontFamily.Monospace,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    execution.stats?.let { "${it.files} 个文件 · +${it.additions}/-${it.deletions}" } ?: "证据收集中",
                    style = MaterialTheme.typography.labelSmall,
                    color = MindFlowTextTertiary,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                execution.workspace,
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
                fontFamily = FontFamily.Monospace,
            )
            Spacer(Modifier.height(10.dp))
            LogPane(
                logs = execution.logs,
                live = task.status == TaskStatus.RUNNING,
            )
            if (task.status in ACTIVE_STATUSES) {
                Spacer(Modifier.height(8.dp))
                GlassOutlinedButton(
                    onClick = { viewModel.cancelTask(task.id) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("取消任务", color = MindFlowRed) }
            }
        }

        MindFlowCard {
            SectionTitle("为什么在这台设备执行", "Hybrid Intelligence Scheduler")
            Spacer(Modifier.height(8.dp))
            Text(
                "• 云端负责需求理解、记忆检索与影响分析\n" +
                    "• 本任务需要访问本地仓库、Git 与 pytest，因此调度到 Windows Worker\n" +
                    "• 数据敏感度：中，仅上传授权的差异与测试摘要\n" +
                    "• 高风险操作默认关闭，执行证据全程留痕",
                style = MaterialTheme.typography.bodySmall,
                color = MindFlowTextSecondary,
                lineHeight = 20.sp,
            )
        }
    }
}

@Composable
private fun DeliveryTab(task: Task, viewModel: MindFlowViewModel) {
    val execution = task.execution
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (task.status) {
            TaskStatus.WAITING_REVIEW -> MindFlowCard {
                SectionTitle("执行结果等待审核", "自动测试通过 ≠ 业务正确")
                Spacer(Modifier.height(6.dp))
                Text(
                    "请检查差异、测试覆盖与产物是否符合验收条件。本任务风险等级：${task.risk.label}。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextSecondary,
                )
                Spacer(Modifier.height(9.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.reviewTask(task.id, accept = true) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MindFlowCyan,
                            contentColor = Color.White,
                        ),
                    ) { Text("通过并交付") }
                    GlassOutlinedButton(
                        onClick = { viewModel.reviewTask(task.id, accept = false, note = "需要补充边界测试") },
                        modifier = Modifier.weight(1f),
                    ) { Text("驳回重做") }
                }
            }

            TaskStatus.DELIVERED -> MindFlowCard {
                Text("已交付并写入项目记忆", color = MindFlowGreen, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "${task.reviewer ?: "你"} 已审核通过，默认未提交、未推送。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextSecondary,
                )
            }

            TaskStatus.FAILED -> MindFlowCard {
                Text("执行失败，证据已保留", color = MindFlowRed, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "系统不会无条件自动重试，请检查失败测试后决定是否重试或人工接管。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextSecondary,
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { viewModel.retryTask(task.id) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MindFlowCyan,
                        contentColor = Color.White,
                    ),
                ) { Text("重试执行") }
            }

            else -> Unit
        }

        if (execution == null || (execution.diff.isBlank() && execution.tests.isEmpty())) {
            MindFlowCard { EmptyHint("暂无可审核的执行证据") }
            return@Column
        }

        MindFlowCard {
            SectionTitle("变更摘要", execution.workspace)
            Spacer(Modifier.height(8.dp))
            Row {
                execution.stats?.let { stats ->
                    ImpactCount(stats.files.toString(), "文件", Modifier.weight(1f))
                    ImpactCount("+${stats.additions}", "新增", Modifier.weight(1f), MindFlowGreen)
                    ImpactCount("-${stats.deletions}", "删除", Modifier.weight(1f), MindFlowRed)
                    ImpactCount("${stats.passed}/${stats.tests}", "测试", Modifier.weight(1f), MindFlowCyan)
                }
            }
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
                SectionTitle("代码差异", "仅展示工作区变更，未提交、未推送")
                Spacer(Modifier.height(8.dp))
                val horizontal = rememberScrollState()
                val vertical = rememberScrollState()
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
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
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    execution.artifacts.forEach { artifact ->
                        Chip("${artifact.name} · ${artifact.size}", MindFlowCyan)
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryTab(
    task: Task,
    allMemories: List<MemoryItem>,
) {
    val related = allMemories.filter {
        (it.project == task.project || it.project == "全局") &&
            task.memories.none { ref -> ref.id == it.id }
    }.take(5)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MindFlowCard {
            SectionTitle("本次任务使用的记忆", "这些记忆影响了任务理解与计划生成。")
            Spacer(Modifier.height(8.dp))
            if (task.memories.isEmpty()) {
                EmptyHint("没有检索到相关记忆")
            }
            task.memories.forEach { memory ->
                Row(Modifier.padding(vertical = 5.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(memory.content, style = MaterialTheme.typography.bodySmall, color = MindFlowTextSecondary)
                        Text(
                            "${memory.id} · 可信度 ${percent(memory.credibility)} · ${memory.source}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MindFlowTextTertiary,
                        )
                    }
                }
                HorizontalDivider(color = MindFlowLine.copy(alpha = 0.5f))
            }
        }

        MindFlowCard {
            SectionTitle("其他相关项目记忆", "冲突记忆不会直接参与自动决策。")
            Spacer(Modifier.height(8.dp))
            if (related.isEmpty()) {
                EmptyHint("没有更多相关记忆")
            }
            related.forEach { memory ->
                Row(Modifier.padding(vertical = 5.dp)) {
                    Chip(memory.kind.label, memoryKindColor(memory.kind))
                    Spacer(Modifier.width(7.dp))
                    Column(Modifier.weight(1f)) {
                        Text(memory.content, style = MaterialTheme.typography.bodySmall, color = MindFlowTextSecondary)
                        Text(
                            "${memory.id} · ${memory.source} · ${percent(memory.credibility)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MindFlowTextTertiary,
                        )
                    }
                }
                HorizontalDivider(color = MindFlowLine.copy(alpha = 0.5f))
            }
        }

        MindFlowCard {
            SectionTitle("记忆更新规则")
            Spacer(Modifier.height(6.dp))
            Text(
                "• 交付后写入 1 条任务摘要记忆\n" +
                    "• 区分事实、推测与用户偏好，冲突信息保留版本\n" +
                    "• 失败任务记录原因与后续事项，不把失败方案当作正确经验\n" +
                    "• 用户可随时在记忆图谱中纠正或删除",
                style = MaterialTheme.typography.bodySmall,
                color = MindFlowTextSecondary,
                lineHeight = 20.sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "离线缓存已开启：网络恢复后会同步任务状态与记忆；冲突记录需要你确认。",
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
            )
        }
    }
}
