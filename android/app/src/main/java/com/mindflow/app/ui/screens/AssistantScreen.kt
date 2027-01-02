package com.mindflow.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindflow.app.R
import com.mindflow.app.data.model.ChatMessage
import com.mindflow.app.data.model.EventStatus
import com.mindflow.app.data.model.MemoryStatus
import com.mindflow.app.data.model.SessionState
import com.mindflow.app.data.model.TaskStatus
import com.mindflow.app.ui.MindFlowViewModel
import com.mindflow.app.ui.Routes
import com.mindflow.app.ui.components.FriendlyErrorBar
import com.mindflow.app.ui.components.OrbAvatar
import com.mindflow.app.ui.components.AmbientBackground
import com.mindflow.app.ui.components.SourceChip
import com.mindflow.app.ui.components.StatusChip
import com.mindflow.app.ui.theme.GlassBorder
import com.mindflow.app.ui.theme.GlassFill
import com.mindflow.app.ui.theme.MindFlowGreen
import com.mindflow.app.ui.theme.MindFlowInk
import com.mindflow.app.ui.theme.MindFlowLineSoft
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowRed
import com.mindflow.app.ui.theme.MindFlowSurface
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextSecondary
import com.mindflow.app.ui.theme.MindFlowTextTertiary
import com.mindflow.app.util.timeAgo
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.vibrancy

/**
 * AI 对话页。消息经后端 /api/v1/ai/conversations/{id}/messages/ 收发，
 * 客户端不直接调用模型，也不持有模型密钥。
 */
