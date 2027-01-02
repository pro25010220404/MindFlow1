package com.mindflow.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.mindflow.app.data.remote.dto.AIInsightDto
import com.mindflow.app.data.remote.dto.AnalysisRunDto
import com.mindflow.app.data.remote.dto.BackendTaskDto
import com.mindflow.app.data.remote.dto.EvidenceReferenceDto
import com.mindflow.app.data.remote.dto.TaskCandidateDto
import com.mindflow.app.data.remote.dto.WorkbenchProjectDto
import com.mindflow.app.ui.MindFlowViewModel
import com.mindflow.app.ui.components.Chip
import com.mindflow.app.ui.components.EmptyHint
import com.mindflow.app.ui.components.GlassAlertDialog
import com.mindflow.app.ui.components.MindFlowCard
import com.mindflow.app.ui.components.SectionTitle
import com.mindflow.app.ui.components.glassTextFieldColors
import com.mindflow.app.ui.theme.MindFlowAmber
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowRed
import com.mindflow.app.ui.theme.MindFlowSurface
import com.mindflow.app.ui.theme.MindFlowSurfaceHigh
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextSecondary
import com.mindflow.app.ui.theme.MindFlowTextTertiary
import com.mindflow.app.util.WorkbenchFormat

data class WorkbenchActions(
    val refresh: () -> Unit = {},
    val triggerAnalysis: () -> Unit = {},
    val refreshTasks: () -> Unit = {},
    val loadInsightDetail: (Long) -> Unit = {},
    val loadCandidateDetail: (Long) -> Unit = {},
    val acceptCandidate: (Long) -> Unit = {},
    val acceptCandidateWithEdits: (
        Long, String?, String?, String?, String?, String?, String?, String?
    ) -> Unit = { _, _, _, _, _, _, _, _ -> },
    val editCandidate: (
        Long, String?, String?, String?, String?, String?, String?, String?
    ) -> Unit = { _, _, _, _, _, _, _, _ -> },
    val confirmInsight: (Long) -> Unit = {},
    val ignoreCandidate: (Long, String) -> Unit = { _, _ -> },
    val ignoreInsight: (Long, String) -> Unit = { _, _ -> },
    val loadProjectFeed: (Long) -> Unit = {},
    val retryAnalysisRun: (Long) -> Unit = {},
    val clearDetail: () -> Unit = {},
    val clearProjectFeed: () -> Unit = {},
)

@Composable
fun WorkbenchScreen(viewModel: MindFlowViewModel) {
    val state by viewModel.intelligence.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.refreshWorkbench()
        viewModel.loadProjects()
    }
    WorkbenchContent(
        state = state,
        actions = WorkbenchActions(
            refresh = {
                viewModel.refreshWorkbench()
                viewModel.loadProjects()
            },
            triggerAnalysis = { viewModel.triggerAnalysis() },
            refreshTasks = { viewModel.refreshBackendTasks() },
            loadInsightDetail = { viewModel.loadInsightDetail(it) },
            loadCandidateDetail = { viewModel.loadCandidateDetail(it) },
            acceptCandidate = { viewModel.acceptCandidate(it) },
            acceptCandidateWithEdits = { id, title, description, priority, dueAt, dueExpression, assigneeType, assigneeName ->
                viewModel.acceptCandidate(
                    id,
                    title = title,
                    description = description,
                    priority = priority,
                    dueAt = dueAt,
                    dueExpression = dueExpression,
                    assigneeType = assigneeType,
                    assigneeName = assigneeName,
                )
            },
            editCandidate = { id, title, description, priority, dueAt, dueExpression, assigneeType, assigneeName ->
                viewModel.editCandidate(
                    id,
                    title = title,
                    description = description,
                    priority = priority,
                    dueAt = dueAt,
                    dueExpression = dueExpression,
                    assigneeType = assigneeType,
                    assigneeName = assigneeName,
                )
            },
            confirmInsight = { viewModel.confirmInsight(it) },
            ignoreCandidate = { id, note -> viewModel.ignoreCandidate(id, note) },
            ignoreInsight = { id, note -> viewModel.ignoreInsight(id, note) },
            loadProjectFeed = { viewModel.loadProjectFeed(it) },
            retryAnalysisRun = { viewModel.retryAnalysisRun(it) },
            clearDetail = { viewModel.clearIntelligenceDetail() },
            clearProjectFeed = { viewModel.clearProjectFeed() },
        ),
    )
}

