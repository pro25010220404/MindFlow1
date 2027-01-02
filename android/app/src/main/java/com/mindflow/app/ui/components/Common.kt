package com.mindflow.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindflow.app.data.model.*
import com.mindflow.app.ui.theme.*
import com.mindflow.app.util.formatClock
import com.mindflow.app.util.percent
import com.mindflow.app.util.timeAgo
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.remember
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.clickable

/**
 * v13 液态玻璃卡片（真机修正）：不用 Material Card 的实心填充。
 * 材质 = 顶部高光渐变填充（白 68%→42%，带薄荷染色）+ 上亮下暗的渐变描边
 * + 顶部内高光线 + 薄荷色柔投影。底色透出来，卡片才有玻璃的厚度。
 */
@Composable
fun MindFlowCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.985f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "cardPress",
    )
    var m = modifier
        .fillMaxWidth()
        .graphicsLayer { scaleX = cardScale; scaleY = cardScale }
        .drawBehind {
            // v14 薄荷柔投影：三层递增偏移+递减 alpha 模拟模糊，
            // 替代 v13 单层 10px 硬边矩形（真机像一块实心板垫在卡下）
            // v15 背景调浅后投影略加强，玻璃层次靠投影+边缘高光定义，不靠深底衬托
            listOf(2.dp to 0.07f, 5.dp to 0.05f, 9.dp to 0.035f).forEach { (dy, a) ->
                drawRoundRect(
                    color = Color(0xFF14532D).copy(alpha = a),
                    topLeft = Offset(0f, dy.toPx()),
                    size = size,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(24.dp.toPx()),
                )
            }
        }
        .clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.66f),
                    Color(0xFFF2FBF7).copy(alpha = 0.52f),
                    Color(0xFFDFF5EA).copy(alpha = 0.55f),
                ),
            ),
        )
        .drawBehind {
            // 顶部内高光：光从上沿进入玻璃
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.38f), Color.Transparent),
                    startY = 0f,
                    endY = size.height * 0.30f,
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(24.dp.toPx()),
            )
            // 左上斜向反光
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.14f), Color.Transparent),
                    start = Offset(0f, 0f),
                    end = Offset(size.width * 0.7f, size.height),
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(24.dp.toPx()),
            )
        }
        .border(
            BorderStroke(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.95f),
                        Color.White.copy(alpha = 0.45f),
                        Color(0xFF6FC7A8).copy(alpha = 0.65f), // v15 浅底上靠下缘薄荷描边收边
                    ),
                ),
            ),
            shape,
        )
    if (onClick != null) {
        m = m.clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
    }
    Column(m.padding(contentPadding), content = content)
}

/**
 * v13 精致小开关：44×26dp（Material 默认 52×32 太大太重），
 * 玻璃轨道 + 白滑块柔投影，全 App 统一。
 */
@Composable
fun MintSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val thumbOffset by animateFloatAsState(
        targetValue = if (checked) 18f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "switchThumb",
    )
    // v14：视觉保持 44×26 精致小开关，触控区扩到 48×48（右对齐，
    // 视觉右缘与行内其他元素对齐，触控向左/上下扩展），读屏报开关角色与状态
    Box(
        modifier = modifier
            .size(width = 48.dp, height = 48.dp)
            .semantics {
                role = Role.Switch
                stateDescription = if (checked) "已开启" else "已关闭"
                if (!enabled) contentDescription = "已锁定，不可切换"
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterEnd,
    ) {
        Box(
            Modifier
                .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
                .size(width = 44.dp, height = 26.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    if (checked) {
                        Brush.verticalGradient(listOf(Color(0xFF14A08A), MindFlowMint))
                    } else {
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.55f),
                                Color(0xFFCFE8DD).copy(alpha = 0.65f),
                            ),
                        )
                    },
                )
                .border(
                    1.dp,
                    if (checked) Color.White.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.8f),
                    RoundedCornerShape(50),
                )
                .padding(3.dp),
        ) {
            Box(
                Modifier
                    .offset(x = thumbOffset.dp)
                    .size(20.dp)
                    .drawBehind {
                        drawCircle(Color(0xFF14532D).copy(alpha = 0.18f), radius = size.minDimension / 2f,
                            center = center + Offset(0f, 2f))
                    }
                    .background(Color.White, androidx.compose.foundation.shape.CircleShape)
                    .border(0.5.dp, Color(0xFFD8EDE3), androidx.compose.foundation.shape.CircleShape),
            )
        }
    }
}

