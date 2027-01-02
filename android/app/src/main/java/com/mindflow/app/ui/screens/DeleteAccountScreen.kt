package com.mindflow.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindflow.app.ui.components.GlassAlertDialog
import com.mindflow.app.ui.components.MindFlowCard
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowRed
import com.mindflow.app.ui.theme.MindFlowSurface
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextSecondary
import com.mindflow.app.ui.theme.MindFlowTextTertiary

@Composable
fun DeleteAccountScreen() {
    var showConfirm by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            MindFlowCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = MindFlowRed,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("此操作不可恢复", color = MindFlowText, fontSize = 15.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "注销后，以下内容会被永久删除：",
                    color = MindFlowTextSecondary,
                    fontSize = 12.sp,
                )
                Spacer(Modifier.height(8.dp))
                listOf(
                    "账号资料与登录凭据",
                    "全部消息、任务与项目",
                    "AI 记忆与对话记录",
                    "已连接的设备与授权",
                ).forEach { line ->
                    Text("·  $line", color = MindFlowText, fontSize = 12.sp)
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { showConfirm = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MindFlowRed,
                        contentColor = Color.White,
                    ),
                ) {
                    Text("注销账号")
                }
                if (submitted) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "注销请求需要服务端确认；当前演示版本未执行真实删除。",
                        color = MindFlowTextTertiary,
                        fontSize = 11.sp,
                    )
                }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }

    if (showConfirm) {
        GlassAlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("确认注销账号？") },
            text = {
                Text(
                    "注销后会删除账号与全部本地数据，此操作不可恢复。",
                    color = MindFlowTextSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirm = false
                        submitted = true
                    },
                ) {
                    Text("确认注销", color = MindFlowRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) {
                    Text("取消", color = MindFlowTextSecondary)
                }
            },
            containerColor = Color(0xFFF3FAF6),
        )
    }
}