@Composable
fun WorkbenchContent(
    state: com.mindflow.app.data.repository.IntelligenceUiState,
    actions: WorkbenchActions = WorkbenchActions(),
    initialEditCandidate: TaskCandidateDto? = null,
    initialIgnoreCandidate: TaskCandidateDto? = null,
) {
    var editCandidate by remember { mutableStateOf(initialEditCandidate) }
    var ignoreCandidate by remember { mutableStateOf(initialIgnoreCandidate) }
    var ignoreInsight by remember { mutableStateOf<AIInsightDto?>(null) }
    var ignoreNote by remember { mutableStateOf("") }

    val overview = state.overview

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            MindFlowCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "智能工作台",
                            style = MaterialTheme.typography.titleMedium,
                            color = MindFlowText,
                            fontWeight = FontWeight.SemiBold,
                        )
                        val window = overview?.window
                        Text(
                            if (window == null || window.from.isBlank()) {
                                "数据时间范围：暂无"
                            } else {
                                "数据时间范围：${window.from} ~ ${window.to}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MindFlowTextTertiary,
                        )
                    }
                    if (state.refreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MindFlowMint,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    OutlinedButton(
                        onClick = { actions.refresh() },
                        enabled = !state.refreshing && !state.loading,
                    ) { Text("刷新") }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { actions.triggerAnalysis() },
                        enabled = !state.actionBusy,
                    ) { Text("触发增量分析") }
                    OutlinedButton(
                        onClick = { actions.refreshTasks() },
                        enabled = !state.tasksLoading,
                    ) { Text("刷新任务") }
                }
                state.error?.let { error ->
                    Spacer(Modifier.height(8.dp))
                    Text("加载失败：$error", color = MindFlowRed, fontSize = 12.sp)
                }
                state.message?.let { message ->
                    Spacer(Modifier.height(8.dp))
                    Text(message, color = MindFlowMint, fontSize = 12.sp)
                }
            }
        }

        if (state.loading && overview == null) {
            item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MindFlowMint)
                        Spacer(Modifier.height(8.dp))
                        Text("正在加载智能工作台…", style = MaterialTheme.typography.bodySmall, color = MindFlowTextTertiary)
                    }
                }
            }
        }

        if (overview != null) {
            item {
                SectionTitle(
                    "今日摘要",
                    "基于最近多消息上下文生成；没有数据时为空状态，不展示示例数据。",
                )
            }
            val conversationSummaries = overview.summaries.conversations.filter { it.summary.isNotBlank() }
            val summaryInsights = overview.summaries.insights
            if (conversationSummaries.isEmpty() && summaryInsights.isEmpty()) {
                item { EmptyHint("暂无会话摘要，完成一次 AI 分析后会出现在这里") }
            }
            items(conversationSummaries, key = { "ctx-${it.id}" }) { context ->
                MindFlowCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Chip(context.conversation_title.ifBlank { context.conversation_id }, MindFlowMint)
                        Spacer(Modifier.weight(1f))
                        Text(
                            "v${context.context_version} · 待分析 ${context.pending_message_count}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MindFlowTextTertiary,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(context.summary, style = MaterialTheme.typography.bodyMedium, color = MindFlowTextSecondary)
                    if (context.summary_evidence_ids.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "证据消息：${context.summary_evidence_ids.joinToString(", ") { "#$it" }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MindFlowTextTertiary,
                        )
                    }
                }
            }
            items(summaryInsights, key = { "sum-${it.id}" }) { insight ->
                InsightCard(
                    insight = insight,
                    busy = state.actionBusy,
                    onOpen = { actions.loadInsightDetail(insight.id) },
                )
            }

            item {
                SectionTitle(
                    "任务候选 · ${overview.task_candidates.size}",
                    "采纳前不会创建正式任务；可采纳、修改、忽略并查看证据。",
                )
            }
            if (overview.task_candidates.isEmpty()) {
                item { EmptyHint("暂无待确认任务候选") }
            }
            items(overview.task_candidates, key = { "cand-${it.id}" }) { candidate ->
                CandidateCard(
                    candidate = candidate,
                    busy = state.actionBusy && state.activeActionId == candidate.id,
                    actionBusy = state.actionBusy,
                    onOpen = { actions.loadCandidateDetail(candidate.id) },
                    onAccept = { actions.acceptCandidate(candidate.id) },
                    onEdit = { editCandidate = candidate },
                    onIgnore = {
                        ignoreNote = ""
                        ignoreCandidate = candidate
                    },
                )
            }

            item {
                SectionTitle(
                    "重要信息 · ${overview.important.size}",
                    "事件、通知、决策与进展，点击可查看原始证据消息。",
                )
            }
            if (overview.important.isEmpty()) {
                item { EmptyHint("暂无重要信息") }
            }
            items(overview.important, key = { "imp-${it.id}" }) { insight ->
                InsightCard(
                    insight = insight,
                    busy = state.actionBusy,
                    onOpen = { actions.loadInsightDetail(insight.id) },
                    onConfirm = { actions.confirmInsight(insight.id) },
                    onIgnore = {
                        ignoreNote = ""
                        ignoreInsight = insight
                    },
                )
            }

            item {
                SectionTitle(
                    "风险提醒 · ${overview.risk.size}",
                    "风险与信息冲突会优先提示，但不会自动修改任务或项目。",
                )
            }
            if (overview.risk.isEmpty()) {
                item { EmptyHint("暂无风险提醒") }
            }
            items(overview.risk, key = { "risk-${it.id}" }) { insight ->
                InsightCard(
                    insight = insight,
                    busy = state.actionBusy,
                    onOpen = { actions.loadInsightDetail(insight.id) },
                    onConfirm = { actions.confirmInsight(insight.id) },
                    onIgnore = {
                        ignoreNote = ""
                        ignoreInsight = insight
                    },
                )
            }

            item {
                SectionTitle(
                    "项目动态 · ${overview.projects.size}",
                    "项目关联为 AI 建议，点击项目查看可追溯的洞察、候选与任务。",
                )
            }
            if (overview.projects.isEmpty()) {
                item { EmptyHint("暂无项目或项目动态") }
            }
            items(overview.projects, key = { "proj-${it.id}" }) { project ->
                ProjectDynamicsCard(
                    project = project,
                    onOpen = { actions.loadProjectFeed(project.id) },
                )
            }

            item {
                SectionTitle(
                    "最近分析记录",
                    "异步分析状态：等待分析 / 正在分析 / 分析成功 / 等待重试 / 分析失败。",
                )
            }
            if (overview.analysis_runs.isEmpty()) {
                item { EmptyHint("暂无分析记录") }
            }
            items(overview.analysis_runs, key = { "run-${it.id}" }) { run ->
                AnalysisRunCard(
                    run = run,
                    busy = state.actionBusy,
                    onRetry = { actions.retryAnalysisRun(run.id) },
                )
            }

            item {
                SectionTitle(
                    "已确认任务（后端）",
                    "任务候选被采纳后同步到任务模块；此处展示后端正式任务。",
                )
            }
            if (state.backendTasks.isEmpty()) {
                item {
                    EmptyHint(
                        if (state.tasksError != null) "任务加载失败：${state.tasksError}"
                        else if (state.tasksLoading) "正在加载任务…"
                        else "暂无已确认任务"
                    )
                }
            }
            items(state.backendTasks.take(20), key = { "btask-${it.id}" }) { task ->
                BackendTaskCard(task)
            }
        }
    }

    // Candidate detail / evidence
    state.selectedCandidate?.let { candidate ->
        TaskCandidateDetailDialog(
            candidate = candidate,
            busy = state.actionBusy,
            onDismiss = { actions.clearDetail() },
            onAccept = {
                actions.acceptCandidate(candidate.id)
                actions.clearDetail()
            },
            onEdit = {
                actions.clearDetail()
                editCandidate = candidate
            },
            onIgnore = {
                actions.clearDetail()
                ignoreNote = ""
                ignoreCandidate = candidate
            },
        )
    }

    // Insight detail / evidence
    state.selectedInsight?.let { insight ->
        InsightDetailDialog(
            insight = insight,
            busy = state.actionBusy,
            onDismiss = { actions.clearDetail() },
            onConfirm = {
                actions.confirmInsight(insight.id)
                actions.clearDetail()
            },
            onIgnore = {
                actions.clearDetail()
                ignoreNote = ""
                ignoreInsight = insight
            },
        )
    }

    // Project feed
    state.selectedProjectFeed?.let { feed ->
        GlassAlertDialog(
            onDismissRequest = { actions.clearProjectFeed() },
            title = { Text("项目动态 · ${feed.project.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (feed.project.description.isNotBlank()) {
                        Text(feed.project.description, style = MaterialTheme.typography.bodySmall, color = MindFlowTextSecondary)
                    }
                    if (feed.insights.isEmpty() && feed.task_candidates.isEmpty() && feed.tasks.isEmpty()) {
                        Text("该项目暂无关联的 AI 洞察、候选或任务。", color = MindFlowTextTertiary)
                    }
                    feed.insights.take(6).forEach { insight ->
                        Text(
                            "[${WorkbenchFormat.insightKindLabel(insight.kind)}] ${insight.title}",
                            color = MindFlowText,
                            fontWeight = FontWeight.Medium,
                        )
                        if (insight.content.isNotBlank()) {
                            Text(insight.content, style = MaterialTheme.typography.bodySmall, color = MindFlowTextSecondary)
                        }
                        EvidenceList(insight.evidence)
                    }
                    feed.task_candidates.take(6).forEach { candidate ->
                        Text(
                            "[${WorkbenchFormat.candidateActionLabel(candidate.action)}/${WorkbenchFormat.candidateStatusLabel(candidate.status)}] ${candidate.title}",
                            color = MindFlowText,
                        )
                        EvidenceList(candidate.evidence)
                    }
                    feed.tasks.take(6).forEach { task ->
                        Text(
                            "[任务/${WorkbenchFormat.taskStatusLabel(task.status)}] ${task.title}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MindFlowTextSecondary,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { actions.clearProjectFeed() }) { Text("关闭") }
            },
            containerColor = Color(0xFFF3FAF6),
        )
    }

    // Edit candidate dialog (save edit or accept with modifications)
    editCandidate?.let { candidate ->
        EditCandidateDialog(
            candidate = candidate,
            busy = state.actionBusy,
            onDismiss = { editCandidate = null },
            onSave = { title, description, priority, dueExpr, dueAt, assigneeType, assigneeName ->
                actions.editCandidate(
                    candidate.id,
                    title,
                    description,
                    priority,
                    dueAt,
                    dueExpr,
                    assigneeType,
                    assigneeName,
                )
                editCandidate = null
            },
            onAcceptEdited = { title, description, priority, dueExpr, dueAt, assigneeType, assigneeName ->
                actions.acceptCandidateWithEdits(
                    candidate.id,
                    title,
                    description,
                    priority,
                    dueAt,
                    dueExpr,
                    assigneeType,
                    assigneeName,
                )
                editCandidate = null
            },
        )
    }

    // Ignore candidate dialog
    ignoreCandidate?.let { candidate ->
        IgnoreDialog(
            title = "忽略任务候选",
            subtitle = candidate.title,
            note = ignoreNote,
            onNoteChange = { ignoreNote = it },
            onDismiss = { ignoreCandidate = null },
            onConfirm = {
                actions.ignoreCandidate(candidate.id, ignoreNote)
                ignoreCandidate = null
                ignoreNote = ""
            },
        )
    }

    // Ignore insight dialog
    ignoreInsight?.let { insight ->
        IgnoreDialog(
            title = "忽略该信息",
            subtitle = insight.title,
            note = ignoreNote,
            onNoteChange = { ignoreNote = it },
            onDismiss = { ignoreInsight = null },
            onConfirm = {
                actions.ignoreInsight(insight.id, ignoreNote)
                ignoreInsight = null
                ignoreNote = ""
            },
        )
    }
}

@Composable
private fun InsightCard(
    insight: AIInsightDto,
    busy: Boolean,
    onOpen: () -> Unit,
    onConfirm: (() -> Unit)? = null,
    onIgnore: (() -> Unit)? = null,
) {
    MindFlowCard(onClick = onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Chip(
                WorkbenchFormat.insightKindLabel(insight.kind),
                if (insight.kind == "risk" || insight.kind == "conflict") MindFlowAmber else MindFlowMint,
            )
            Spacer(Modifier.width(6.dp))
            Chip(
                WorkbenchFormat.confidenceLabel(insight.confidence_level),
                MindFlowTextSecondary,
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${(insight.confidence * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(insight.title, style = MaterialTheme.typography.titleMedium, color = MindFlowText)
        if (insight.content.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                insight.content,
                style = MaterialTheme.typography.bodySmall,
                color = MindFlowTextSecondary,
                maxLines = 3,
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            insight.project?.let {
                Chip(it.name, MindFlowMint)
                Spacer(Modifier.width(6.dp))
            }
            if (insight.time_expression.isNotBlank()) {
                Text(
                    insight.time_expression,
                    style = MaterialTheme.typography.labelSmall,
                    color = MindFlowTextTertiary,
                )
            }
        }
        if (onConfirm != null && onIgnore != null && insight.status == "pending" && insight.requires_confirmation) {
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onConfirm,
                    enabled = !busy,
                    colors = ButtonDefaults.buttonColors(containerColor = MindFlowMint, contentColor = Color.White),
                ) { Text("确认", fontSize = 12.sp) }
                OutlinedButton(onClick = onIgnore, enabled = !busy) { Text("忽略", fontSize = 12.sp) }
            }
        } else if (insight.status != "pending") {
            Spacer(Modifier.height(4.dp))
            Text(
                WorkbenchFormat.insightStatusLabel(insight.status),
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
            )
        }
    }
}

@Composable
private fun CandidateCard(
    candidate: TaskCandidateDto,
    busy: Boolean,
    actionBusy: Boolean,
    onOpen: () -> Unit,
    onAccept: () -> Unit,
    onEdit: () -> Unit,
    onIgnore: () -> Unit,
) {
    MindFlowCard(onClick = onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Chip(WorkbenchFormat.candidateActionLabel(candidate.action), MindFlowMint)
            Spacer(Modifier.width(6.dp))
            Chip(WorkbenchFormat.confidenceLabel(candidate.confidence_level), MindFlowTextSecondary)
            Spacer(Modifier.weight(1f))
            Text(
                "#${candidate.id} · 证据 ${candidate.evidence_count}",
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(candidate.title, style = MaterialTheme.typography.titleMedium, color = MindFlowText)
        if (candidate.description.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                candidate.description,
                style = MaterialTheme.typography.bodySmall,
                color = MindFlowTextSecondary,
                maxLines = 3,
            )
        }
        Spacer(Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                WorkbenchFormat.assigneeLabel(candidate.assignee_type, candidate.assignee_name),
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextSecondary,
            )
            Text(
                "时间：${WorkbenchFormat.dueLabel(candidate.due_expression, candidate.normalized_due_at)} · ${WorkbenchFormat.priorityLabel(candidate.priority)}",
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
            )
            candidate.project?.let {
                Text(
                    "项目：${it.name}（${if (candidate.project_status == "confirmed") "已确认" else "AI 建议"}）",
                    style = MaterialTheme.typography.labelSmall,
                    color = MindFlowTextTertiary,
                )
            }
            candidate.target_task?.let {
                Text(
                    "关联已有任务：#${it.id} ${it.title}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MindFlowTextTertiary,
                )
            }
        }
        if (candidate.status == "pending") {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = onAccept,
                    enabled = !actionBusy && !busy,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MindFlowMint, contentColor = Color.White),
                ) { Text(if (busy) "处理中…" else "采纳", fontSize = 12.sp) }
                OutlinedButton(onClick = onEdit, enabled = !actionBusy, modifier = Modifier.weight(1f)) {
                    Text("修改", fontSize = 12.sp)
                }
                OutlinedButton(onClick = onIgnore, enabled = !actionBusy, modifier = Modifier.weight(1f)) {
                    Text("忽略", fontSize = 12.sp)
                }
            }
        } else {
            Spacer(Modifier.height(4.dp))
            Text(
                WorkbenchFormat.candidateStatusLabel(candidate.status),
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
            )
        }
    }
}

