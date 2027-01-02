package com.mindflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindflow.app.data.model.Task
import com.mindflow.app.data.model.TaskStatus
import com.mindflow.app.ui.MindFlowViewModel
import com.mindflow.app.ui.components.GlassOutlinedButton
import com.mindflow.app.ui.components.*
import com.mindflow.app.ui.theme.*
import com.mindflow.app.util.timeAgo

private enum class ApprovalMode { APPROVE, REJECT }

// v4：审批页同样有醒目 Tab 筛选
private enum class ApprovalTab(val label: String) {
    APPROVE("待批准"),
    REVIEW("待审核"),
    DONE("已处理"),
}

@Composable
fun ApprovalsScreen(
    viewModel: MindFlowViewModel,
    onOpenTask: (String) -> Unit,
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val approvals = tasks.filter { it.status == TaskStatus.WAITING_CONFIRMATION }
    val reviews = tasks.filter { it.status == TaskStatus.WAITING_REVIEW }
    val handled = tasks.filter { it.status in DONE_STATUSES }
    var tab by remember { mutableStateOf(ApprovalTab.APPROVE) }

    var dialogTask by remember { mutableStateOf<Task?>(null) }
    var quickPassTask by remember { mutableStateOf<Task?>(null) } // v9: 快速通过也要确认，不绕过审核闸门
    var mode by remember { mutableStateOf(ApprovalMode.APPROVE) }
    var note by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Text("等你拍板", fontSize = 28.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = MindFlowText)
                Spacer(Modifier.height(4.dp))
                // v8 删减：只留后果句——批准前不执行，审核后才算数，默认不推送
                Text(
                    "批准前 AI 不会执行，执行完也要你审核才算数；默认不提交、不推送。",
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MindFlowTextSecondary,
                )
                Spacer(Modifier.height(16.dp))
                FlowSteps(current = 2)
                Spacer(Modifier.height(16.dp))
                // 醒目分段 Tab + 数量角标
                SegmentedTabs(
                    labels = ApprovalTab.entries.map { it.label },
                    counts = listOf(approvals.size, reviews.size, handled.size),
                    selectedIndex = tab.ordinal,
                    onSelect = { tab = ApprovalTab.entries[it] },
                )
            }
        }
        if (tab == ApprovalTab.APPROVE) {
        item {
            SectionTitle("待你授权 · ${approvals.size}")
        }

        if (approvals.isEmpty()) {
            item {
                EmptyHint(
                    if (reviews.isNotEmpty()) "没有待批准的方案，还有 ${reviews.size} 个结果等你审核"
                    else "没有待批准的方案，AI 出了新方案会出现在这里",
                    actionLabel = if (reviews.isNotEmpty()) "去审核结果" else null,
                    onAction = if (reviews.isNotEmpty()) ({ tab = ApprovalTab.REVIEW }) else null,
                )
            }
        }

        items(approvals, key = { it.id }, contentType = { "approval" }) { task ->
            ApprovalCard(
                task = task,
                onOpen = { onOpenTask(task.id) },
                onApprove = {
                    dialogTask = task
                    mode = ApprovalMode.APPROVE
                },
                onReject = {
                    note = ""
                    dialogTask = task
                    mode = ApprovalMode.REJECT
                },
            )
        }

        }
        if (tab == ApprovalTab.REVIEW) {
        item {
            SectionTitle("待你审核 · ${reviews.size}")
        }

        if (reviews.isEmpty()) {
            item {
                EmptyHint(
                    if (approvals.isNotEmpty()) "没有待审核的结果，还有 ${approvals.size} 个方案等你批准"
                    else "没有待审核的结果，任务执行完会出现在这里",
                    actionLabel = if (approvals.isNotEmpty()) "去批准方案" else null,
                    onAction = if (approvals.isNotEmpty()) ({ tab = ApprovalTab.APPROVE }) else null,
                )
            }
        }

        items(reviews, key = { it.id }, contentType = { "review" }) { task ->
            ReviewCard(
                task = task,
                onOpen = { onOpenTask(task.id) },
                onQuickApprove = { quickPassTask = task },
            )
        }

        }
        if (tab == ApprovalTab.DONE) {
            item {
                SectionTitle("已处理 · ${handled.size}")
            }
            if (handled.isEmpty()) {
                item { EmptyHint("还没有已处理的任务，批准或审核过的会出现在这里") }
            }
            items(handled, key = { it.id }, contentType = { "handled" }) { task ->
                TaskListItem(task = task, onClick = { onOpenTask(task.id) })
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    val task = dialogTask
    if (task != null) {
        GlassAlertDialog(
            onDismissRequest = { dialogTask = null },
            title = {
                Text(if (mode == ApprovalMode.APPROVE) "确认任务计划与权限" else "拒绝授权")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        task.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MindFlowText,
                    )
                    if (mode == ApprovalMode.APPROVE) {
                        Text(
                            "请求的权限范围：",
                            style = MaterialTheme.typography.labelSmall,
                            color = MindFlowTextTertiary,
                        )
                        task.permissions.filter { it.granted }.forEach { permission ->
                            Text(
                                "✓ ${permission.label}",
                                color = MindFlowGreen,
                                fontSize = 12.sp,
                            )
                        }
                        // v9: 未授权边界也要明示，不能只报喜——开发者要知道 AI 不能碰什么
                        task.permissions.filter { !it.granted }.forEach { permission ->
                            Text(
                                "✕ ${permission.label}（未授权）",
                                color = MindFlowTextSecondary,
                                fontSize = 12.sp,
                            )
                        }
                        Text(
                            "默认不提交、不推送、不部署。影响分析中的推测项需人工判断。",
                            style = MaterialTheme.typography.labelSmall,
                            color = MindFlowTextSecondary, // v9: 后果句用可读灰，不用警示色小字
                        )
                    } else {
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text("拒绝原因（可选）") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth(),
                            colors = glassTextFieldColors(),
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mode == ApprovalMode.APPROVE) {
                            viewModel.approveTask(task.id)
                        } else {
                            viewModel.rejectTask(task.id, note)
                        }
                        dialogTask = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (mode == ApprovalMode.APPROVE) MindFlowCyan else MindFlowRed,
                        contentColor = Color.White, // v9: 红底配白字，原深字压红底不可读
                    ),
                ) {
                    Text(if (mode == ApprovalMode.APPROVE) "确认授权" else "确认拒绝")
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogTask = null }) { Text("返回") }
            },
            containerColor = Color(0xFFF3FAF6),
        )
    }

    // v9: 快速通过确认——通过即算审核完成，仍要一次明确确认，并提醒先看证据
    val qp = quickPassTask
    if (qp != null) {
        GlassAlertDialog(
            onDismissRequest = { quickPassTask = null },
            title = { Text("确认通过审核？") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(qp.title, style = MaterialTheme.typography.titleMedium, color = MindFlowText)
                    Text(
                        qp.execution?.stats?.let {
                            "${it.files} 个文件 · +${it.additions}/-${it.deletions} · ${it.passed}/${it.tests} 项测试通过"
                        } ?: "证据已回传",
                        style = MaterialTheme.typography.bodySmall,
                        color = MindFlowTextSecondary,
                    )
                    Text(
                        "通过后即算审核完成；默认仍不提交、不推送。没看过证据建议先点「查看证据」。",
                        style = MaterialTheme.typography.labelSmall,
                        color = MindFlowTextSecondary,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.reviewTask(qp.id, accept = true)
                        quickPassTask = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MindFlowCyan,
                        contentColor = Color.White,
                    ),
                ) { Text("确认通过") }
            },
            dismissButton = {
                TextButton(onClick = { quickPassTask = null }) { Text("再看看") }
            },
            containerColor = Color(0xFFF3FAF6),
        )
    }
}