/**
 * 玻璃风格描边按钮：卡片全透明后，普通 OutlinedButton 的描边和底色会消失在背景里，
 * 统一用带浅色底 + 灰绿描边的版本。
 */
@Composable
fun GlassOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF93A6A1).copy(alpha = 0.65f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = GlassFill,
            contentColor = MindFlowText,
            disabledContainerColor = Color.White.copy(alpha = 0.25f),
            disabledContentColor = MindFlowTextTertiary,
        ),
        content = content,
    )
}

@Composable
fun glassTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MindFlowMint,
    unfocusedBorderColor = MindFlowMint.copy(alpha = 0.40f),
    focusedContainerColor = Color.White.copy(alpha = 0.72f),
    unfocusedContainerColor = MindFlowSurface.copy(alpha = 0.75f),
    cursorColor = MindFlowMint,
    focusedTextColor = MindFlowText,
    unfocusedTextColor = MindFlowText,
    focusedPlaceholderColor = MindFlowTextTertiary,
    unfocusedPlaceholderColor = MindFlowTextTertiary,
)

@Composable
fun Chip(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    // v9: 品牌珊瑚只作点缀，作 chip 小字对比不足，文字改深档、底色仍用原色晕染
    val textColor = if (color == MindFlowAccent) MindFlowAmber else color
    Box(
        modifier = modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
            .border(1.dp, color.copy(alpha = 0.26f), RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = text,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
fun MintFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            // v10: 筛选 chip 补选中语义，读屏能报「已选」，不只靠颜色区分
            .semantics {
                this.selected = selected
                role = Role.RadioButton
                contentDescription = if (selected) "$text，已选" else text
            }
            .clip(RoundedCornerShape(50))
            .background(if (selected) MindFlowMint else GlassFillSoft)
            .border(1.dp, if (selected) MindFlowMint else GlassBorder, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else MindFlowTextSecondary,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
fun StatusChip(status: TaskStatus) {
    // 统一状态标签配色：进行中/待处理用品牌薄荷，已结束用中性灰，失败用红色
    val color = when (status) {
        TaskStatus.FAILED -> MindFlowRed
        TaskStatus.DELIVERED,
        TaskStatus.ARCHIVED,
        TaskStatus.CANCELLED -> MindFlowTextTertiary

        else -> MindFlowMint
    }
    Chip(status.label, color)
}

@Composable
fun PriorityChip(priority: Priority) {
    Chip(priority.label, priorityColor(priority))
}

@Composable
fun RiskChip(risk: RiskLevel) {
    Chip(risk.label, riskColor(risk))
}

@Composable
fun SourceChip(source: SourceType) {
    Chip(source.label, sourceColor(source))
}

@Composable
fun SectionTitle(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 17.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MindFlowText,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextTertiary,
                )
            }
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun StatTile(
    label: String,
    value: String,
    hint: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    // v14：脱离 Material Card 实心填充，卡内只用薄填充+描边（禁 glass-on-glass）
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.22f), RoundedCornerShape(20.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp)),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(8.dp)
                        .background(tint, RoundedCornerShape(999.dp)),
                )
                Spacer(Modifier.width(8.dp))
                Text(label, style = MaterialTheme.typography.bodySmall, color = MindFlowTextSecondary)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium,
                color = MindFlowText,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(hint, style = MaterialTheme.typography.labelSmall, color = MindFlowTextTertiary)
        }
    }
}