@Composable
private fun ProjectDynamicsCard(
    project: WorkbenchProjectDto,
    onOpen: () -> Unit,
) {
    MindFlowCard(onClick = onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                project.name,
                style = MaterialTheme.typography.titleMedium,
                color = MindFlowText,
                modifier = Modifier.weight(1f),
            )
            Chip(if (project.status == "active") "进行中" else project.status, MindFlowMint)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "待确认洞察 ${project.pending_insights} · 任务候选 ${project.pending_task_candidates}",
            style = MaterialTheme.typography.bodySmall,
            color = MindFlowTextSecondary,
        )
        if (project.keywords.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(
                "关键词：${project.keywords.joinToString("、")}",
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
            )
        }
    }
}

@Composable
private fun AnalysisRunCard(
    run: AnalysisRunDto,
    busy: Boolean,
    onRetry: () -> Unit,
) {
    MindFlowCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Chip(WorkbenchFormat.analysisStatusLabel(run.status), if (run.status == "failed") MindFlowRed else MindFlowMint)
            Spacer(Modifier.width(6.dp))
            Text(
                "#${run.id} · ${run.conversation_id}",
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
                modifier = Modifier.weight(1f),
            )
            Text(
                "尝试 ${run.attempts}/${run.max_attempts}",
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "消息 ${run.message_count} 条 · 触发 ${run.trigger} · 版本 v${run.context_version}",
            style = MaterialTheme.typography.bodySmall,
            color = MindFlowTextSecondary,
        )
        if (run.error_code.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                "失败原因：${run.error_code} ${run.error_message}",
                style = MaterialTheme.typography.bodySmall,
                color = MindFlowRed,
            )
        }
        if (run.status == "failed") {
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = onRetry, enabled = !busy) { Text("重试") }
        }
    }
}

