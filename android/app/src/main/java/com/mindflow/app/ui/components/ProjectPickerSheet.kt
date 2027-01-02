package com.mindflow.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindflow.app.data.model.Project
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowSurface
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextSecondary
import com.mindflow.app.ui.theme.MindFlowTextTertiary

/**
 * 会话关联项目选择器：可多选项目，并用星标指定一个主项目。
 * 供「钉钉消息采集」会话卡片使用，风格与全局玻璃卡片/薄荷主色一致。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectPickerSheet(
    title: String,
    projects: List<Project>,
    initialProjectIds: List<String>,
    initialPrimaryId: String?,
    onDismiss: () -> Unit,
    onSave: (projectIds: List<String>, primaryProjectId: String?) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedIds by remember { mutableStateOf(initialProjectIds.filter { id -> projects.any { it.id == id } }) }
    var primaryId by remember {
        mutableStateOf(initialPrimaryId?.takeIf { it in selectedIds } ?: selectedIds.firstOrNull())
    }
    var query by remember { mutableStateOf("") }

    val filtered = projects.filter { project ->
        query.isBlank() ||
            project.name.contains(query, ignoreCase = true) ||
            project.repo.contains(query, ignoreCase = true) ||
            project.keywords.any { it.contains(query, ignoreCase = true) }
    }

    fun toggle(id: String) {
        selectedIds = if (id in selectedIds) {
            val next = selectedIds.filterNot { it == id }
            if (primaryId == id) primaryId = next.firstOrNull()
            next
        } else {
            val next = selectedIds + id
            if (primaryId == null) primaryId = id
            next
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF3FAF6),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MindFlowText,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                "可同时关联多个项目，点击星标设为主项目",
                fontSize = 12.sp,
                color = MindFlowTextTertiary,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("搜索项目、仓库或关键词", color = MindFlowTextTertiary, fontSize = 12.sp) },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = MindFlowTextTertiary)
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = glassTextFieldColors(),
            )

            if (projects.isEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(
                    "还没有项目，请先到「项目管理」新建一个项目",
                    fontSize = 13.sp,
                    color = MindFlowTextTertiary,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            }

            if (filtered.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filtered, key = { it.id }) { project ->
                        val checked = project.id in selectedIds
                        val isPrimary = checked && project.id == primaryId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (checked) MindFlowMint.copy(alpha = 0.10f)
                                    else MindFlowSurface.copy(alpha = 0.7f),
                                )
                                .clickable { toggle(project.id) }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = null,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = MindFlowMint,
                                    uncheckedColor = MindFlowTextTertiary,
                                    checkmarkColor = Color.White,
                                ),
                            )
                            Spacer(Modifier.width(4.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    project.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MindFlowText,
                                    maxLines = 1,
                                )
                                val detail = when {
                                    project.repo.isNotBlank() -> project.repo
                                    project.keywords.isNotEmpty() -> project.keywords.joinToString(" · ")
                                    else -> "未填写仓库"
                                }
                                Text(
                                    detail,
                                    fontSize = 12.sp,
                                    color = MindFlowTextTertiary,
                                    maxLines = 1,
                                )
                            }
                            if (checked) {
                                IconButton(
                                    onClick = { primaryId = project.id },
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Icon(
                                        if (isPrimary) Icons.Outlined.Star else Icons.Outlined.StarBorder,
                                        contentDescription = if (isPrimary) "主项目" else "设为主项目",
                                        tint = if (isPrimary) MindFlowMint else MindFlowTextTertiary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            } else {
                                Spacer(Modifier.size(40.dp))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "已选 ${selectedIds.size} 个项目",
                    fontSize = 13.sp,
                    color = MindFlowTextSecondary,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onDismiss) {
                    Text("取消", color = MindFlowTextTertiary, fontSize = 13.sp)
                }
                Spacer(Modifier.width(4.dp))
                Button(
                    onClick = {
                        onSave(
                            selectedIds,
                            primaryId?.takeIf { it in selectedIds } ?: selectedIds.firstOrNull(),
                        )
                        onDismiss()
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.height(40.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MindFlowMint,
                        contentColor = Color.White,
                    ),
                ) {
                    Text("保存", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