@Composable
fun TaskListItem(
    task: Task,
    onClick: () -> Unit,
) {
    // v4 紧凑任务行：任务很多时一屏多看几条。状态色点 + 标题一行 + 元信息一行，
    // 来源/风险降为小字文本，品牌色只点在状态点和下一步上。
    MindFlowCard(onClick = onClick, contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(8.dp)
                    .background(statusColor(task.status), RoundedCornerShape(999.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                task.title,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = MindFlowText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                task.status.label,
                fontSize = 12.sp,
                color = statusColor(task.status),
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(20.dp))
            Text(
                listOf(
                    task.source.label,
                    task.project,
                    if (task.priority != Priority.P2) task.priority.label else "",
                    task.risk.label,
                )
                    .filter { it.isNotBlank() }
                    .joinToString(" · "),
                fontSize = 12.sp,
                color = MindFlowTextTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(timeAgo(task.updatedAt), fontSize = 12.sp, color = MindFlowTextTertiary)
        }
        if (task.status == TaskStatus.RUNNING && task.execution != null) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(20.dp))
                LinearProgressIndicator(
                    progress = { task.execution.progress / 100f },
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp),
                    color = MindFlowMint,
                    trackColor = MindFlowLineSoft,
                )
                Spacer(Modifier.width(8.dp))
                Text("${task.execution.progress}%", fontSize = 11.sp, color = MindFlowTextTertiary)
            }
        }
        // v8：已交付/取消/归档没有下一步，不占一行；失败保留「查看失败原因」入口
        if (task.status !in setOf(TaskStatus.DELIVERED, TaskStatus.CANCELLED, TaskStatus.ARCHIVED)) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(20.dp))
            Text(
                nextStepText(task.status),
                fontSize = 12.sp,
                color = MindFlowMint,
                fontWeight = FontWeight.Medium,
            )
        }
        }
    }
}

/**
 * v4 醒目分段 Tab 筛选：浅灰轨道 + 纯白选中块 + 数量角标，
 * 苹果式 segmented control。等宽铺满一行，不藏、不小，触控高 44dp。
 */