@Composable
private fun BackendTaskCard(task: BackendTaskDto) {
    MindFlowCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                task.title,
                style = MaterialTheme.typography.titleMedium,
                color = MindFlowText,
                modifier = Modifier.weight(1f),
            )
            Chip(WorkbenchFormat.taskStatusLabel(task.status), MindFlowMint)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "来源 ${task.source} · ${WorkbenchFormat.priorityLabel(task.priority)} · 截止 ${task.due_expression.ifBlank { task.due_at ?: "未设置" }}",
            style = MaterialTheme.typography.labelSmall,
            color = MindFlowTextTertiary,
        )
        Text(
            WorkbenchFormat.assigneeLabel(task.assignee_type, task.assignee_name),
            style = MaterialTheme.typography.labelSmall,
            color = MindFlowTextTertiary,
        )
    }
}

@Composable
private fun EvidenceList(evidence: List<EvidenceReferenceDto>) {
    if (evidence.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        evidence.forEach { ref ->
            val message = ref.message
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MindFlowSurfaceHigh, RoundedCornerShape(8.dp))
                    .padding(8.dp),
            ) {
                Text(
                    "${message.conversation_title?.ifBlank { message.conversation_id } ?: message.conversation_id ?: "会话"} · " +
                        (message.sender_name ?: "未知发送者") + " · " + (message.sent_at ?: message.received_at),
                    style = MaterialTheme.typography.labelSmall,
                    color = MindFlowTextTertiary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    message.content,
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextSecondary,
                )
                if (message.is_edited || message.is_recalled) {
                    Text(
                        listOf(
                            if (message.is_edited) "已编辑" else "",
                            if (message.is_recalled) "已撤回" else "",
                        ).filter { it.isNotBlank() }.joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MindFlowAmber,
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskCandidateDetailDialog(
    candidate: TaskCandidateDto,
    busy: Boolean,
    onDismiss: () -> Unit,
    onAccept: () -> Unit,
    onEdit: () -> Unit,
    onIgnore: () -> Unit,
) {
    GlassAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("任务候选详情") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "${WorkbenchFormat.candidateActionLabel(candidate.action)} · ${WorkbenchFormat.confidenceLabel(candidate.confidence_level)} · ${(candidate.confidence * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MindFlowTextTertiary,
                )
                Text(candidate.title, style = MaterialTheme.typography.titleMedium, color = MindFlowText)
                if (candidate.description.isNotBlank()) {
                    Text(candidate.description, style = MaterialTheme.typography.bodySmall, color = MindFlowTextSecondary)
                }
                if (candidate.reason.isNotBlank()) {
                    Text("AI 判断依据：${candidate.reason}", style = MaterialTheme.typography.bodySmall, color = MindFlowTextSecondary)
                }
                Text(
                    "负责人：${WorkbenchFormat.assigneeLabel(candidate.assignee_type, candidate.assignee_name)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextSecondary,
                )
                Text(
                    "截止：${WorkbenchFormat.dueLabel(candidate.due_expression, candidate.normalized_due_at)} · 精度 ${candidate.due_precision}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextSecondary,
                )
                candidate.project?.let {
                    Text(
                        "关联项目：${it.name}（${candidate.project_status}，置信度 ${(candidate.project_confidence * 100).toInt()}%）",
                        style = MaterialTheme.typography.bodySmall,
                        color = MindFlowTextSecondary,
                    )
                }
                candidate.target_task?.let {
                    Text(
                        "关联已有任务：#${it.id} ${it.title}（${it.status}）",
                        style = MaterialTheme.typography.bodySmall,
                        color = MindFlowTextSecondary,
                    )
                }
                Text("原始证据消息", style = MaterialTheme.typography.labelMedium, color = MindFlowTextTertiary)
                EvidenceList(candidate.evidence)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (candidate.status == "pending") {
                    Button(
                        onClick = onAccept,
                        enabled = !busy,
                        colors = ButtonDefaults.buttonColors(containerColor = MindFlowMint, contentColor = Color.White),
                    ) { Text("采纳") }
                    OutlinedButton(onClick = onEdit, enabled = !busy) { Text("修改") }
                    OutlinedButton(onClick = onIgnore, enabled = !busy) { Text("忽略") }
                }
                TextButton(onClick = onDismiss) { Text("关闭") }
            }
        },
        containerColor = Color(0xFFF3FAF6),
    )
}

