package com.mindflow.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowMintSoft
import com.mindflow.app.ui.theme.MindFlowText
import kotlinx.coroutines.launch

/**
 * 全局玻璃提示（v12）：替代原生 Toast。
 * 根部 Scaffold 挂 [GlassSnackbarHost] 并通过 CompositionLocal 下发状态，
 * 任意页面用 [rememberGlassMessage] 拿到一个 (String) -> Unit 即可发提示，
 * 样式与液态玻璃系统一致：薄荷渐变胶囊 + 描边 + 柔和投影。
 */
val LocalGlassSnackbar = compositionLocalOf<SnackbarHostState?> { null }

/** 拿到发玻璃提示的函数；连续触发时先收起上一条，不排队堆积。 */
@Composable
fun rememberGlassMessage(): (String) -> Unit {
    val hostState = LocalGlassSnackbar.current
    val scope = rememberCoroutineScope()
    return remember(hostState, scope) {
        { message: String ->
            scope.launch {
                hostState?.currentSnackbarData?.dismiss()
                hostState?.showSnackbar(message)
            }
        }
    }
}

@Composable
fun GlassSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(hostState = hostState, modifier = modifier) { data ->
        val shape = RoundedCornerShape(999.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .shadow(18.dp, shape, ambientColor = MindFlowMint.copy(alpha = 0.25f), spotColor = MindFlowMint.copy(alpha = 0.25f))
                .clip(shape)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.84f),
                            MindFlowMintSoft.copy(alpha = 0.80f),
                        ),
                    ),
                )
                .border(1.dp, MindFlowMint.copy(alpha = 0.35f), shape)
                .semantics { liveRegion = LiveRegionMode.Polite }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(MindFlowMint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                data.visuals.message,
                color = MindFlowText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