@Composable
fun SegmentedTabs(
    labels: List<String>,
    counts: List<Int>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(SegmentTrack, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val count = counts.getOrElse(index) { 0 }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    // v10: tab 语义带数量与选中态，队列积压零点击可感知（视觉计数已有，读屏补齐）
                    .semantics {
                        this.selected = selected
                        role = Role.Tab
                        contentDescription = "$label，$count 项"
                        stateDescription = if (selected) "已选中" else "未选中"
                    }
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) SegmentSelected else Color.Transparent)
                    .border(
                        1.dp,
                        if (selected) MindFlowLineSoft else Color.Transparent,
                        RoundedCornerShape(11.dp),
                    )
                    .clickable { onSelect(index) }
                    .padding(horizontal = 2.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        label,
                        fontSize = 13.sp,
                        lineHeight = 16.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) MindFlowText else MindFlowTextSecondary,
                        maxLines = 1,
                    )
                    Text(
                        counts.getOrElse(index) { 0 }.let { if (it > 99) "99+" else "$it" },
                        fontSize = 11.sp,
                        lineHeight = 13.sp,
                        color = if (selected) MindFlowMint else MindFlowTextTertiary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** 用户视角：这件事下一步等谁做什么，一眼看清。 */
fun nextStepText(status: TaskStatus): String = when (status) {
    TaskStatus.RECEIVED -> "下一步：AI 理解中"
    TaskStatus.UNDERSTANDING -> "下一步：AI 出方案"
    TaskStatus.WAITING_CONFIRMATION -> "下一步：等你批准方案"
    TaskStatus.READY -> "下一步：等待执行"
    TaskStatus.RUNNING -> "下一步：执行中"
    TaskStatus.VERIFYING -> "下一步：验证结果"
    TaskStatus.WAITING_REVIEW -> "下一步：等你审核"
    TaskStatus.DELIVERED -> "已交付"
    TaskStatus.FAILED -> "下一步：查看失败原因"
    TaskStatus.CANCELLED -> "已取消"
    TaskStatus.ARCHIVED -> "已归档"
}

@Composable
fun ImpactItemCard(item: ImpactItem) {
    MindFlowCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Chip(item.type.label, impactColor(item.type))
            Spacer(Modifier.width(6.dp))
            Chip(
                item.relation.label,
                when (item.relation) {
                    ImpactRelation.CONFIRMED -> MindFlowGreen
                    ImpactRelation.SUSPECTED -> MindFlowAmber
                    ImpactRelation.PENDING -> MindFlowTextTertiary
                },
            )
            Spacer(Modifier.weight(1f))
            Text(percent(item.confidence), color = MindFlowTextTertiary, fontSize = 11.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text(item.name, style = MaterialTheme.typography.titleMedium, color = MindFlowText)
        if (item.path != null) {
            Text(
                item.path,
                style = MaterialTheme.typography.bodySmall,
                color = MindFlowCyan.copy(alpha = 0.8f),
                fontFamily = FontFamily.Monospace,
            )
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { item.confidence },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
            color = when (item.relation) {
                ImpactRelation.CONFIRMED -> MindFlowGreen
                ImpactRelation.SUSPECTED -> MindFlowAmber
                ImpactRelation.PENDING -> MindFlowTextTertiary
            },
            trackColor = MindFlowLine,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "证据：${item.evidence}",
            style = MaterialTheme.typography.bodySmall,
            color = MindFlowTextSecondary,
        )
    }
}

@Composable
fun PermissionRow(permission: PermissionItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (permission.granted) Icons.Outlined.CheckCircle else Icons.Outlined.Lock,
            contentDescription = null,
            tint = if (permission.granted) MindFlowGreen else MindFlowTextTertiary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(permission.label, style = MaterialTheme.typography.bodyMedium, color = MindFlowText)
            Text(
                permission.detail,
                style = MaterialTheme.typography.labelSmall,
                color = MindFlowTextTertiary,
            )
        }
        RiskChip(permission.risk)
    }
}

