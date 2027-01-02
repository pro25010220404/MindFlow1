package com.mindflow.app.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Summarize
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindflow.app.ui.Routes
import com.mindflow.app.ui.components.MindFlowCard
import com.mindflow.app.ui.components.MintSwitch
import com.mindflow.app.ui.theme.MindFlowLineSoft
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowSurface
import com.mindflow.app.ui.theme.MindFlowSurfaceHigh
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextSecondary
import com.mindflow.app.ui.theme.MindFlowTextTertiary

@Composable
fun SettingsScreen(onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    val version = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "0.1.0"
    }

    // v9: 开关持久化到本地（前端层 SharedPreferences，不改后端接口），
    // 原 remember 离页即重置，等于配置形同虚设。
    val prefs = remember(context) {
        context.getSharedPreferences("mindflow_ui_settings", android.content.Context.MODE_PRIVATE)
    }
    var autoExtract by remember { mutableStateOf(prefs.getBoolean("auto_extract", true)) }
    var useMemory by remember { mutableStateOf(prefs.getBoolean("use_memory", true)) }
    var dailyBrief by remember { mutableStateOf(prefs.getBoolean("daily_brief", true)) }

    fun openNotificationSettings() {
        val intent = Intent("android.settings.APP_NOTIFICATION_SETTINGS").apply {
            putExtra("android.provider.extra.APP_PACKAGE", context.packageName)
        }
        runCatching { context.startActivity(intent) }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            MindFlowCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(Routes.PROFILE) }
                        .heightIn(min = 56.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .background(MindFlowMint, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("我", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("个人中心", fontSize = 15.sp, lineHeight = 20.sp, color = MindFlowText, fontWeight = FontWeight.Medium)
                        Text("个人版", fontSize = 12.sp, lineHeight = 16.sp, color = MindFlowTextTertiary)
                    }
                    Text("管理", fontSize = 12.sp, color = MindFlowTextSecondary)
                    Icon(
                        Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = MindFlowTextTertiary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        item { GroupLabel("AI 与对话") }
        item {
            MindFlowCard {
                ToggleRow(Icons.Outlined.Assignment, "自动提取任务", "从消息中识别待办，先确认再创建", autoExtract) {
                    autoExtract = it
                    prefs.edit().putBoolean("auto_extract", it).apply()
                }
                MenuDivider()
                ToggleRow(Icons.Outlined.Memory, "使用项目记忆", "让 AI 参考历史决策和项目上下文", useMemory) {
                    useMemory = it
                    prefs.edit().putBoolean("use_memory", it).apply()
                }
                MenuDivider()
                ToggleRow(Icons.Outlined.Summarize, "自动生成每日总结", "每天 21:00 自动生成当天摘要", dailyBrief) {
                    dailyBrief = it
                    prefs.edit().putBoolean("daily_brief", it).apply()
                }
            }
        }

        item { GroupLabel("信息采集与连接") }
        item {
            MindFlowCard {
                MenuRow(Icons.Outlined.Link, "设备与连接", "通知授权、钉钉、飞书与同步状态") {
                    onNavigate(Routes.CONNECTIONS)
                }
                MenuDivider()
                MenuRow(Icons.Outlined.Sync, "钉钉消息采集", "选择群聊自动同步，识别任务与重要信息") {
                    onNavigate(Routes.DWS)
                }
                MenuDivider()
                MenuRow(Icons.Outlined.Notifications, "通知设置", "前往系统设置管理消息提醒") {
                    openNotificationSettings()
                }
            }
        }


        item { GroupLabel("运行中心") }
        item {
            MindFlowCard {
                MenuRow(Icons.Outlined.Dashboard, "工作台", "今日概览、待处理与运行状态") {
                    onNavigate(Routes.WORKBENCH)
                }
                MenuDivider()
                MenuRow(Icons.Outlined.SmartToy, "Agent 中心", "AI 员工、模型与执行能力") {
                    onNavigate(Routes.AGENT)
                }
                MenuDivider()
                MenuRow(Icons.Outlined.PlayArrow, "执行跟踪", "正在执行的任务与实时进度") {
                    onNavigate(Routes.EXECUTION)
                }
                MenuDivider()
                MenuRow(Icons.Outlined.CheckCircle, "结果审核", "AI 交付成果，审核后才算完成") {
                    onNavigate(Routes.DELIVERY)
                }
                MenuDivider()
                MenuRow(Icons.Outlined.ChatBubbleOutline, "消息", "钉钉 / 飞书 / Git 汇入的消息") {
                    onNavigate(Routes.MESSAGES)
                }
            }
        }

        item { GroupLabel("隐私与关于") }
        item {
            MindFlowCard {
                InfoRow(Icons.Outlined.Info, "版本", version)
                MenuDivider()
                MenuRow(Icons.Outlined.Lock, "隐私与权限", "数据管理、系统权限与授权") {
                    onNavigate(Routes.PRIVACY)
                }
            }
        }

        item { Spacer(Modifier.height(4.dp)) }
    }
}

@Composable
private fun GroupLabel(text: String) {
    Text(
        text,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold, // v9: 分组标签升一档层级，扫读先找到域
        color = MindFlowTextSecondary,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 4.dp),
    )
}

@Composable
private fun ToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingsIconTile(icon)
        Spacer(Modifier.width(12.dp))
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
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingsIconTile(icon)
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 15.sp, lineHeight = 20.sp, color = MindFlowText, modifier = Modifier.weight(1f))
        Text(value, fontSize = 12.sp, color = MindFlowTextSecondary)
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(color = MindFlowMint.copy(alpha = 0.10f), modifier = Modifier.padding(start = 48.dp))
}

// v16: 设置图标砖统一风格（36dp 薄荷底 + 18dp 线性图标）
@Composable
private fun SettingsIconTile(icon: ImageVector) {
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
