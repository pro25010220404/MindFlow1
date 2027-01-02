package com.mindflow.app.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindflow.app.data.model.EventItem
import com.mindflow.app.data.model.MemoryItem
import com.mindflow.app.ui.MindFlowViewModel
import com.mindflow.app.ui.components.Chip
import com.mindflow.app.ui.components.EmptyHint
import com.mindflow.app.ui.components.GlassAlertDialog
import com.mindflow.app.ui.components.GlassOutlinedButton
import com.mindflow.app.ui.components.rememberGlassMessage
import com.mindflow.app.ui.components.MindFlowCard
import com.mindflow.app.ui.components.MintFilterChip
import com.mindflow.app.ui.components.ProjectEditorSheet
import com.mindflow.app.ui.components.TaskListItem
import com.mindflow.app.ui.components.repoBranchWebUrl
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowRed
import com.mindflow.app.ui.theme.MindFlowSurface
import com.mindflow.app.ui.theme.MindFlowSurfaceHigh
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextSecondary
import com.mindflow.app.ui.theme.MindFlowTextTertiary
import com.mindflow.app.util.timeAgo

private enum class ProjectTab(val label: String) {
    ALL("全部"),
    MESSAGES("消息"),
    TASKS("待办"),
    MEMORIES("记忆"),
}