@Composable
fun LogPane(
    logs: List<ExecutionLog>,
    modifier: Modifier = Modifier,
    live: Boolean = false,
) {
    val scroll = rememberScrollState()
    LaunchedEffect(logs.size) {
        scroll.animateScrollTo(scroll.maxValue)
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 280.dp)
            .background(Color(0xFF121212), RoundedCornerShape(12.dp))
            .padding(10.dp)
            .verticalScroll(scroll),
    ) {
        Text(
            text = if (live) "● LIVE · 执行设备" else "执行设备 · 执行日志",
            color = if (live) Color(0xFF6EE7D8) else Color(0xFF8FA6B8),
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
        )
        Spacer(Modifier.height(8.dp))
        if (logs.isEmpty()) {
            Text(
                "等待执行输出…",
                color = Color(0xFF8FA6B8),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
            )
        }
        logs.takeLast(40).forEach { line ->
            Row(Modifier.padding(vertical = 1.dp)) {
                Text(
                    formatClock(line.time),
                    color = Color(0xFF8FA3BC), // v9: 原深蓝灰在黑底上几乎不可读
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.width(52.dp),
                )
                Text(
                    text = line.text,
                    color = when (line.level) {
                        "success" -> Color(0xFF6EE7B7)
                        "warn" -> Color(0xFFFCD34D)
                        "error" -> Color(0xFFFDA4AF)
                        "cmd" -> Color(0xFF93C5FD)
                        else -> Color(0xFF9DB0C8)
                    },
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
    }
}

/**
 * v8 空状态（Ive 删减）：不说「暂时没有内容」这种废话，一句话说清为什么空，
 * 有下一步就给一个动词+对象的动作按钮，没有就不硬凑。
 */
@Composable
fun EmptyHint(
    text: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(GlassFill, RoundedCornerShape(20.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text,
            color = MindFlowTextSecondary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(MindFlowMint, RoundedCornerShape(999.dp))
                    .semantics { contentDescription = actionLabel }
                    .clickable(onClick = onAction)
                    .heightIn(min = 44.dp)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(actionLabel, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** 把原始报错翻译成人话，绝不把堆栈/状态码直接弹给用户。 */
fun friendlyError(raw: String?): String {
    val text = raw.orEmpty()
    return when {
        text.isBlank() -> "出了点小问题，请稍后再试。"
        "401" in text || "unauthorized" in text.lowercase() -> "登录状态已过期，请重新登录。"
        "403" in text || "forbidden" in text.lowercase() -> "没有权限完成这个操作，如需开通请联系管理员。"
        "404" in text -> "没找到你要的内容，可能已被删除或移动。"
        "timeout" in text.lowercase() || "timed out" in text.lowercase() -> "网络有点慢，请求超时了，请重试。"
        "network" in text.lowercase() || "connect" in text.lowercase() -> "连不上服务器，请检查网络后重试。"
        "500" in text || "502" in text || "503" in text -> "服务器暂时忙不过来，请稍后再试。"
        else -> "操作没成功，请稍后再试；如果一直失败，可以把情况告诉管理员。"
    }
}

@Composable
fun FriendlyErrorBar(raw: String?, modifier: Modifier = Modifier) {
    if (raw.isNullOrBlank()) return
    Text(
        friendlyError(raw),
        color = MindFlowRed,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        modifier = modifier
            .fillMaxWidth()
            .background(MindFlowRed.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
    )
}

/** 全流程闭环进度：消息→方案→批准→执行→审核→推送，current 为当前步下标。 */
@Composable
fun FlowSteps(current: Int, modifier: Modifier = Modifier) {
    // v3 修复验收清单 #1：等宽列 + 连接线 + 内边距，圆点/文字不再被卡片边框切掉
    val steps = listOf("消息", "方案", "批准", "执行", "审核", "推送")
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        steps.forEachIndexed { index, label ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(14.dp)) {
                    if (index > 0) {
                        Box(
                            Modifier.align(Alignment.CenterStart).fillMaxWidth(0.5f).height(2.dp)
                                .background(if (index <= current) MindFlowMint else MindFlowLine),
                        )
                    }
                    if (index < steps.lastIndex) {
                        Box(
                            Modifier.align(Alignment.CenterEnd).fillMaxWidth(0.5f).height(2.dp)
                                .background(if (index < current) MindFlowMint else MindFlowLine),
                        )
                    }
                    Box(
                        Modifier.size(if (index == current) 12.dp else 10.dp).background(
                            when {
                                index < current -> MindFlowMint
                                index == current -> MindFlowAccent
                                else -> MindFlowLine
                            },
                            androidx.compose.foundation.shape.CircleShape,
                        ).border(2.dp, Color.White, androidx.compose.foundation.shape.CircleShape),
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    label,
                    fontSize = 11.sp,
                    maxLines = 1,
                    color = if (index == current) MindFlowText else MindFlowTextSecondary,
                    fontWeight = if (index == current) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
    }
}

@Composable
fun RowChips(vararg labels: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        labels.forEach { label ->
            Chip(label, MindFlowTextSecondary)
        }
    }
}

@Composable
fun TestResultRow(test: TestResult) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = when (test.status) {
                "passed" -> Icons.Outlined.CheckCircle
                "failed" -> Icons.Outlined.ErrorOutline
                else -> Icons.Outlined.Info
            },
            contentDescription = when (test.status) {
                "passed" -> "测试通过"
                "failed" -> "测试失败"
                else -> "测试信息"
            },
            tint = when (test.status) {
                "passed" -> MindFlowGreen
                "failed" -> MindFlowRed
                else -> MindFlowTextTertiary
            },
            modifier = Modifier
                .padding(top = 2.dp)
                .size(15.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                test.name,
                color = MindFlowTextSecondary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(test.suite, color = MindFlowTextTertiary, fontSize = 11.sp)
            test.note?.let {
                Text(it, color = MindFlowAmber, fontSize = 11.sp)
            }
        }
        Text(
            if (test.status == "skipped") "skipped" else "%.2fs".format(test.duration),
            color = MindFlowTextTertiary,
            fontSize = 11.sp,
        )
    }
}

// ---------------------------------------------------------------
// 颜色映射
// ---------------------------------------------------------------

fun statusColor(status: TaskStatus): Color = when (status) {
    TaskStatus.RECEIVED,
    TaskStatus.CANCELLED,
    TaskStatus.ARCHIVED -> MindFlowTextTertiary

    TaskStatus.UNDERSTANDING,
    TaskStatus.VERIFYING -> MindFlowViolet

    TaskStatus.WAITING_CONFIRMATION,
    TaskStatus.WAITING_REVIEW -> MindFlowAmber

    TaskStatus.READY,
    TaskStatus.RUNNING -> MindFlowCyan

    TaskStatus.DELIVERED -> MindFlowGreen
    TaskStatus.FAILED -> MindFlowRed
}

fun priorityColor(priority: Priority): Color = when (priority) {
    Priority.P0 -> MindFlowAmber // v9: 小字用深档
    Priority.P1 -> MindFlowTextSecondary
    Priority.P2 -> MindFlowTextTertiary
}

fun riskColor(risk: RiskLevel): Color = when (risk) {
    RiskLevel.LOW -> MindFlowMint
    RiskLevel.MEDIUM -> MindFlowTextSecondary
    RiskLevel.HIGH -> MindFlowAmber // v9: 小字用深档
}

fun sourceColor(source: SourceType): Color = when (source) {
    SourceType.ANDROID -> MindFlowCyan
    SourceType.DINGTALK -> MindFlowWarmGrey
    SourceType.FEISHU -> MindFlowMint
    SourceType.GITHUB -> MindFlowTextSecondary
    SourceType.USER -> MindFlowGreen
    SourceType.SYSTEM -> MindFlowTextTertiary
}

fun impactColor(type: ImpactType): Color = when (type) {
    ImpactType.TASK -> MindFlowCyan
    ImpactType.MODULE -> MindFlowViolet
    ImpactType.API -> MindFlowBlue
    ImpactType.TEST -> MindFlowGreen
    ImpactType.DECISION -> MindFlowAmber
    ImpactType.FILE -> MindFlowTextSecondary
}

fun memoryKindColor(kind: MemoryKind): Color = when (kind) {
    MemoryKind.DECISION -> MindFlowAmber
    MemoryKind.FACT -> MindFlowBlue
    MemoryKind.PREFERENCE -> MindFlowViolet
    MemoryKind.ISSUE -> MindFlowRed
    MemoryKind.SUMMARY -> MindFlowTextSecondary
}

/**
 * 全透明玻璃弹窗：内容无底色，只保留描边与淡渐变；
 * 背后的遮罩改成磨砂玻璃（Android 12+ 使用窗口级模糊，低版本退化为浅色薄雾）。
 */
@Composable
fun GlassAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    dismissButton: (@Composable () -> Unit)? = null,
    containerColor: Color = Color.Transparent,
) {
    val shape = RoundedCornerShape(28.dp)
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.30f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .clip(shape)
                    .background(Color(0xFFF6F9F8))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {}
                    .padding(24.dp),
            ) {
                title?.let {
                    ProvideTextStyle(MaterialTheme.typography.headlineSmall) { it() }
                    Spacer(Modifier.height(14.dp))
                }
                text?.let {
                    ProvideTextStyle(MaterialTheme.typography.bodyMedium) { it() }
                    Spacer(Modifier.height(20.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    dismissButton?.invoke()
                    Spacer(Modifier.width(8.dp))
                    confirmButton()
                }
            }
        }
    }
}
