package com.mindflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindflow.app.data.model.SessionState
import com.mindflow.app.ui.MindFlowViewModel
import com.mindflow.app.ui.Routes
import com.mindflow.app.ui.components.GlassAlertDialog
import com.mindflow.app.ui.components.MindFlowCard
import com.mindflow.app.ui.theme.MindFlowLineSoft
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowRed
import com.mindflow.app.ui.theme.MindFlowSurfaceHigh
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextSecondary
import com.mindflow.app.ui.theme.MindFlowTextTertiary

@Composable
fun ProfileScreen(
    viewModel: MindFlowViewModel,
    onNavigate: (String) -> Unit,
) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val user = (session as? SessionState.LoggedIn)?.user
    var infoText by remember { mutableStateOf<String?>(null) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            MindFlowCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(size = 40.dp, initial = user?.displayInitial ?: "M")
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            user?.displayName ?: "未登录",
                            fontSize = 15.sp,
                            color = MindFlowText,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            user?.let { "个人版 · @${it.username}" } ?: "个人版",
                            fontSize = 12.sp, lineHeight = 16.sp,
                            color = MindFlowTextTertiary,
                        )
                    }
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = "当前账号",
                        tint = MindFlowMint,
                        modifier = Modifier.size(20.dp),
                    )
                }
                MenuDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { infoText = "多账号切换将在后续版本开放。" }
                        .heightIn(min = 56.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .background(MindFlowMint.copy(alpha = 0.12f), RoundedCornerShape(11.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.Add,
                            contentDescription = null,
                            tint = MindFlowTextSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("添加账号", fontSize = 15.sp, lineHeight = 20.sp, color = MindFlowText, modifier = Modifier.weight(1f))
                    Icon(
                        Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = MindFlowTextTertiary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        item {
            MindFlowCard {
                MenuRow(Icons.Outlined.Person, "个人资料", "头像、昵称与使用信息") {
                    infoText = "编辑资料将在后续版本开放。"
                }
            }
        }

        item {
            MindFlowCard {
                ValueRow(Icons.Outlined.Email, "邮箱", user?.email ?: "未绑定")
            }
        }

        item {
            MindFlowCard {
                MenuRow(Icons.Outlined.Link, "登录设备管理", "查看已登录设备") {
                    onNavigate(Routes.CONNECTIONS)
                }
                MenuDivider()
                MenuRow(Icons.Outlined.VerifiedUser, "授权管理", "查看已授权应用") {
                    onNavigate(Routes.PRIVACY)
                }
            }
        }

        item {
            MindFlowCard {
                MenuRow(Icons.Outlined.Lock, "修改密码", "定期更换密码，保护账号安全") {
                    onNavigate(Routes.CHANGE_PASSWORD)
                }
                MenuDivider()
                MenuRow(Icons.Outlined.ErrorOutline, "注销账号", "删除账号与全部本地数据", danger = true) {
                    onNavigate(Routes.DELETE_ACCOUNT)
                }
                MenuDivider()
                MenuRow(Icons.AutoMirrored.Outlined.Logout, "退出登录", "退出当前账号", danger = true) {
                    showLogoutConfirm = true
                }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }

    if (showLogoutConfirm) {
        GlassAlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("退出登录") },
            text = { Text("退出后需要重新登录才能继续使用。", color = MindFlowTextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirm = false
                        viewModel.logout()
                    },
                ) {
                    Text("退出", color = MindFlowRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text("取消", color = MindFlowTextSecondary)
                }
            },
        )
    }

    infoText?.let { text ->
        GlassAlertDialog(
            onDismissRequest = { infoText = null },
            title = { Text("提示") },
            text = { Text(text, color = MindFlowTextSecondary) },
            confirmButton = {
                TextButton(onClick = { infoText = null }) {
                    Text("知道了", color = MindFlowMint)
                }
            },
        )
    }
}

@Composable
private fun Avatar(size: androidx.compose.ui.unit.Dp, initial: String) {
    Box(
        Modifier
            .size(size)
            .background(MindFlowMint, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(initial, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    danger: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(36.dp)
                .background(MindFlowMint.copy(alpha = 0.12f), RoundedCornerShape(11.dp))
                .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (danger) MindFlowRed else MindFlowMint,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium,
                color = if (danger) MindFlowRed else MindFlowText,
            )
            Text(subtitle, fontSize = 12.sp, lineHeight = 16.sp, color = MindFlowTextTertiary)
        }
        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = MindFlowTextTertiary,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun ValueRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(36.dp)
                .background(MindFlowMint.copy(alpha = 0.12f), RoundedCornerShape(11.dp))
                .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MindFlowMint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 15.sp, lineHeight = 20.sp, color = MindFlowText, modifier = Modifier.weight(1f))
        Text(value, fontSize = 12.sp, color = MindFlowTextSecondary)
    }
}

@Composable
private fun MenuDivider() {
    // v14：分割线缩进 48dp 对齐文字列（图标砖36+gap12），不再通栏
    HorizontalDivider(color = MindFlowMint.copy(alpha = 0.10f), modifier = Modifier.padding(start = 48.dp))
}