@Composable
fun AssistantScreen(
    viewModel: MindFlowViewModel,
    onOpenTask: (String) -> Unit,
    onNavigate: (String) -> Unit,
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val projectList by viewModel.projects.collectAsStateWithLifecycle()
    val chat by viewModel.chat.collectAsStateWithLifecycle()
    val chatBusy by viewModel.chatBusy.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    val userName = (session as? SessionState.LoggedIn)?.user?.displayName.orEmpty()

    val projects = remember(tasks, memories, projectList) {
        (projectList.map { it.name } + tasks.map { it.project } + memories.map { it.project })
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }
    var selectedProject by rememberSaveable { mutableStateOf<String?>(null) }
    var projectMenuOpen by remember { mutableStateOf(false) }

    val scopedTasks = remember(tasks, selectedProject) {
        if (selectedProject == null) tasks else tasks.filter { it.project == selectedProject }
    }
    val scopedEvents = remember(events, selectedProject) {
        if (selectedProject == null) events else events.filter { it.project == selectedProject }
    }
    val scopedMemories = remember(memories, selectedProject) {
        if (selectedProject == null) memories else memories.filter { it.project == selectedProject }
    }

    // v9: 「等你决定」只算待批准+待审核，执行中不需要拍板，不能混进决策数（数字对不上伤信任）
    val decisionTasks = scopedTasks.filter {
        it.status == TaskStatus.WAITING_CONFIRMATION ||
            it.status == TaskStatus.WAITING_REVIEW
    }
    val runningCount = scopedTasks.count { it.status == TaskStatus.RUNNING }
    val unread = scopedEvents.count { it.status == EventStatus.PENDING }
    val scopePrefix = selectedProject?.let { "在「$it」里，" } ?: ""
    val taskPart = if (decisionTasks.isEmpty()) {
        "今天暂时没有等你决定的事"
    } else {
        "今天有 ${decisionTasks.size} 件事等你决定：${decisionTasks.take(2).joinToString("、") { it.title }}"
    }
    val runningPart = if (runningCount > 0) "另有 $runningCount 个执行中，不用你操心。" else ""
    val unreadPart = if (unread > 0) "还有 $unread 条重要消息。" else ""
    val dailyBrief = "你好，${userName.ifBlank { "你" }}。$scopePrefix$taskPart。$runningPart${unreadPart}你想先看任务还是消息？"

    val displayMessages = remember(chat, dailyBrief) {
        if (chat.isEmpty()) {
            listOf(ChatMessage(id = "greeting", fromUser = false, text = dailyBrief))
        } else {
            chat
        }
    }

    var input by remember { mutableStateOf("") }

    fun send(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || chatBusy) return
        viewModel.sendChat(trimmed)
        input = ""
    }

    LaunchedEffect(displayMessages.size, chatBusy) {
        if (displayMessages.isNotEmpty()) {
            listState.animateScrollToItem(
                if (chatBusy) displayMessages.size else displayMessages.lastIndex,
            )
        }
    }

    val backdrop = rememberLayerBackdrop()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding(),
    ) {
        AmbientBackground(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop),
        )

        // v17: 总裁反馈点下拉框背景不要变黑——去掉全屏遮罩压暗，背景保持原样；
        // 菜单本身不透明，点外部关闭由 DropdownMenu 的 onDismissRequest 处理。

        Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 6.dp, bottom = 8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box {
                    // v9: 项目选择是可点控件，独立做 44dp 玻璃胶囊，与不可点的计数文字拉开形态
                    Row(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(GlassFill, RoundedCornerShape(999.dp))
                            .border(1.dp, GlassBorder, RoundedCornerShape(999.dp))
                            .clickable { projectMenuOpen = true }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            selectedProject ?: "全部项目",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MindFlowMint,
                            maxLines = 1,
                        )
                        Text(" ▾", fontSize = 13.sp, color = MindFlowMint)
                    }
                    DropdownMenu(
                        expanded = projectMenuOpen,
                        onDismissRequest = { projectMenuOpen = false },
                        shape = RoundedCornerShape(18.dp),
                        containerColor = Color(0xFFFBFEFD), // v16: 不透明，修真机透字重叠
                        tonalElevation = 0.dp,
                        shadowElevation = 16.dp,
                        border = BorderStroke(1.dp, Color(0xFFD9E5E1)),
                        modifier = Modifier.widthIn(min = 190.dp),
                    ) {
                        ProjectMenuItem(
                            label = "全部项目",
                            selected = selectedProject == null,
                            onClick = {
                                selectedProject = null
                                projectMenuOpen = false
                            },
                        )
                        if (projects.isNotEmpty()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                color = MindFlowLineSoft,
                            )
                        }
                        projects.forEach { name ->
                            ProjectMenuItem(
                                label = name,
                                selected = selectedProject == name,
                                onClick = {
                                    selectedProject = name
                                    projectMenuOpen = false
                                },
                            )
                        }
                    }
                }
                // v9: 计数是纯信息，不做成 chip 形态，避免误以为可点
                Text(
                    "${scopedTasks.count { it.status !in DONE_STATUSES }} 个任务",
                    fontSize = 13.sp,
                    color = MindFlowTextSecondary,
                )
            }
        }

        // 今日待处理：打开先看到等你拍板的事，待批准最醒目
        val waitingApproval = scopedTasks.count { it.status == TaskStatus.WAITING_CONFIRMATION }
        val waitingReview = scopedTasks.count { it.status == TaskStatus.WAITING_REVIEW }
        val running = scopedTasks.count { it.status == TaskStatus.RUNNING }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp)
                .background(GlassFill, RoundedCornerShape(24.dp))
                .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                // v9: 有待决去审批、只有执行中去任务、什么都没有不设假入口
                .then(
                    when {
                        waitingApproval + waitingReview > 0 ->
                            Modifier.clickable { onNavigate(Routes.APPROVALS) }
                        running > 0 -> Modifier.clickable { onNavigate(Routes.TASKS) }
                        else -> Modifier
                    },
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("今日待处理", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MindFlowText)
                Spacer(Modifier.height(4.dp))
                Text(
                    when {
                        waitingApproval > 0 -> "$waitingApproval 个方案等你批准 · $waitingReview 个结果等你审核"
                        waitingReview > 0 -> "$waitingReview 个结果等你审核 · $running 个执行中"
                        running > 0 -> "$running 个任务执行中，暂时不用你拍板"
                        else -> "暂时没有等你决定的事"
                    },
                    fontSize = 13.sp,
                    color = if (waitingApproval > 0) MindFlowMint else MindFlowTextSecondary,
                    fontWeight = if (waitingApproval > 0) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
            if (waitingApproval + waitingReview > 0 || running > 0) {
                Icon(
                    Icons.Outlined.ChevronRight,
                    contentDescription = if (waitingApproval + waitingReview > 0) "去审批" else "去任务",
                    tint = MindFlowTextTertiary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(displayMessages, key = { _, m -> m.id }) { index, message ->
                ChatBubble(
                    message = message,
                    backdrop = backdrop,
                    avatarThinking = chatBusy && index == displayMessages.lastIndex,
                )
            }

            if (chatBusy) {
                item { ThinkingBubble(backdrop) }
            }

            chatError?.takeIf { it.isNotBlank() }?.let { error ->
                item { FriendlyErrorBar(error) }
            }

            if (!chatBusy && displayMessages.none { it.fromUser }) {
                item {
                    QuickActions(
                        backdrop = backdrop,
                        // 与 AI 气泡左缘对齐：头像 32dp + 间距 7dp
                        modifier = Modifier.padding(start = 49.dp, top = 6.dp),
                        onSend = { send(it) },
                    )
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }

        // v16: 对话框与下方导航栏同宽同边距（20dp）；发送按钮在框内、缩小、输入后才出现
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { RoundedCornerShape(999.dp) },
                    effects = {
                        vibrancy()
                        blur(10.dp.toPx())
                    },
                    onDrawSurface = { drawRect(Color.White.copy(alpha = 0.32f)) },
                )
                .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(999.dp)),
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("问 MindFlow…", color = MindFlowTextTertiary, fontSize = 14.sp) },
                singleLine = true,
                shape = RoundedCornerShape(999.dp),
                trailingIcon = {
                    // v16 fix: 显式调用顶层 AnimatedVisibility，避免解析到 ColumnScope 扩展
                    androidx.compose.animation.AnimatedVisibility(
                        visible = input.isNotBlank(),
                        enter = fadeIn() + scaleIn(initialScale = 0.8f),
                        exit = fadeOut() + scaleOut(targetScale = 0.8f),
                    ) {
                        IconButton(
                            onClick = { send(input) },
                            enabled = !chatBusy,
                            modifier = Modifier
                                .size(34.dp)
                                .background(MindFlowMint, CircleShape),
                        ) {
                            Icon(
                                Icons.Outlined.Send,
                                contentDescription = "发送",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    cursorColor = MindFlowMint,
                    focusedTextColor = MindFlowText,
                    unfocusedTextColor = MindFlowText,
                    focusedPlaceholderColor = MindFlowTextTertiary,
                    unfocusedPlaceholderColor = MindFlowTextTertiary,
                ),
            )
        }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    backdrop: Backdrop,
    avatarThinking: Boolean = false,
) {
    val bubbleShape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = if (message.fromUser) 18.dp else 5.dp,
        bottomEnd = if (message.fromUser) 5.dp else 18.dp,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start,
    ) {
        if (!message.fromUser) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(42.dp),
                contentAlignment = Alignment.Center,
            ) {
                OrbAvatar(size = 35.dp, thinking = avatarThinking)
            }
            Spacer(Modifier.width(7.dp))
        }
        Box(
            modifier = Modifier
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { bubbleShape },
                    effects = {
                        vibrancy()
                        blur(10.dp.toPx())
                    },
                    onDrawSurface = {
                        drawRect(
                            if (message.fromUser) {
                                MindFlowMint.copy(alpha = 0.26f)
                            } else {
                                Color(0xFFE6F8F3).copy(alpha = 0.40f)
                            },
                        )
                    },
                )
                .border(1.dp, Color.White.copy(alpha = 0.65f), bubbleShape)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Text(
                message.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MindFlowText,
            )
        }
    }
}

