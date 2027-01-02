package com.mindflow.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.mindflow.app.ui.theme.MintGradientBottom
import com.mindflow.app.ui.theme.MintGradientMid
import com.mindflow.app.ui.theme.MintGradientTop

/**
 * v15 背景：浅薄荷渐变 + 同色系柔光团（左上白光、右中浅薄荷、左下微薄荷）。
 * 总裁反馈 v13/v14 背景太深：渐变与光团整体调浅、降 alpha，清透高级；
 * 液态玻璃层次靠卡片边缘高光与柔投影定义，不再靠加深背景衬托。仍单色系不花哨。
 */
@Composable
fun AmbientBackground(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawRect(
            Brush.verticalGradient(
                colors = listOf(MintGradientTop, MintGradientMid, MintGradientBottom),
                startY = 0f,
                endY = size.height,
            ),
        )
        fun blob(cx: Float, cy: Float, r: Float, color: Color) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color, Color.Transparent),
                    center = Offset(cx, cy),
                    radius = r,
                ),
                radius = r,
                center = Offset(cx, cy),
            )
        }
        blob(size.width * 0.88f, -size.height * 0.04f, size.width * 0.95f, Color.White.copy(alpha = 0.65f))
        blob(size.width * 1.05f, size.height * 0.42f, size.width * 0.85f, Color(0xFF9ADCC0).copy(alpha = 0.20f))
        blob(-size.width * 0.15f, size.height * 0.92f, size.width * 0.95f, Color(0xFF7CCDB0).copy(alpha = 0.14f))
        blob(size.width * 0.25f, size.height * 0.18f, size.width * 0.6f, Color(0xFFCDEEDD).copy(alpha = 0.35f))
    }
}