@Composable
private fun InsightDetailDialog(
    insight: AIInsightDto,
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onIgnore: () -> Unit,
) {
    GlassAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("AI 信息详情") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "${WorkbenchFormat.insightKindLabel(insight.kind)} · ${WorkbenchFormat.confidenceLabel(insight.confidence_level)} · ${(insight.confidence * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MindFlowTextTertiary,
                )
                Text(insight.title, style = MaterialTheme.typography.titleMedium, color = MindFlowText)
                if (insight.content.isNotBlank()) {
                    Text(insight.content, style = MaterialTheme.typography.bodySmall, color = MindFlowTextSecondary)
                }
                if (insight.reason.isNotBlank()) {
                    Text("判断依据：${insight.reason}", style = MaterialTheme.typography.bodySmall, color = MindFlowTextSecondary)
                }
                if (insight.severity.isNotBlank()) {
                    Text("严重程度：${insight.severity}", style = MaterialTheme.typography.bodySmall, color = MindFlowAmber)
                }
                if (insight.kind == "conflict") {
                    Text("该结论存在信息冲突，请对照原始消息确认。", style = MaterialTheme.typography.bodySmall, color = MindFlowAmber)
                }
                insight.project?.let {
                    Text("关联项目：${it.name}（${insight.project_status}）", style = MaterialTheme.typography.bodySmall, color = MindFlowTextSecondary)
                }
                Text("原始证据消息", style = MaterialTheme.typography.labelMedium, color = MindFlowTextTertiary)
                EvidenceList(insight.evidence)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (insight.status == "pending" && insight.requires_confirmation) {
                    Button(
                        onClick = onConfirm,
                        enabled = !busy,
                        colors = ButtonDefaults.buttonColors(containerColor = MindFlowMint, contentColor = Color.White),
                    ) { Text("确认") }
                    OutlinedButton(onClick = onIgnore, enabled = !busy) { Text("忽略") }
                }
                TextButton(onClick = onDismiss) { Text("关闭") }
            }
        },
        containerColor = Color(0xFFF3FAF6),
    )
}