@Composable
private fun ThinkingBubble(backdrop: Backdrop) {
    val transition = rememberInfiniteTransition(label = "thinking")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "phase",
    )
    val bubbleShape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = 5.dp,
        bottomEnd = 18.dp,
    )
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(42.dp),
            contentAlignment = Alignment.Center,
        ) {
            OrbAvatar(size = 35.dp, thinking = true)
        }
        Spacer(Modifier.width(7.dp))
        Box(
            modifier = Modifier
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { bubbleShape },
                    effects = {
                        vibrancy()
                        blur(10.dp.toPx())
                    },
                    onDrawSurface = { drawRect(Color(0xFFE6F8F3).copy(alpha = 0.40f)) },
                )
                .border(1.dp, Color.White.copy(alpha = 0.65f), bubbleShape)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { i ->
                    val wave = sin(phase * 6.2831853 - i * 1.15)
                    val alpha = 0.25f + 0.55f * ((wave + 1.0) / 2.0).toFloat()
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(MindFlowMint.copy(alpha = alpha), CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProjectMenuItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = {
            Text(
                label,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) MindFlowMint else MindFlowText,
                maxLines = 1,
            )
        },
        trailingIcon = if (selected) {
            {
                Icon(
                    Icons.Outlined.Check,
                    contentDescription = "已选中",
                    tint = MindFlowMint,
                    modifier = Modifier.size(17.dp),
                )
            }
        } else {
            null
        },
        colors = MenuDefaults.itemColors(
            textColor = MindFlowText,
            trailingIconColor = MindFlowMint,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
        onClick = onClick,
    )
}

private data class QuickAction(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
)

private val QUICK_ACTIONS = listOf(
    QuickAction("总结今天的消息", "把今天的消息合并成摘要", Icons.Outlined.Description),
    QuickAction("提取今天的任务", "从消息里找出待确认任务", Icons.Outlined.Assignment),
    QuickAction("查看项目记忆", "看看项目记住了什么", Icons.Outlined.Memory),
    QuickAction("看看待我决定的事", "待批准与待审核一目了然", Icons.Outlined.ChevronRight),
)

@Composable
private fun QuickActions(
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    onSend: (String) -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        QUICK_ACTIONS.chunked(2).forEach { rowActions ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowActions.forEach { action ->
                    QuickActionCard(
                        action = action,
                        backdrop = backdrop,
                        modifier = Modifier.weight(1f),
                        onClick = { onSend(action.title) },
                    )
                }
                if (rowActions.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    action: QuickAction,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .heightIn(min = 84.dp)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    vibrancy()
                    blur(12.dp.toPx())
                },
                onDrawSurface = { drawRect(Color.White.copy(alpha = 0.30f)) },
            )
            .border(1.dp, Color.White.copy(alpha = 0.65f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(MindFlowMint.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                action.icon,
                contentDescription = null,
                tint = MindFlowMint,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            action.title,
            color = MindFlowText,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

