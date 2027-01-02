package com.mindflow.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindflow.app.data.model.EventStatus
import com.mindflow.app.data.model.Task
import com.mindflow.app.data.model.TaskStatus
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.mindflow.app.ui.MindFlowViewModel
import com.mindflow.app.ui.components.LiquidSwipeToEnter
import com.mindflow.app.ui.components.OrbAvatar
import com.mindflow.app.ui.components.StatusChip
import com.mindflow.app.ui.components.statusColor
import com.mindflow.app.ui.theme.MindFlowBrandMint
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextSecondary

@Composable
fun WelcomeScreen(
    viewModel: MindFlowViewModel,
    userName: String = "",
    onEnter: () -> Unit,
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val entrance = remember { Animatable(0f) }

    val focusTasks = tasks
        .filter { it.status !in DONE_STATUSES }
        .sortedWith(
            compareBy<Task> {
                when (it.status) {
                    TaskStatus.WAITING_CONFIRMATION, TaskStatus.WAITING_REVIEW -> 0
                    TaskStatus.RUNNING, TaskStatus.READY, TaskStatus.VERIFYING -> 1
                    else -> 2
                }
            }.thenBy { it.priority.ordinal }.thenByDescending { it.updatedAt },
        )
        .take(2)
    val pendingCount = tasks.count {
        it.status == TaskStatus.WAITING_CONFIRMATION ||
            it.status == TaskStatus.WAITING_REVIEW ||
            it.status == TaskStatus.RUNNING
    }
    val unread = events.count { it.status == EventStatus.PENDING }

    var screenW by remember { mutableFloatStateOf(0f) }
    var screenH by remember { mutableFloatStateOf(0f) }
    var lensCx by remember { mutableFloatStateOf(0f) }
    var lensCy by remember { mutableFloatStateOf(0f) }
    var lensR by remember { mutableFloatStateOf(0f) }
    val backdrop = rememberLayerBackdrop()
    val density = LocalDensity.current

    LaunchedEffect(Unit) {
        entrance.animateTo(1f, tween(680))
    }

    Box(
        Modifier
            .fillMaxSize()
            .onSizeChanged {
                screenW = it.width.toFloat()
                screenH = it.height.toFloat()
            },
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .graphicsLayer { alpha = entrance.value }
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(28.dp))

            Text(
                "你好，$userName。",
                style = MaterialTheme.typography.headlineLarge,
                color = MindFlowText,
            )
            Text(
                "准备好开始今天了吗？",
                style = MaterialTheme.typography.titleLarge,
                color = MindFlowMint,
            )

            Spacer(Modifier.height(22.dp))

            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                OrbAvatar(size = 230.dp)
            }

            Spacer(Modifier.height(26.dp))

            TodayWelcomeCard(tasks = focusTasks, count = pendingCount)

            Spacer(Modifier.height(190.dp))
        }
            }
        }

        if (lensR > 1f) {
            val ballSize = with(density) { (lensR * 2f).toDp() }
            Box(
                Modifier
                    .offset {
                        IntOffset(
                            (lensCx - lensR).roundToInt(),
                            (lensCy - lensR).roundToInt(),
                        )
                    }
                    .size(ballSize)
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { CircleShape },
                        effects = {
                            vibrancy()
                            blur(2f.dp.toPx())
                            lens(16f.dp.toPx(), 30f.dp.toPx())
                        },
                        onDrawSurface = {
                            drawRect(Color(0x0A00FFCC))
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                val textAlpha = ((lensR - 60f) / 80f).coerceIn(0f, 1f)
                Text(
                    "开始",
                    color = Color(0x332E7BFF),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 3.sp,
                    modifier = Modifier
                        .offset(x = (-0.8).dp, y = (-0.8).dp)
                        .graphicsLayer { alpha = textAlpha },
                )
                Text(
                    "开始",
                    color = Color(0x33FF7A59),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 3.sp,
                    modifier = Modifier
                        .offset(x = 0.8.dp, y = 0.8.dp)
                        .graphicsLayer { alpha = textAlpha },
                )
                Text(
                    "开始",
                    color = MindFlowText.copy(alpha = 0.92f),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 3.sp,
                    modifier = Modifier.graphicsLayer { alpha = textAlpha },
                )
            }
        }

        LiquidSwipeToEnter(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
            screenWidthPx = screenW,
            screenHeightPx = screenH,
            onLens = { cx, cy, r ->
                lensCx = cx
                lensCy = cy
                lensR = r
            },
            onLensClear = { lensR = 0f },
            onEnter = onEnter,
        )
    }
}

