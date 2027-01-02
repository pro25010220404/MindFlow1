package com.mindflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindflow.app.data.model.Project
import com.mindflow.app.ui.MindFlowViewModel
import com.mindflow.app.ui.components.Chip
import com.mindflow.app.ui.components.EmptyHint
import com.mindflow.app.ui.components.MindFlowCard
import com.mindflow.app.ui.components.rememberGlassMessage
import com.mindflow.app.ui.components.ProjectEditorSheet
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowSurfaceHigh
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextSecondary
import com.mindflow.app.ui.theme.MindFlowTextTertiary

@Composable
fun ProjectsScreen(
    viewModel: MindFlowViewModel,
    onOpenProject: (String) -> Unit,
) {
    val showGlassMessage = rememberGlassMessage()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()

    var showCreate by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    // v9: 与任务/审批大标题同档
                    Text("项目", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MindFlowText)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "共 ${projects.size} 个项目 · ${tasks.count { it.status == com.mindflow.app.data.model.TaskStatus.WAITING_CONFIRMATION }} 个方案等你批准",
                        fontSize = 13.sp,
                        color = MindFlowTextSecondary,
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MindFlowMint, RoundedCornerShape(50))
                        .clickable { showCreate = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Outlined.Add,
                        contentDescription = "新建项目",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        "新建",
                        color = Color.White,
                        fontSize = 13.sp, // v9: 与任务页新建按钮同档
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }

        if (projects.isEmpty()) {
            item {
                EmptyHint(
                    "还没有项目，建一个后任务和记忆会按项目归拢",
                    actionLabel = "新建项目",
                    onAction = { showCreate = true },
                )
            }
        } else {
            items(projects, key = { it.id }) { project ->
                ProjectCard(
                    project = project,
                    messageCount = events.count { it.project == project.name },
                    taskCount = tasks.count { it.project == project.name },
                    // v9: 本项目待拍板数——开发者先看哪个项目等自己，而不是消息条数
                    waitingCount = tasks.count {
                        it.project == project.name &&
                            (it.status == com.mindflow.app.data.model.TaskStatus.WAITING_CONFIRMATION ||
                                it.status == com.mindflow.app.data.model.TaskStatus.WAITING_REVIEW)
                    },
                    memoryCount = memories.count { it.project == project.name },
                    onClick = { onOpenProject(project.id) },
                )
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }

    if (showCreate) {
        ProjectEditorSheet(
            existing = null,
            onDismiss = { showCreate = false },
            onSave = { name, repoLinks, keywords, active ->
                viewModel.createProject(name, repoLinks, keywords, active)
                showGlassMessage("项目已创建")
            },
        )
    }
}

@Composable
private fun ProjectCard(
    project: Project,
    messageCount: Int,
    taskCount: Int,
    waitingCount: Int,
    memoryCount: Int,
    onClick: () -> Unit,
) {
    MindFlowCard(onClick = onClick, contentPadding = 16.dp) { // v9: 全站卡片内边距统一
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(46.dp)
                    .background(
                        if (project.active) MindFlowMint else MindFlowSurfaceHigh,
                        RoundedCornerShape(14.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    project.name.take(1),
                    color = if (project.active) Color.White else MindFlowTextSecondary,
                    fontSize = 20.sp,
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    project.name,
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                    color = MindFlowText,
                )
                val displayLinks = project.links
                val firstLink = displayLinks.firstOrNull()
                val branchSuffix = firstLink?.branch?.takeIf { it.isNotBlank() }?.let { " @ $it" }.orEmpty()
                Text(
                    when {
                        firstLink == null -> "未关联 Git 仓库"
                        displayLinks.size > 1 -> "${firstLink.repo}$branchSuffix +${displayLinks.size - 1} 个仓库"
                        else -> "${firstLink.repo}$branchSuffix"
                    },
                    fontSize = 12.sp,
                    color = MindFlowTextTertiary,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                )
            }
            Chip(
                if (project.active) "进行中" else "暂停",
                if (project.active) MindFlowMint else MindFlowTextSecondary,
            )
        }
        if (project.keywords.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            // v9: 关键词用 FlowRow 换行，窄屏长词不再横向溢出
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                project.keywords.take(3).forEach { keyword ->
                    Chip(keyword, MindFlowTextSecondary)
                }
                if (project.keywords.size > 3) {
                    Chip("+${project.keywords.size - 3}", MindFlowTextTertiary)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            buildString {
                if (waitingCount > 0) append("$waitingCount 个等你拍板 · ")
                append("$taskCount 个任务 · $messageCount 条消息 · $memoryCount 条记忆")
            },
            fontSize = 12.sp,
            // v9: 有待拍板时整行升为薄荷强调，一眼定位要处理的项目
            color = if (waitingCount > 0) MindFlowMint else MindFlowTextTertiary,
            fontWeight = if (waitingCount > 0) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

