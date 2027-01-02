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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.ForkRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.mindflow.app.data.model.Project
import com.mindflow.app.data.model.RepoLink
import com.mindflow.app.ui.theme.MindFlowLine
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowRed
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextSecondary
import com.mindflow.app.ui.theme.MindFlowTextTertiary

/**
 * 新建/编辑项目底部弹窗：白色圆角抽屉 + 薄荷标题徽标，
 * 支持项目名、多个 Git 仓库、关键词实时预览和项目状态。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectEditorSheet(
    existing: Project?,
    onDismiss: () -> Unit,
    onSave: (name: String, repoLinks: List<RepoLink>, keywords: List<String>, active: Boolean) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(existing?.id) { mutableStateOf(existing?.name.orEmpty()) }
    var keywordsText by remember(existing?.id) {
        mutableStateOf(existing?.keywords?.joinToString("，").orEmpty())
    }
    var repoLinks by remember(existing?.id) {
        mutableStateOf(existing?.links?.ifEmpty { listOf(RepoLink("", "")) } ?: listOf(RepoLink("", "")))
    }
    var active by remember(existing?.id) { mutableStateOf(existing?.active ?: true) }

    val parsedKeywords = remember(keywordsText) {
        keywordsText
            .split(',', '，', ' ', '\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
    }
    val invalidRepos = repoLinks.filter { it.repo.isNotBlank() && !isValidRepo(it.repo) }
    val invalidBranches = repoLinks.filter { it.branch.isNotBlank() && !isValidBranch(it.branch) }
    val canSave = name.isNotBlank() && invalidRepos.isEmpty() && invalidBranches.isEmpty()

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
                        Icons.Outlined.Folder,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(23.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (existing == null) "新建项目" else "编辑项目",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindFlowText,
                    )
                    Text(
                        "项目可关联多个群聊和 Git 仓库",
                        fontSize = 12.sp,
                        color = MindFlowTextTertiary,
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            FieldLabel("项目名称")
            Spacer(Modifier.height(6.dp))
            MintTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = "例如：Aurora 支付平台",
                // v11: 单行标题回车收键盘，多行描述保留换行
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            )

            Spacer(Modifier.height(16.dp))

            FieldLabel("关键词 / 别名")
            Spacer(Modifier.height(6.dp))
            MintTextField(
                value = keywordsText,
                onValueChange = { keywordsText = it },
                placeholder = "用逗号分隔，如：Aurora，支付，退款",
            )
            if (parsedKeywords.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    parsedKeywords.take(8).forEach { keyword ->
                        Chip(keyword, MindFlowMint)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            FieldLabel("Git 仓库与分支")
            Spacer(Modifier.height(2.dp))
            Text(
                "每个仓库可绑定自己的工作分支，改代码时在分支上进行，再合并到主分支",
                fontSize = 11.sp,
                color = MindFlowTextTertiary,
            )
            Spacer(Modifier.height(8.dp))
            repoLinks.forEachIndexed { index, link ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MintTextField(
                            value = link.repo,
                            onValueChange = { updated ->
                                repoLinks = repoLinks.mapIndexed { i, old ->
                                    if (i == index) old.copy(repo = updated) else old
                                }
                            },
                            placeholder = if (index == 0) "仓库：lin/aurora-pay" else "更多仓库地址",
                            modifier = Modifier.weight(1f),
                            leading = {
                                Icon(
                                    Icons.Outlined.ForkRight,
                                    contentDescription = null,
                                    tint = MindFlowTextTertiary,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                        )
                        if (repoLinks.size > 1) {
                            IconButton(
                                onClick = { repoLinks = repoLinks.filterIndexed { i, _ -> i != index } },
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(
                                    Icons.Outlined.Close,
                                    contentDescription = "移除仓库",
                                    tint = MindFlowTextTertiary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    MintTextField(
                        value = link.branch,
                        onValueChange = { updated ->
                            repoLinks = repoLinks.mapIndexed { i, old ->
                                if (i == index) old.copy(branch = updated) else old
                            }
                        },
                        placeholder = "分支：feat/refund-partial（留空为默认分支）",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            if (invalidRepos.isNotEmpty()) {
                Text(
                    "仓库格式不正确，请填写 owner/repo 或 https:// 开头的地址",
                    fontSize = 11.sp,
                    color = MindFlowRed,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            if (invalidBranches.isNotEmpty()) {
                Text(
                    "分支名只能包含字母、数字、. _ - /",
                    fontSize = 11.sp,
                    color = MindFlowRed,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(MindFlowMint.copy(alpha = 0.10f), RoundedCornerShape(50))
                    .clickable { repoLinks = repoLinks + RepoLink("", "") }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Outlined.Add,
                    contentDescription = null,
                    tint = MindFlowMint,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    "添加仓库",
                    color = MindFlowMint,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF3F6F5), RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "项目进行中",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MindFlowText,
                    )
                    Text(
                        "暂停后仍保留项目和关联关系",
                        fontSize = 11.sp,
                        color = MindFlowTextTertiary,
                    )
                }
                MintSwitch(checked = active, onCheckedChange = { active = it })
            }

            Spacer(Modifier.height(20.dp))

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
                            name.trim(),
                            repoLinks
                                .map { RepoLink(it.repo.trim(), it.branch.trim()) }
                                .filter { it.repo.isNotEmpty() }
                                .distinctBy { it.repo },
                            parsedKeywords,
                            active,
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
                        if (existing == null) "创建项目" else "保存修改",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = MindFlowTextSecondary,
    )
}

fun isValidRepo(value: String): Boolean {
    val trimmed = value.trim().removeSuffix(".git")
    if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
        return Regex("^https?://[^\\s/]+/[^\\s/]+/.+$").matches(trimmed)
    }
    return Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$").matches(trimmed)
}

fun isValidBranch(value: String): Boolean =
    Regex("^[A-Za-z0-9._/-]+$").matches(value.trim())

fun repoWebUrl(value: String): String {
    val trimmed = value.trim().removeSuffix(".git")
    return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
        trimmed
    } else {
        "https://github.com/$trimmed"
    }
}

fun repoBranchWebUrl(repo: String, branch: String): String {
    val base = repoWebUrl(repo)
    val branchName = branch.trim()
    if (branchName.isEmpty()) return base
    return if (base.contains("github.com")) "$base/tree/$branchName" else base
}