@Composable
private fun TodayWelcomeCard(
    tasks: List<Task>,
    count: Int,
) {
    val cardShape = RoundedCornerShape(40.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 20.dp,
                shape = cardShape,
                ambientColor = Color(0xFF1F687E).copy(alpha = 0.10f),
                spotColor = Color(0xFF1F687E).copy(alpha = 0.16f),
            )
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFFE9EBEB).copy(alpha = 0.94f),
                    0.55f to Color(0xFFDDE9E8).copy(alpha = 0.90f),
                    1f to Color(0xFFA7E9F0).copy(alpha = 0.92f),
                ),
            )
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF7FF3E5).copy(alpha = 0.55f),
                            Color(0xFF43C9BC).copy(alpha = 0.30f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.12f, size.height * 1.06f),
                        radius = size.width * 0.98f,
                    ),
                )
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF0E7C72).copy(alpha = 0.34f),
                            Color(0xFF0A4F49).copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.98f, size.height * 0.92f),
                        radius = size.width * 0.86f,
                    ),
                )
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFB49B).copy(alpha = 0.42f),
                            Color(0xFFE3B4E8).copy(alpha = 0.16f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.84f, size.height * 1.06f),
                        radius = size.width * 0.56f,
                    ),
                )
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFA9F3E9).copy(alpha = 0.38f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.48f, size.height * 0.70f),
                        radius = size.width * 0.68f,
                    ),
                )
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(size.width * 0.18f, 0f),
                        radius = size.width * 0.95f,
                    ),
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.55f), Color.Transparent),
                        startY = 0f,
                        endY = 18.dp.toPx(),
                    ),
                    cornerRadius = CornerRadius(40.dp.toPx()),
                )
            }
            .background(
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.22f),
                    0.45f to Color.White.copy(alpha = 0.10f),
                    1f to Color.White.copy(alpha = 0.14f),
                ),
            )
            .border(
                2.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.98f),
                        Color.White.copy(alpha = 0.72f),
                        Color.White.copy(alpha = 0.86f),
                    ),
                ),
                cardShape,
            )
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "今日待办",
                    color = MindFlowText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "优先级从待确认、待审核到执行中自动排序。",
                    color = MindFlowTextSecondary,
                    fontSize = 9.5.sp,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
            Text(
                count.toString(),
                color = MindFlowText,
                fontSize = 42.sp,
                lineHeight = 42.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = (-1.5).sp,
            )
        }

        Spacer(Modifier.height(12.dp))

        tasks.forEachIndexed { index, task ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.62f),
                                Color.White.copy(alpha = 0.34f),
                            ),
                        ),
                        RoundedCornerShape(20.dp),
                    )
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.95f),
                                Color(0xFF9DB8B3).copy(alpha = 0.50f),
                            ),
                        ),
                        RoundedCornerShape(20.dp),
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(6.dp)
                        .background(statusColor(task.status), CircleShape),
                )
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        task.title,
                        color = MindFlowText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "${task.id} · ${task.project}",
                        color = MindFlowTextSecondary,
                        fontSize = 8.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                StatusChip(task.status)
            }
            if (index < tasks.lastIndex) Spacer(Modifier.height(8.dp))
        }
    }
}