@Composable
fun ProjectDetailScreen(
    projectId: String,
    viewModel: MindFlowViewModel,
    onOpenTask: (String) -> Unit,
    onDeleted: () -> Unit = {},
) {
    val context = LocalContext.current
    val showGlassMessage = rememberGlassMessage()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()

    val project = projects.firstOrNull { it.id == projectId }
    var tab by remember { mutableStateOf(ProjectTab.ALL) }
    var showEdit by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (project == null) {
        Box(Modifier.fillMaxWidth().padding(24.dp)) {
            EmptyHint("项目不存在或已删除")
        }
        return
    }

    val projectEvents = events.filter { it.project == project.name }.sortedByDescending { it.receivedAt }
    val projectTasks = tasks.filter { it.project == project.name }
    val projectMemories = memories.filter { it.project == project.name }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            MindFlowCard(contentPadding = 20.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .background(
                                if (project.active) MindFlowMint else MindFlowSurfaceHigh,
                                RoundedCornerShape(15.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            project.name.take(1),
                            color = if (project.active) Color.White else MindFlowTextSecondary,
                            fontSize = 22.sp,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            project.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MindFlowText,
                        )
                        val displayLinks = project.links
                        if (displayLinks.isEmpty()) {
                            Text(
                                "未关联 Git 仓库",
                                fontSize = 12.sp,
                                color = MindFlowTextTertiary,
                            )
                        } else {
                            displayLinks.forEach { link ->
                                Column(
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .clickable {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(
                                                        Intent.ACTION_VIEW,
                                                        Uri.parse(repoBranchWebUrl(link.repo, link.branch)),
                                                    ),
                                                )
                                            }
                                        },
                                ) {
                                    Text(
                                        link.repo,
                                        fontSize = 12.sp,
                                        color = MindFlowMint,
                                        fontFamily = FontFamily.Monospace,
                                        maxLines = 1,
                                    )
                                    if (link.branch.isNotBlank()) {
                                        Text(
                                            "分支 ${link.branch}",
                                            fontSize = 11.sp,
                                            color = MindFlowTextTertiary,
                                            fontFamily = FontFamily.Monospace,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Chip(
                        if (project.active) "进行中" else "暂停",
                        if (project.active) MindFlowMint else MindFlowTextSecondary,
                    )
                }
                if (project.keywords.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        project.keywords.take(5).forEach { keyword ->
                            Chip(keyword, MindFlowTextSecondary)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "${projectEvents.size} 条消息 · ${projectTasks.size} 个待办 · ${projectMemories.size} 条记忆",
                    fontSize = 12.sp,
                    color = MindFlowTextTertiary,
                )
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassOutlinedButton(onClick = { showEdit = true }) {
                        Text("编辑项目", fontSize = 13.sp)
                    }
                    Spacer(Modifier.width(4.dp))
                    TextButton(onClick = { showDeleteConfirm = true }) {
                        Text("删除", color = MindFlowRed, fontSize = 13.sp)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ProjectTab.entries.forEach { item ->
                    val count = when (item) {
                        ProjectTab.ALL -> projectEvents.size + projectTasks.size + projectMemories.size
                        ProjectTab.MESSAGES -> projectEvents.size
                        ProjectTab.TASKS -> projectTasks.size
                        ProjectTab.MEMORIES -> projectMemories.size
                    }
                    MintFilterChip(
                        text = "${item.label} $count",
                        selected = tab == item,
                        onClick = { tab = item },
                    )
                }
            }
        }

        val showMessages = tab == ProjectTab.ALL || tab == ProjectTab.MESSAGES
        val showTasks = tab == ProjectTab.ALL || tab == ProjectTab.TASKS
        val showMemories = tab == ProjectTab.ALL || tab == ProjectTab.MEMORIES

        if (showMessages) {
            if (projectEvents.isNotEmpty() && tab == ProjectTab.ALL) {
                item { SectionLabel("消息") }
            }
            if (projectEvents.isEmpty() && tab == ProjectTab.MESSAGES) {
                item { EmptyHint("这个项目还没有关联消息") }
            }
            items(projectEvents.take(if (tab == ProjectTab.ALL) 3 else 50), key = { "event-${it.id}" }) { event ->
                ProjectMessageCard(event)
            }
        }

        if (showTasks) {
            if (projectTasks.isNotEmpty() && tab == ProjectTab.ALL) {
                item { SectionLabel("待办") }
            }
            if (projectTasks.isEmpty() && tab == ProjectTab.TASKS) {
                item { EmptyHint("这个项目还没有关联待办") }
            }
            items(projectTasks.take(if (tab == ProjectTab.ALL) 3 else 50), key = { "task-${it.id}" }) { task ->
                TaskListItem(task = task, onClick = { onOpenTask(task.id) })
            }
        }

        if (showMemories) {
            if (projectMemories.isNotEmpty() && tab == ProjectTab.ALL) {
                item { SectionLabel("记忆") }
            }
            if (projectMemories.isEmpty() && tab == ProjectTab.MEMORIES) {
                item { EmptyHint("这个项目还没有关联记忆") }
            }
            items(projectMemories.take(if (tab == ProjectTab.ALL) 3 else 50), key = { "memory-${it.id}" }) { memory ->
                ProjectMemoryCard(memory)
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }

    if (showEdit) {
        ProjectEditorSheet(
            existing = project,
            onDismiss = { showEdit = false },
            onSave = { name, repoLinks, keywords, active ->
                viewModel.updateProject(
                    project.copy(
                        name = name,
                        repo = repoLinks.firstOrNull()?.repo.orEmpty(),
                        repos = repoLinks.map { it.repo },
                        branch = repoLinks.firstOrNull()?.branch.orEmpty(),
                        repoLinks = repoLinks,
                        keywords = keywords,
                        active = active,
                        stack = keywords.take(3),
                    ),
                )
                showGlassMessage("项目已更新")
            },
        )
    }

    if (showDeleteConfirm) {
        GlassAlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("删除项目") },
            text = { Text("删除后该项目会从项目列表中移除，关联的会话绑定也会解除；已生成的消息和待办不会删除。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteProject(project.id)
                        showDeleteConfirm = false
                        showGlassMessage("项目已删除")
                        onDeleted()
                    },
                ) { Text("确认删除", color = MindFlowRed) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("取消", color = MindFlowTextTertiary)
                }
            },
            containerColor = Color(0xFFF3FAF6),
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MindFlowText,
        modifier = Modifier.padding(top = 4.dp, start = 2.dp),
    )
}

@Composable
private fun ProjectMessageCard(event: EventItem) {
    MindFlowCard(contentPadding = 16.dp) {
        Text(
            event.title,
            style = MaterialTheme.typography.titleMedium,
            color = MindFlowText,
            maxLines = 2,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            event.summary,
            style = MaterialTheme.typography.bodySmall,
            color = MindFlowTextTertiary,
            maxLines = 2,
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                event.source.label,
                fontSize = 12.sp,
                color = MindFlowTextTertiary,
                modifier = Modifier.weight(1f),
            )
            Text(
                timeAgo(event.receivedAt),
                fontSize = 12.sp,
                color = MindFlowTextTertiary,
            )
        }
    }
}

@Composable
private fun ProjectMemoryCard(memory: MemoryItem) {
    MindFlowCard(contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Chip(memory.kind.label, MindFlowMint)
            Spacer(Modifier.weight(1f))
            Text(
                timeAgo(memory.createdAt),
                fontSize = 12.sp,
                color = MindFlowTextTertiary,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            memory.content,
            style = MaterialTheme.typography.bodyMedium,
            color = MindFlowText,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "来源：${memory.source}",
            fontSize = 12.sp,
            color = MindFlowTextTertiary,
        )
    }
}
