package com.mindflow.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindflow.app.ui.Routes
import com.mindflow.app.ui.components.MindFlowCard
import com.mindflow.app.ui.components.MintSwitch
import com.mindflow.app.ui.theme.MindFlowLineSoft
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowSurfaceHigh
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextSecondary
import com.mindflow.app.ui.theme.MindFlowTextTertiary

@Composable
fun PrivacyScreen(onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    var improveModel by remember { mutableStateOf(false) }
    var recommend by remember { mutableStateOf(true) }
    var remoteCookie by remember { mutableStateOf(true) }

    fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
        runCatching { context.startActivity(intent) }
    }

    fun openNotificationSettings() {
        val intent = Intent("android.settings.APP_NOTIFICATION_SETTINGS").apply {
            putExtra("android.provider.extra.APP_PACKAGE", context.packageName)
        }
        runCatching { context.startActivity(intent) }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { GroupLabel("数据管理") }
        item {
            MindFlowCard {
                MenuRow(Icons.Outlined.Share, "已分享的对话", "查看你分享出去的对话记录") {
                    onNavigate(Routes.SHARED_CHATS)
                }
                MenuDivider()
                ToggleRow("帮助模型改进效果", "允许用脱敏样本改进回答质量", improveModel) {
                    improveModel = it
                }
                MenuDivider()
                ToggleRow("个性化内容推荐", "根据使用习惯调整建议内容", recommend) {
                    recommend = it
                }
                MenuDivider()
                ToggleRow("远程浏览器中的 Cookie", "允许在浏览网页时保留登录状态", remoteCookie) {
                    remoteCookie = it
                }
            }
        }

        item { GroupLabel("系统权限") }
        item {
            MindFlowCard {
                PermissionRow(Icons.Outlined.Mic, "麦克风权限") { openAppSettings() }
                MenuDivider()
                PermissionRow(Icons.Outlined.PhotoCamera, "相机权限") { openAppSettings() }
                MenuDivider()
                PermissionRow(Icons.Outlined.Image, "相册权限") { openAppSettings() }
                MenuDivider()
                PermissionRow(Icons.Outlined.LocationOn, "位置权限") { openAppSettings() }
                MenuDivider()
                PermissionRow(Icons.Outlined.Notifications, "推送通知") { openNotificationSettings() }
                MenuDivider()
                PermissionRow(Icons.Outlined.ContentPaste, "剪贴板权限") { openAppSettings() }
                MenuDivider()
                PermissionRow(Icons.Outlined.MoreHoriz, "更多权限") { openAppSettings() }
            }
        }

        item { GroupLabel("授权管理") }
        item {
            MindFlowCard {
                MenuRow(Icons.Outlined.VerifiedUser, "应用授权管理", "查看已授权的应用与设备") {
                    onNavigate(Routes.CONNECTIONS)
                }
                MenuDivider()
                MenuRow(Icons.Outlined.Public, "数据出境说明", "了解数据存储与传输位置") {
                    onNavigate(Routes.DATA_TRANSFER)
                }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }

}

@Composable
private fun GroupLabel(text: String) {
    Text(
        text,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = MindFlowTextSecondary,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 4.dp),
    )
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, color = MindFlowText)
            Text(subtitle, fontSize = 12.sp, lineHeight = 16.sp, color = MindFlowTextTertiary)
        }
        Spacer(Modifier.width(12.dp))
        MintSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun MenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(icon)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, color = MindFlowText)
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
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(icon)
        Spacer(Modifier.width(12.dp))
        Text(
            title,
            fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium,
            color = MindFlowText,
            modifier = Modifier.weight(1f),
        )
        Text("去设置", fontSize = 12.sp, color = MindFlowTextTertiary)
        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = MindFlowTextTertiary,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun IconTile(icon: ImageVector) {
    Box(
        Modifier
            .size(36.dp)
            .background(MindFlowMint.copy(alpha = 0.12f), RoundedCornerShape(11.dp))
            .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(11.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = MindFlowMint, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(color = MindFlowMint.copy(alpha = 0.10f), modifier = Modifier.padding(start = 48.dp))
}
