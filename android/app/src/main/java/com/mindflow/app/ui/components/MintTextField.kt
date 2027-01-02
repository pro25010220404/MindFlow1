package com.mindflow.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextTertiary

/**
 * 弹窗/抽屉内使用的轻量输入框：
 * 浅灰填充、14dp 圆角、50dp 高度，聚焦时仅显示淡薄荷描边，避免默认 OutlinedTextField 显得笨重。
 */
@Composable
fun MintTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    // v11: 键盘类型/回车动作由调用方决定（搜索/下一步/完成），默认不改变旧行为
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        // v11: 读屏能念出字段用途，不只靠占位文字猜
        modifier = modifier.semantics { contentDescription = placeholder },
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        minLines = if (singleLine) 1 else minLines,
        textStyle = TextStyle(
            fontSize = 14.sp,
            lineHeight = 21.sp,
            color = MindFlowText,
        ),
        cursorBrush = SolidColor(MindFlowMint),
        interactionSource = interactionSource,
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (singleLine) Modifier.height(50.dp) else Modifier)
                    .background(Color(0xFFF2F6F5), RoundedCornerShape(14.dp))
                    .border(
                        width = 1.dp,
                        color = if (focused) MindFlowMint.copy(alpha = 0.45f) else Color(0x0A0A100E),
                        shape = RoundedCornerShape(14.dp),
                    )
                    .padding(
                        horizontal = 14.dp,
                        vertical = if (singleLine) 0.dp else 12.dp,
                    ),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
            ) {
                if (leading != null) {
                    leading()
                    Spacer(Modifier.width(8.dp))
                }
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            // v11: 占位不再叠透明度，三级色在浅灰填充上保持可读
                            color = MindFlowTextTertiary,
                            maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                            overflow = if (singleLine) TextOverflow.Ellipsis else TextOverflow.Clip,
                        )
                    }
                    innerTextField()
                }
            }
        },
    )
}
