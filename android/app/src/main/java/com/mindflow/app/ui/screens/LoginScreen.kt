package com.mindflow.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindflow.app.ui.MindFlowViewModel
import com.mindflow.app.ui.components.MascotAvatar
import com.mindflow.app.ui.theme.MindFlowInk
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowRed
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextSecondary
import com.mindflow.app.ui.theme.MindFlowTextTertiary

/**
 * 登录 / 注册。认证成功后由 MindFlowApp 切换到 Welcome 与主界面。
 * 后端契约见 docs/api/API_CONVENTIONS.md §8。
 *
 * 手机号会作为 username 提交（后端用户名规则允许 11 位数字），密码仍由后端校验；
 * 短信验证码登录需要后端新增接口，目前未接入。
 *
 * 视觉：上方亮色渐变区承载拟人化 AI 吉祥物（仅登录页使用 MascotAvatar），
 * 下方白色圆角卡片覆盖吉祥物底部，表单与黑色胶囊按钮位于卡片内。
 */
@Composable
fun LoginScreen(viewModel: MindFlowViewModel) {
    val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()

    var registerMode by remember { mutableStateOf(false) }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordConfirm by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    fun switchMode() {
        registerMode = !registerMode
        localError = null
        viewModel.clearAuthError()
    }

    fun submit() {
        localError = null
        viewModel.clearAuthError()
        val normalized = phone.trim()
        val digitsOnly = normalized.isNotEmpty() && normalized.all { it.isDigit() }
        if (digitsOnly && normalized.length != 11) {
            localError = "请输入 11 位手机号"
            return
        }
        if (!digitsOnly && normalized.length !in 3..30) {
            localError = "用户名需为 3–30 个字符"
            return
        }
        if (password.isEmpty()) {
            localError = "请输入密码"
            return
        }
        if (registerMode) {
            if (password.length < 8) {
                localError = "密码至少 8 个字符"
                return
            }
            if (password != passwordConfirm) {
                localError = "两次输入的密码不一致"
                return
            }
            viewModel.register(
                username = normalized,
                email = "",
                password = password,
                passwordConfirm = passwordConfirm,
                displayName = displayName,
            )
        } else {
            viewModel.login(normalized, password)
        }
    }

    val errorText = localError ?: authError

    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, tween(460))
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .imePadding()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFF3FBF6), Color(0xFFE2F4EA)),
                ),
            ),
    ) {
        val heroHeight = maxHeight * 0.36f
        val sheetHeight = maxHeight * 0.68f
        val sheetTop = maxHeight - sheetHeight
        val sheetShape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
        val mascotSize = (heroHeight * 0.78f).coerceIn(180.dp, 240.dp)
        // 水珠整体下沉，底部被白色卡片多遮挡一些（脸部完整可见）
        val mascotBottom = sheetTop + 60.dp
        val mascotTop = (mascotBottom - mascotSize).coerceAtLeast(44.dp)
        val density = LocalDensity.current

        // 顶部背景：与系统背景同色系的浅薄荷 + 浅蓝渐变（延伸到卡片圆角后面）
        Box(
            Modifier
                .fillMaxWidth()
                .height(heroHeight + 40.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFCBEDE6),
                            Color(0xFFDEF1F2),
                            Color(0xFFF2F9F8),
                        ),
                    ),
                ),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x99A9EFE4), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.08f),
                        radius = size.width * 0.85f,
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.88f, size.height * 0.08f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x77BBD8F5), Color.Transparent),
                        center = Offset(size.width * 0.06f, size.height * 0.55f),
                        radius = size.width * 0.75f,
                    ),
                    radius = size.width * 0.75f,
                    center = Offset(size.width * 0.06f, size.height * 0.55f),
                )
            }
        }

        // 拟人化 AI 吉祥物（仅登录页）
        MascotAvatar(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset { androidx.compose.ui.unit.IntOffset(0, with(density) { mascotTop.roundToPx() }) }
                .graphicsLayer {
                    alpha = entrance.value
                    translationY = (1f - entrance.value) * 40f
                },
            avatarSize = mascotSize,
            greeting = if (registerMode) "Hi~" else "Hello",
        )

        // 白色圆角卡片
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(sheetHeight)
                .shadow(
                    elevation = 20.dp,
                    shape = sheetShape,
                    ambientColor = Color(0x14000000),
                    spotColor = Color(0x14000000),
                )
                .background(Color(0xFFF3FAF6).copy(alpha = 0.84f), sheetShape)
                .graphicsLayer {
                    alpha = entrance.value
                    translationY = (1f - entrance.value) * 32f
                }
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(top = 32.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "MindFlow · 你的 AI 伙伴",
                fontSize = 12.sp,
                color = MindFlowTextTertiary,
                letterSpacing = 0.6.sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (registerMode) "很高兴认识你" else "欢迎回来",
                fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MindFlowText,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (registerMode) {
                    "用手机号创建账号，对话与记忆会按账号保存"
                } else {
                    "用手机号登录，继续你的对话、任务与记忆"
                },
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = MindFlowTextTertiary,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
            ) {
                AuthField(
                    value = phone,
                    onValueChange = { phone = it },
                    placeholder = "手机号 / 用户名",
                    imeAction = ImeAction.Next,
                    leading = { FieldIcon(Icons.Outlined.Phone) },
                )
                Spacer(Modifier.height(12.dp))
                AuthField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = if (registerMode) "设置密码（至少 8 位）" else "密码",
                    // v11: 登录模式回车直接提交（忙碌时守卫防重复），注册模式继续下一步
                    imeAction = if (registerMode) ImeAction.Next else ImeAction.Done,
                    onImeDone = { if (!authBusy) submit() },
                    password = true,
                    leading = { FieldIcon(Icons.Outlined.Lock) },
                )

                if (registerMode) {
                    Spacer(Modifier.height(12.dp))
                    AuthField(
                        value = passwordConfirm,
                        onValueChange = { passwordConfirm = it },
                        placeholder = "确认密码",
                        imeAction = ImeAction.Next,
                        password = true,
                        leading = { FieldIcon(Icons.Outlined.Lock) },
                    )
                    Spacer(Modifier.height(12.dp))
                    AuthField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        placeholder = "昵称（可选）",
                        imeAction = ImeAction.Done,
                        onImeDone = { if (!authBusy) submit() },
                    )
                }

                if (!errorText.isNullOrBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        com.mindflow.app.ui.components.friendlyError(errorText),
                        color = MindFlowRed,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MindFlowRed.copy(alpha = 0.09f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }

                Spacer(Modifier.height(22.dp))

                Button(
                    onClick = { submit() },
                    enabled = !authBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MindFlowInk,
                        contentColor = Color.White,
                        disabledContainerColor = MindFlowInk.copy(alpha = 0.35f),
                        disabledContentColor = Color.White.copy(alpha = 0.7f),
                    ),
                ) {
                    if (authBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White,
                        )
                        Spacer(Modifier.size(8.dp))
                        Text("请稍候…", fontWeight = FontWeight.Medium)
                    } else {
                        Text(
                            if (registerMode) "创建账号" else "登录",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                TextButton(
                    onClick = { switchMode() },
                    enabled = !authBusy,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text(
                        if (registerMode) "已有账号？去登录" else "还没有账号？用手机号注册",
                        color = MindFlowTextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }

                TextButton(
                    onClick = { viewModel.enterLocalDemo() },
                    enabled = !authBusy,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text(
                        "暂不连接后端 · 本地体验",
                        color = MindFlowMint,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                "密码只发送到 MindFlow 后端；令牌使用 Android Keystore 加密保存在本机。",
                color = MindFlowTextTertiary,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun FieldIcon(icon: ImageVector) {
    Icon(
        icon,
        contentDescription = null,
        tint = MindFlowTextTertiary,
        modifier = Modifier
            .padding(start = 4.dp, end = 2.dp)
            .size(18.dp),
    )
}

@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    password: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Default,
    onImeDone: (() -> Unit)? = null,
) {
    var revealed by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = MindFlowTextTertiary, fontSize = 13.sp) },
        singleLine = true,
        // v11: 密码框弹密码键盘、账号框关自动纠错，键盘右下角动作与流程一致
        keyboardOptions = KeyboardOptions(
            keyboardType = if (password) KeyboardType.Password else KeyboardType.Text,
            autoCorrectEnabled = !password,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(onDone = { onImeDone?.invoke() }),
        leadingIcon = leading,
        visualTransformation = if (password && !revealed) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        trailingIcon = if (password) {
            {
                IconButton(onClick = { revealed = !revealed }) {
                    Icon(
                        if (revealed) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (revealed) "隐藏密码" else "显示密码",
                        tint = MindFlowTextTertiary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        } else {
            null
        },
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MindFlowMint.copy(alpha = 0.45f),
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = Color(0xFFF1F6F4),
            unfocusedContainerColor = Color(0xFFF4F7F6),
            cursorColor = MindFlowMint,
            focusedTextColor = MindFlowText,
            unfocusedTextColor = MindFlowText,
        ),
    )
}