@Composable
private fun ApprovalCard(
    task: Task,
    onOpen: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit,
) {
    val confirmed = task.impacts.count { it.relation == com.mindflow.app.data.model.ImpactRelation.CONFIRMED }
    val grantedLabels = task.permissions.filter { it.granted }.take(4).joinToString("、") { it.label }
    MindFlowCard(onClick = onOpen) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SourceChip(task.source)
            RiskChip(task.risk)
            Spacer(Modifier.weight(1f))
            Text(timeAgo(task.updatedAt), style = MaterialTheme.typography.labelSmall, color = MindFlowTextTertiary)
        }
        Spacer(Modifier.height(10.dp))
        Text(task.title, style = MaterialTheme.typography.titleMedium, color = MindFlowText)
        Spacer(Modifier.height(4.dp))
        Text(
            task.summary,
            style = MaterialTheme.typography.bodySmall,
            color = MindFlowTextSecondary, // v9: 摘要是决策依据，升到二级灰
            maxLines = 2,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )
        if (task.plan.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text("方案步骤", style = MaterialTheme.typography.labelSmall, color = MindFlowTextTertiary)
            Spacer(Modifier.height(4.dp))
            task.plan.take(3).forEachIndexed { index, step ->
                Text(
                    "${index + 1}. ${step.title}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextSecondary,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, // v9: 截断要有省略号
                )
            }
            if (task.plan.size > 3) {
                Text("…共 ${task.plan.size} 步，点开看全部", style = MaterialTheme.typography.labelSmall, color = MindFlowTextTertiary)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "影响 ${task.impacts.size} 项 · $confirmed 项有证据",
            style = MaterialTheme.typography.labelSmall,
            color = MindFlowTextTertiary,
        )
        if (grantedLabels.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                "授权范围：$grantedLabels",
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
                maxLines = 2,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onApprove,
                modifier = Modifier.weight(1.4f).height(50.dp), // v6: 主决策按钮更宽更醒目
                colors = ButtonDefaults.buttonColors(
                    containerColor = MindFlowCyan,
                    contentColor = Color.White,
                ),
            ) { Text("批准方案", fontSize = 14.sp) }
            GlassOutlinedButton(onClick = onReject, modifier = Modifier.weight(1f).height(50.dp)) {
                Text("打回", fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun ReviewCard(
    task: Task,
    onOpen: () -> Unit,
    onQuickApprove: () -> Unit,
) {
    MindFlowCard(onClick = onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = MindFlowViolet,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(7.dp))
            Text(task.title, style = MaterialTheme.typography.titleMedium, color = MindFlowText, modifier = Modifier.weight(1f))
            Text(task.id, style = MaterialTheme.typography.labelSmall, color = MindFlowTextTertiary)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            task.execution?.stats?.let {
                "${it.files} 个文件 · +${it.additions}/-${it.deletions} · ${it.passed}/${it.tests} 项测试通过"
            } ?: "证据已回传，等待审核",
            style = MaterialTheme.typography.bodySmall,
            color = MindFlowTextTertiary,
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassOutlinedButton(onClick = onOpen, modifier = Modifier.weight(1f)) {
                Text("查看证据", fontSize = 13.sp)
            }
            Button(
                onClick = onQuickApprove,
                modifier = Modifier.weight(1f).height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MindFlowCyan,
                    contentColor = Color.White,
                ),
            ) { Text("快速通过", fontSize = 13.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold) } // v9: 主操作字号不小于次操作
        }
    }
}
