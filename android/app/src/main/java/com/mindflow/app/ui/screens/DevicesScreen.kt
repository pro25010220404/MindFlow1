package com.mindflow.app.ui.screens

import android.content.Context
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindflow.app.data.model.DeviceInfo
import com.mindflow.app.data.model.DeviceKind
import com.mindflow.app.data.model.DeviceStatus
import com.mindflow.app.service.MindFlowNotificationListener
import com.mindflow.app.ui.MindFlowViewModel
import com.mindflow.app.ui.components.GlassOutlinedButton
import com.mindflow.app.ui.components.MintSwitch
import com.mindflow.app.ui.components.*
import com.mindflow.app.ui.theme.*
import com.mindflow.app.util.formatDateTime
import com.mindflow.app.util.timeAgo
import java.time.Instant

@Composable
fun DevicesScreen(viewModel: MindFlowViewModel) {
    val devices by viewModel.devices.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val accessEnabled = rememberNotificationAccess()
    val prefs = remember {
        context.getSharedPreferences(MindFlowNotificationListener.PREFS, Context.MODE_PRIVATE)
    }

    var collectionEnabled by remember {
        mutableStateOf(
            prefs.getBoolean(MindFlowNotificationListener.KEY_COLLECTION_ENABLED, true),
        )
    }
    var packages by remember {
        mutableStateOf(
            prefs.getStringSet(
                MindFlowNotificationListener.KEY_PACKAGES,
                MindFlowNotificationListener.DEFAULT_PACKAGES,
            ) ?: MindFlowNotificationListener.DEFAULT_PACKAGES,
        )
    }
    var uploadRaw by remember { mutableStateOf(false) }
    var autoOverrideMemory by remember { mutableStateOf(false) }
    val lastReceivedAt = prefs.getLong(MindFlowNotificationListener.KEY_LAST_RECEIVED_AT, 0L)

    val apps = listOf(
        Triple("dingtalk", "钉钉", "com.alibaba.android.rimet"),
        Triple("github", "GitHub", "com.github.android"),
    )

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            MindFlowCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (accessEnabled) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = if (accessEnabled) MindFlowGreen else MindFlowAmber,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (accessEnabled) "系统通知访问已授权" else "系统通知访问未授权",
                            style = MaterialTheme.typography.titleMedium,
                            color = MindFlowText,
                        )
                        Text(
                            if (lastReceivedAt > 0) {
                                "最近采集：${formatDateTime(Instant.ofEpochMilli(lastReceivedAt).toString())}"
                            } else {
                                "仅在你授权后读取白名单应用的通知"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MindFlowTextTertiary,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { MindFlowNotificationListener.openSystemSettings(context) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MindFlowCyan,
                            contentColor = Color.White,
                        ),
                    ) { Text(if (accessEnabled) "管理系统授权" else "去开启授权") }
                    GlassOutlinedButton(
                        onClick = {
                            collectionEnabled = !collectionEnabled
                            prefs.edit()
                                .putBoolean(MindFlowNotificationListener.KEY_COLLECTION_ENABLED, collectionEnabled)
                                .apply()
                        },
                    ) {
                        Text(if (collectionEnabled) "暂停采集" else "恢复采集")
                    }
                }
            }
        }

        devices.forEach { device ->
            item(key = device.id) { DeviceCard(device) }
        }

        item {
            MindFlowCard {
                SectionTitle("采集范围", "只处理用户明确授权且系统允许访问的通知。")
                Spacer(Modifier.height(4.dp))
                apps.forEach { (id, label, packageName) ->
                    val enabled = packageName in packages
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .padding(start = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(label, style = MaterialTheme.typography.bodyMedium, color = MindFlowText)
                            Text(
                                when (id) {
                                    "dingtalk" -> "仅读取授权群的消息摘要；链接与附件只保留元数据"
                                    else -> "Issue、Pull Request 与被 @ 的提交通知"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MindFlowTextTertiary,
                            )
                        }
                        MintSwitch(
                            checked = enabled && collectionEnabled,
                            enabled = collectionEnabled,
                            onCheckedChange = { checked ->
                                val updated = if (checked) packages + packageName else packages - packageName
                                packages = updated
                                prefs.edit()
                                    .putStringSet(
                                        MindFlowNotificationListener.KEY_PACKAGES,
                                        updated.toMutableSet(),
                                    )
                                    .apply()
                            },
                        )
                    }
                }
                Text(
                    "金融与验证码类通知默认在端侧脱敏；你可以随时暂停采集或删除事件。",
                    style = MaterialTheme.typography.labelSmall,
                    color = MindFlowTextTertiary,
                )
            }
        }

        item {
            MindFlowCard {
                SectionTitle("执行安全策略", "默认最小权限，高风险开关受策略锁定。")
                Spacer(Modifier.height(4.dp))
                SecurityRow("高风险操作二次确认", "push / 合并 / 部署必须再次确认", true, locked = true)
                SecurityRow("允许自动推送远程", "默认关闭，开启会显著扩大影响范围", false, locked = true)
                SecurityRow(
                    "上传通知原文",
                    "默认关闭；只上传端侧脱敏后的结构化事件",
                    uploadRaw,
                    onToggle = { uploadRaw = it },
                )
                SecurityRow(
                    "允许记忆自动覆盖",
                    "默认关闭；冲突记忆必须由你确认后更新",
                    autoOverrideMemory,
                    onToggle = { autoOverrideMemory = it },
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MindFlowGreen.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = MindFlowGreen, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "策略由 Permission Engine 统一执行；手机、云端与 Worker 不能各自绕过。",
                        style = MaterialTheme.typography.labelSmall,
                        color = MindFlowTextSecondary,
                    )
                }
            }
        }

        item {
            MindFlowCard {
                SectionTitle("安全审计", "只读记录，保留认证、授权与高风险操作拦截。")
                Spacer(Modifier.height(8.dp))
                Text(
                    "暂无审计记录。设备认证、授权变更与高风险操作拦截发生后，会如实记录在这里。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MindFlowTextTertiary,
                )
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun DeviceCard(device: DeviceInfo) {
    MindFlowCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(36.dp)
                    .background(
                        when (device.kind) {
                            DeviceKind.ANDROID -> MindFlowCyan.copy(alpha = 0.12f)
                            DeviceKind.CLOUD -> MindFlowViolet.copy(alpha = 0.12f)
                            DeviceKind.WORKER -> MindFlowGreen.copy(alpha = 0.12f)
                        },
                        RoundedCornerShape(11.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    when (device.kind) {
                        DeviceKind.ANDROID -> Icons.Outlined.Smartphone
                        DeviceKind.CLOUD -> Icons.Outlined.Cloud
                        DeviceKind.WORKER -> Icons.Outlined.Computer
                    },
                    contentDescription = null,
                    tint = when (device.kind) {
                        DeviceKind.ANDROID -> MindFlowCyan
                        DeviceKind.CLOUD -> MindFlowViolet
                        DeviceKind.WORKER -> MindFlowGreen
                    },
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(device.name, style = MaterialTheme.typography.titleMedium, color = MindFlowText)
                Text(
                    device.version,
                    style = MaterialTheme.typography.labelSmall,
                    color = MindFlowTextTertiary,
                    fontFamily = FontFamily.Monospace,
                )
            }
            Chip(
                device.status.label,
                when (device.status) {
                    DeviceStatus.ONLINE -> MindFlowGreen
                    DeviceStatus.BUSY -> MindFlowCyan
                    DeviceStatus.OFFLINE -> MindFlowTextTertiary
                },
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(device.detail, style = MaterialTheme.typography.bodySmall, color = MindFlowTextTertiary)
        Spacer(Modifier.height(8.dp))
        device.metrics.forEach { metric ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(metric.label, color = MindFlowTextTertiary, fontSize = 11.sp, modifier = Modifier.width(64.dp))
                LinearProgressIndicator(
                    progress = { metric.percent / 100f },
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp),
                    color = when (device.kind) {
                        DeviceKind.ANDROID -> MindFlowCyan
                        DeviceKind.CLOUD -> MindFlowViolet
                        DeviceKind.WORKER -> MindFlowGreen
                    },
                    trackColor = MindFlowLine,
                )
                Spacer(Modifier.width(8.dp))
                Text(metric.value, color = MindFlowTextSecondary, fontSize = 11.sp)
            }
            Spacer(Modifier.height(4.dp))
        }
        Text(
            "最近心跳 ${timeAgo(device.lastSeen)} · 主动连接，不暴露公网执行端口",
            style = MaterialTheme.typography.labelSmall,
            color = MindFlowTextTertiary,
        )
    }
}

@Composable
private fun SecurityRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    locked: Boolean = false,
    onToggle: (Boolean) -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(start = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.bodyMedium, color = MindFlowText)
                if (locked) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = MindFlowTextTertiary, modifier = Modifier.size(12.dp))
                }
            }
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MindFlowTextTertiary)
        }
        MintSwitch(
            checked = checked,
            enabled = !locked,
            onCheckedChange = onToggle,
        )
    }
}

@Composable
private fun AuditLine(title: String, detail: String, tint: androidx.compose.ui.graphics.Color) {
    Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .padding(top = 5.dp)
                .size(5.dp)
                .background(tint, RoundedCornerShape(999.dp)),
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, style = MaterialTheme.typography.bodySmall, color = MindFlowTextSecondary)
            Text(detail, style = MaterialTheme.typography.labelSmall, color = MindFlowTextTertiary)
        }
    }
}
