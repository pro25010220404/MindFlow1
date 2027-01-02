package com.mindflow.app.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindflow.app.data.model.Priority
import com.mindflow.app.data.model.Project
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowSurfaceHigh
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextSecondary
import com.mindflow.app.ui.theme.MindFlowTextTertiary
import java.time.LocalDateTime
import java.time.ZoneId

private enum class DuePreset(val label: String) {
    NONE("不设截止"),
    TODAY("今天"),
    TOMORROW("明天"),
    THREE_DAYS("3 天后"),
    WEEK("一周后"),
}

/**
 * 新建待办底部抽屉：与新建项目弹窗同一套视觉。
 * 支持标题、描述、所属项目（带出仓库）、优先级和快速截止时间。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorSheet(
    projects: List<Project>,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        description: String,
        project: Project?,
        priority: Priority,
        dueAt: String?,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedProjectId by remember(projects) {
        mutableStateOf(projects.firstOrNull { it.active }?.id ?: projects.firstOrNull()?.id)
    }
    var priority by remember { mutableStateOf(Priority.P2) }
    var duePreset by remember { mutableStateOf(DuePreset.NONE) }

    val selectedProject = projects.firstOrNull { it.id == selectedProjectId }
    val canSave = title.isNotBlank()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF3FAF6),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 22.dp)
                .navigationBarsPadding()
                .padding(bottom = 18.dp),
        ) {
            // 顶部标题
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(MindFlowMint, Color(0xFF2BB8A6)),
                            ),
                            RoundedCornerShape(15.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Outlined.Assignment,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(23.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "新建待办",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindFlowText,
                    )
                    Text(
                        "补充目标和项目，创建后可查看执行计划",
                        fontSize = 12.sp,
                        color = MindFlowTextTertiary,
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Label("待办标题")
            Spacer(Modifier.height(6.dp))
            MintTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = "例如：补充退款接口的兼容性测试",
                // v11: 单行标题回车收键盘，多行描述保留换行
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            )

            Spacer(Modifier.height(16.dp))

            Label("详细说明（可选）")
            Spacer(Modifier.height(6.dp))
            MintTextField(
                value = description,
                onValueChange = { description = it },
                placeholder = "补充背景、验收标准或相关上下文",
                singleLine = false,
                minLines = 3,
            )

            Spacer(Modifier.height(16.dp))

            Label("所属项目")
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SelectablePill(
                    label = "不关联",
                    selected = selectedProjectId == null,
                    onClick = { selectedProjectId = null },
                )
                projects.forEach { project ->
                    SelectablePill(
                        label = project.name,
                        selected = selectedProjectId == project.id,
                        onClick = { selectedProjectId = project.id },
                    )
                }
            }
            val reposHint = selectedProject?.links.orEmpty()
            if (reposHint.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "关联仓库：" + reposHint.joinToString("、") { link ->
                        if (link.branch.isBlank()) link.repo else "${link.repo} @ ${link.branch}"
                    },
                    fontSize = 11.sp,
                    color = MindFlowTextTertiary,
                    maxLines = 2,
                )
            }

            Spacer(Modifier.height(16.dp))

            Label("优先级")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Priority.entries.forEach { item ->
                    SelectablePill(
                        label = item.label,
                        selected = priority == item,
                        onClick = { priority = item },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Label("截止时间")
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DuePreset.entries.forEach { option ->
                    SelectablePill(
                        label = option.label,
                        selected = duePreset == option,
                        onClick = { duePreset = option },
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.height(50.dp),
                ) {
                    Text("取消", color = MindFlowTextTertiary, fontSize = 14.sp)
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (!canSave) return@Button
                        onSave(
                            title.trim(),
                            description.trim(),
                            selectedProject,
                            priority,
                            dueIso(duePreset),
                        )
                        onDismiss()
                    },
                    enabled = canSave,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MindFlowMint,
                        contentColor = Color.White,
                        disabledContainerColor = MindFlowMint.copy(alpha = 0.35f),
                        disabledContentColor = Color.White.copy(alpha = 0.75f),
                    ),
                ) {
                    Text(
                        "创建待办",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun Label(text: String) {
    Text(
        text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = MindFlowTextSecondary,
    )
}

@Composable
private fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) MindFlowMint else MindFlowSurfaceHigh.copy(alpha = 0.65f),
                RoundedCornerShape(50),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) Color.White else MindFlowTextSecondary,
            maxLines = 1,
        )
    }
}

private fun dueIso(option: DuePreset): String? {
    val now = LocalDateTime.now()
    val date = when (option) {
        DuePreset.NONE -> return null
        DuePreset.TODAY -> now.toLocalDate()
        DuePreset.TOMORROW -> now.toLocalDate().plusDays(1)
        DuePreset.THREE_DAYS -> now.toLocalDate().plusDays(3)
        DuePreset.WEEK -> now.toLocalDate().plusDays(7)
    }
    var target = date.atTime(18, 0)
    if (target.isBefore(now)) target = now.plusHours(1)
    return target.atZone(ZoneId.systemDefault()).toInstant().toString()
}