@Composable
fun EditCandidateForm(
    candidate: TaskCandidateDto,
    busy: Boolean = false,
    onSave: (String, String, String, String, String?, String, String?) -> Unit,
    onAcceptEdited: (String, String, String, String, String?, String, String?) -> Unit,
    onCancel: () -> Unit,
) {
    var title by remember(candidate.id) { mutableStateOf(candidate.title) }
    var description by remember(candidate.id) { mutableStateOf(candidate.description) }
    var priority by remember(candidate.id) { mutableStateOf(candidate.priority) }
    var dueExpression by remember(candidate.id) { mutableStateOf(candidate.due_expression) }
    var dueAt by remember(candidate.id) { mutableStateOf(candidate.normalized_due_at.orEmpty()) }
    var assigneeType by remember(candidate.id) { mutableStateOf(candidate.assignee_type) }
    var assigneeName by remember(candidate.id) { mutableStateOf(candidate.assignee_name.orEmpty()) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("标题") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = glassTextFieldColors(),
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("描述") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
            colors = glassTextFieldColors(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("low", "medium", "high").forEach { item ->
                FilterChip(
                    selected = priority == item,
                    onClick = { priority = item },
                    label = { Text(WorkbenchFormat.priorityLabel(item)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MindFlowMint.copy(alpha = 0.16f),
                        selectedLabelColor = MindFlowMint,
                    ),
                )
            }
        }
        OutlinedTextField(
            value = dueExpression,
            onValueChange = { dueExpression = it },
            label = { Text("截止时间表达（原文）") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = glassTextFieldColors(),
        )
        OutlinedTextField(
            value = dueAt,
            onValueChange = { dueAt = it },
            label = { Text("规范化截止时间（ISO 8601，可留空）") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = glassTextFieldColors(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                "current_user" to "我",
                "other" to "他人",
                "unassigned" to "未明确",
            ).forEach { (type, label) ->
                FilterChip(
                    selected = assigneeType == type,
                    onClick = { assigneeType = type },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MindFlowMint.copy(alpha = 0.16f),
                        selectedLabelColor = MindFlowMint,
                    ),
                )
            }
        }
        if (assigneeType == "other") {
            OutlinedTextField(
                value = assigneeName,
                onValueChange = { assigneeName = it },
                label = { Text("负责人姓名") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = glassTextFieldColors(),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TextButton(onClick = onCancel, enabled = !busy) { Text("取消") }
            OutlinedButton(
                onClick = {
                    onSave(
                        title, description, priority, dueExpression,
                        dueAt.ifBlank { null }, assigneeType,
                        assigneeName.ifBlank { null },
                    )
                },
                enabled = !busy && title.isNotBlank(),
            ) { Text("仅保存") }
            Button(
                onClick = {
                    onAcceptEdited(
                        title, description, priority, dueExpression,
                        dueAt.ifBlank { null }, assigneeType,
                        assigneeName.ifBlank { null },
                    )
                },
                enabled = !busy && title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MindFlowMint, contentColor = Color.White),
            ) { Text("修改并采纳") }
        }
    }
}

@Composable
private fun EditCandidateDialog(
    candidate: TaskCandidateDto,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String?, String, String?) -> Unit,
    onAcceptEdited: (String, String, String, String, String?, String, String?) -> Unit,
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = { if (!busy) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("修改任务候选", style = MaterialTheme.typography.titleMedium, color = MindFlowText)
            EditCandidateForm(
                candidate = candidate,
                busy = busy,
                onSave = onSave,
                onAcceptEdited = onAcceptEdited,
                onCancel = onDismiss,
            )
        }
    }
}

@Composable
fun IgnoreForm(
    title: String,
    subtitle: String,
    note: String,
    onNoteChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MindFlowText)
        Text(
            "忽略后会记录反馈，并抑制相同内容的重复推荐。",
            style = MaterialTheme.typography.labelSmall,
            color = MindFlowTextTertiary,
        )
        OutlinedTextField(
            value = note,
            onValueChange = onNoteChange,
            label = { Text("原因（可选）") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
            colors = glassTextFieldColors(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onDismiss) { Text("取消") }
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MindFlowAmber, contentColor = Color.White),
            ) { Text("确认忽略") }
        }
    }
}

@Composable
private fun IgnoreDialog(
    title: String,
    subtitle: String,
    note: String,
    onNoteChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MindFlowText)
            IgnoreForm(
                title = title,
                subtitle = subtitle,
                note = note,
                onNoteChange = onNoteChange,
                onDismiss = onDismiss,
                onConfirm = onConfirm,
            )
        }
    }
}
