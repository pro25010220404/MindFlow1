package com.mindflow.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.vibrancy
import com.mindflow.app.data.model.SessionState
import com.mindflow.app.data.model.UserProfile
import com.mindflow.app.ui.screens.ApprovalsScreen
import com.mindflow.app.ui.screens.AssistantScreen
import com.mindflow.app.ui.screens.ChangePasswordScreen
import com.mindflow.app.ui.screens.DeleteAccountScreen
import com.mindflow.app.ui.screens.SimpleInfoScreen
import com.mindflow.app.ui.screens.DeliveryScreen
import com.mindflow.app.ui.screens.DevicesScreen
import com.mindflow.app.ui.screens.DwsSyncScreen
import com.mindflow.app.ui.screens.ExecutionScreen
import com.mindflow.app.ui.screens.LoginScreen
import com.mindflow.app.ui.screens.MessagesScreen
import com.mindflow.app.ui.screens.ProfileScreen
import com.mindflow.app.ui.screens.PrivacyScreen
import com.mindflow.app.ui.screens.ProjectDetailScreen
import com.mindflow.app.ui.screens.ProjectsScreen
import com.mindflow.app.ui.screens.SettingsScreen
import com.mindflow.app.ui.screens.TaskDetailScreen
import com.mindflow.app.ui.screens.TasksScreen
import com.mindflow.app.ui.screens.AgentCenterScreen
import com.mindflow.app.ui.screens.WelcomeScreen
import com.mindflow.app.ui.screens.WorkbenchScreen
import com.mindflow.app.ui.components.AmbientBackground
import com.mindflow.app.ui.components.GlassSnackbarHost
import com.mindflow.app.ui.components.LocalGlassSnackbar
import com.mindflow.app.ui.components.BrandLogo
import com.mindflow.app.ui.components.FlowSplash
import com.mindflow.app.ui.theme.GlassFill
import com.mindflow.app.ui.theme.GlassFillSoft
import com.mindflow.app.ui.theme.GlassFillStrong
import com.mindflow.app.ui.theme.GlassBorder
import com.mindflow.app.ui.theme.MindFlowBg
import com.mindflow.app.ui.theme.MindFlowGreen
import com.mindflow.app.ui.theme.MindFlowLineSoft
import com.mindflow.app.ui.theme.MindFlowMint
import com.mindflow.app.ui.theme.MindFlowText
import com.mindflow.app.ui.theme.MindFlowTextSecondary
import com.mindflow.app.ui.theme.MindFlowTextTertiary
import kotlinx.coroutines.launch

object Routes {
    const val ASSISTANT = "assistant"
    const val MESSAGES = "messages"
    const val TASKS = "tasks"
    const val PROFILE = "profile"
    const val WORKBENCH = "workbench"
    const val AGENT = "agent"

    const val TASK_DETAIL = "task/{taskId}"
    const val PROJECTS = "projects"
    const val PROJECT_DETAIL = "project/{projectId}"
    const val CONNECTIONS = "connections"
    const val DWS = "dws"
    const val APPROVALS = "approvals"
    const val EXECUTION = "execution"
    const val DELIVERY = "delivery"
    const val SETTINGS = "settings"
    const val PRIVACY = "privacy"
    const val CHANGE_PASSWORD = "settings/password"
    const val DELETE_ACCOUNT = "settings/delete-account"
    const val SHARED_CHATS = "settings/shared-chats"
    const val DATA_TRANSFER = "settings/data-transfer"

    val backRoutes = setOf(
        TASK_DETAIL,
        PROJECT_DETAIL,
        DWS,
        PRIVACY,
        PROFILE,
        CONNECTIONS,
        CHANGE_PASSWORD,
        DELETE_ACCOUNT,
        SHARED_CHATS,
        DATA_TRANSFER,
    )

    fun taskDetail(taskId: String) = "task/$taskId"
    fun projectDetail(projectId: String) = "project/$projectId"
}

private data class DrawerEntry(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

// v6：侧边栏只留干净的一级入口，不点开展开；
// 信息采集/个人中心/隐私/设备/运行中心全部归入设置页面内部。
private val drawerEntries = listOf(
    DrawerEntry(Routes.ASSISTANT, "助手", Icons.Outlined.AutoAwesome),
    DrawerEntry(Routes.TASKS, "任务", Icons.Outlined.Assignment),
    DrawerEntry(Routes.APPROVALS, "审批", Icons.Outlined.VerifiedUser),
    DrawerEntry(Routes.PROJECTS, "项目", Icons.Outlined.Folder),
    DrawerEntry(Routes.SETTINGS, "设置", Icons.Outlined.Settings),
)

@Composable
fun MindFlowApp() {
    var splashDone by rememberSaveable { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        AmbientBackground(Modifier.fillMaxSize())
        if (splashDone) {
            MindFlowContent()
        }
        AnimatedVisibility(
            visible = !splashDone,
            enter = EnterTransition.None,
            exit = fadeOut(tween(durationMillis = 200)),
        ) {
            FlowSplash(onFinished = { splashDone = true })
        }
    }
}

@Composable
private fun MindFlowContent() {
    val navController = rememberNavController()
    val viewModel: MindFlowViewModel = viewModel()
    val session by viewModel.session.collectAsStateWithLifecycle()

    when (session) {
        SessionState.Checking -> {
            SessionLoading()
            return
        }

        SessionState.LoggedOut -> {
            LoginScreen(viewModel = viewModel)
            return
        }

        is SessionState.LoggedIn -> Unit
    }

    val user = (session as SessionState.LoggedIn).user
    val allTasks by viewModel.tasks.collectAsStateWithLifecycle()
    val pendingDecisionCount = allTasks.count {
        it.status == com.mindflow.app.data.model.TaskStatus.WAITING_CONFIRMATION ||
            it.status == com.mindflow.app.data.model.TaskStatus.WAITING_REVIEW
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route ?: Routes.ASSISTANT
    val drawerProgress = remember { Animatable(0f) }
    val drawerVisible by remember {
        derivedStateOf { drawerProgress.value > 0.001f }
    }
    val scope = rememberCoroutineScope()
    var entered by rememberSaveable(user.id) { mutableStateOf(false) }

    val openDrawer: () -> Unit = {
        scope.launch {
            drawerProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 380f),
            )
        }
    }
    val closeDrawer: () -> Unit = {
        scope.launch {
            drawerProgress.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 1f, stiffness = 520f),
            )
        }
    }

    val navigate: (String) -> Unit = { target ->
        // 先切页面：抽屉收回的过程中就能看到新页面
        if (target == Routes.ASSISTANT) {
            // AI 对话作为根页面保留，返回时状态不丢
            navController.popBackStack(Routes.ASSISTANT, inclusive = false)
        } else {
            navController.navigate(target) {
                popUpTo(Routes.ASSISTANT)
                launchSingleTop = true
            }
        }
        closeDrawer()
    }

    BackHandler(enabled = drawerVisible) {
        closeDrawer()
    }

    // 设置内部的二级页面用入栈方式打开，返回时回到设置
    val pushNavigate: (String) -> Unit = { target ->
        navController.navigate(target) {
            launchSingleTop = true
        }
    }

    val openTask: (String) -> Unit = { taskId ->
        navController.navigate(Routes.taskDetail(taskId))
    }

    if (!entered) {
        WelcomeScreen(
            viewModel = viewModel,
            userName = user.displayName,
            onEnter = { entered = true },
        )
        return
    }

    val glassSnackbar = remember { SnackbarHostState() }

    Box(Modifier.fillMaxSize()) {
        // 页面层：抽屉打开时轻微缩小并右移，形成纵深
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = drawerProgress.value
                    val s = 1f - 0.045f * p
                    scaleX = s
                    scaleY = s
                    translationX = 22.dp.toPx() * p
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    shape = RoundedCornerShape(26.dp * p)
                    clip = p > 0.001f
                },
        ) {
        CompositionLocalProvider(LocalGlassSnackbar provides glassSnackbar) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { GlassSnackbarHost(glassSnackbar) },
            bottomBar = {
                if (route in BOTTOM_ROUTES) {
                    MindFlowBottomBar(
                        route = route,
                        pendingDecisionCount = pendingDecisionCount,
                        onNavigate = navigate,
                    )
                }
            },
            topBar = {
                MindFlowTopBar(
                    title = titleFor(route),
                    initial = user.displayInitial,
                    showBack = route in Routes.backRoutes,
                    onBack = { navController.popBackStack() },
                    onMenu = openDrawer,
                    onSearch = { navigate(Routes.MESSAGES) },
                )
            },
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = Routes.ASSISTANT,
                modifier = Modifier.padding(padding),
            ) {
                composable(Routes.ASSISTANT) {
                    AssistantScreen(viewModel = viewModel, onOpenTask = openTask, onNavigate = navigate)
                }
                composable(Routes.MESSAGES) {
                    MessagesScreen(viewModel = viewModel, onOpenTask = openTask, onNavigate = navigate)
                }
                composable(Routes.TASKS) {
                    TasksScreen(viewModel = viewModel, onOpenTask = openTask)
                }
                composable(Routes.PROFILE) {
                    ProfileScreen(viewModel = viewModel, onNavigate = pushNavigate)
                }
                composable(Routes.WORKBENCH) { WorkbenchScreen(viewModel = viewModel) }
                composable(Routes.AGENT) { AgentCenterScreen(viewModel = viewModel) }
                composable(Routes.TASK_DETAIL) { entry ->
                    TaskDetailScreen(
                        taskId = entry.arguments?.getString("taskId").orEmpty(),
                        viewModel = viewModel,
                    )
                }
                composable(Routes.PROJECTS) {
                    ProjectsScreen(
                        viewModel = viewModel,
                        onOpenProject = { projectId -> navController.navigate(Routes.projectDetail(projectId)) },
                    )
                }
                composable(Routes.PROJECT_DETAIL) { entry ->
                    ProjectDetailScreen(
                        projectId = entry.arguments?.getString("projectId").orEmpty(),
                        viewModel = viewModel,
                        onOpenTask = openTask,
                        onDeleted = { navController.popBackStack() },
                    )
                }
                composable(Routes.CONNECTIONS) { DevicesScreen(viewModel = viewModel) }
                composable(Routes.DWS) { DwsSyncScreen(viewModel = viewModel) }
                composable(Routes.APPROVALS) { ApprovalsScreen(viewModel = viewModel, onOpenTask = openTask) }
                composable(Routes.EXECUTION) { ExecutionScreen(viewModel = viewModel, onOpenTask = openTask) }
                composable(Routes.DELIVERY) { DeliveryScreen(viewModel = viewModel, onOpenTask = openTask) }
                composable(Routes.SETTINGS) { SettingsScreen(onNavigate = pushNavigate) }
                composable(Routes.PRIVACY) { PrivacyScreen(onNavigate = pushNavigate) }
                composable(Routes.CHANGE_PASSWORD) { ChangePasswordScreen() }
                composable(Routes.DELETE_ACCOUNT) { DeleteAccountScreen() }
                composable(Routes.SHARED_CHATS) {
                    SimpleInfoScreen(
                        title = "已分享的对话",
                        body = "当前没有已分享的对话。\n\n分享记录会在这里显示，你可以随时取消分享或删除链接。",
                    )
                }
                composable(Routes.DATA_TRANSFER) {
                    SimpleInfoScreen(
                        title = "数据出境说明",
                        body = "当前演示版本只使用本地 Mock 数据，不会上传到第三方服务。\n\n正式版本会在这里说明数据存储位置、传输范围与合规依据。",
                    )
                }
            }
        }
        }
        }

        // 抽屉未打开时不挂载任何覆盖层，避免拦截页面手势
        if (drawerVisible) {
            // 遮罩：随抽屉进度渐入
            Box(
                Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(Color.Black.copy(alpha = 0.30f * drawerProgress.value))
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { closeDrawer() },
            )

            Box(
                Modifier
                    .fillMaxHeight()
                    .width(300.dp)
                    .graphicsLayer {
                        translationX = -size.width * (1f - drawerProgress.value)
                    }
                    .clip(RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp)),
            ) {
                DrawerContent(
                    currentRoute = route,
                    user = user,
                    progress = { drawerProgress.value },
                    onNavigate = navigate,
                    onClose = closeDrawer,
                )
            }
        }
    }
}

@Composable
private fun DrawerContent(
    currentRoute: String,
    user: UserProfile,
    progress: () -> Float,
    onNavigate: (String) -> Unit,
    onClose: () -> Unit,
) {
    val backdrop = rememberLayerBackdrop()

    Box(
        Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp))
            .drawWithContent {
                drawContent()
                // 高光和面板使用同一个进度，滑动过程中完全同步
                val p = progress()
                val w = size.width
                val x = -w * 0.6f + w * 2.0f * p
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                        start = Offset(x - w * 0.35f, 0f),
                        end = Offset(x + w * 0.35f, size.height),
                    ),
                )
                // 右侧玻璃边缘高光
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.55f)),
                        startX = size.width - 2.dp.toPx(),
                        endX = size.width,
                    ),
                    topLeft = Offset(size.width - 2.dp.toPx(), 0f),
                    size = androidx.compose.ui.geometry.Size(2.dp.toPx(), size.height),
                )
            },
    ) {
        // 抽屉的乳白玻璃底层，供内部元素折射
        Box(
            Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop),
        ) {
            AmbientBackground(Modifier.fillMaxSize())
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.68f),
                                Color.White.copy(alpha = 0.46f),
                            ),
                        ),
                    ),
            )
        }

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(18.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandLogo(Modifier.size(36.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("MindFlow", style = MaterialTheme.typography.titleMedium, color = MindFlowText)
                    Text("个人 AI 助手", style = MaterialTheme.typography.labelSmall, color = MindFlowTextTertiary)
                }
                IconButton(onClick = onClose) {
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = "关闭菜单",
                        tint = MindFlowTextTertiary,
                    )
                }
            }
            Spacer(Modifier.height(22.dp))

            run {
                drawerEntries.forEach { entry ->
                    // v10: 工作区（助手/任务/审批/项目）与管理（设置）之间加细分隔，
                    // 高频与低频入口扫读时先分两组，不再逐行辨认；仍是一级入口、不展开
                    if (entry.route == Routes.SETTINGS) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .height(1.dp)
                                .background(MindFlowLineSoft),
                        )
                    }
                    val selected = currentRoute == entry.route
                    val itemShape = RoundedCornerShape(999.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (selected) {
                                    Modifier
                                        .drawBackdrop(
                                            backdrop = backdrop,
                                            shape = { itemShape },
                                            effects = {
                                                vibrancy()
                                                blur(14.dp.toPx())
                                            },
                                            onDrawSurface = {
                                                drawRect(MindFlowMint.copy(alpha = 0.30f))
                                            },
                                        )
                                        .border(1.dp, Color.White.copy(alpha = 0.70f), itemShape)
                                } else {
                                    Modifier
                                },
                            )
                            .semantics { this.selected = selected }
                            .clickable { onNavigate(entry.route) }
                            .padding(horizontal = 14.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            entry.icon,
                            contentDescription = entry.label,
                            tint = if (selected) MindFlowMint else MindFlowTextSecondary,
                            modifier = Modifier.size(21.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            entry.label,
                            color = if (selected) MindFlowText else MindFlowTextSecondary,
                            fontSize = 15.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                        if (selected) { // v9: 「当前」跟随实际选中页，原硬编码在助手行会说谎
                            Spacer(Modifier.weight(1f))
                            Text(
                                "当前",
                                color = if (selected) MindFlowMint.copy(alpha = 0.85f) else MindFlowTextTertiary,
                                fontSize = 11.sp,
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }

            Spacer(Modifier.weight(1f))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { RoundedCornerShape(22.dp) },
                        effects = {
                            vibrancy()
                            blur(14.dp.toPx())
                        },
                        onDrawSurface = { drawRect(Color.White.copy(alpha = 0.34f)) },
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.70f), RoundedCornerShape(22.dp))
                    .padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(6.dp).background(MindFlowGreen, CircleShape))
                    Spacer(Modifier.width(6.dp))
                    Text("已登录", color = MindFlowTextTertiary, fontSize = 11.sp)
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(32.dp).background(MindFlowMint, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(user.displayInitial, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(user.displayName, color = MindFlowText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Text("个人版", color = MindFlowTextTertiary, fontSize = 11.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { onNavigate(Routes.SETTINGS) }) {
                        Icon(
                            Icons.Outlined.Settings,
                            contentDescription = "设置",
                            tint = MindFlowTextSecondary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MindFlowTopBar(
    title: String,
    initial: String,
    showBack: Boolean,
    onBack: () -> Unit,
    onMenu: () -> Unit,
    onSearch: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .statusBarsPadding()
            .height(56.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // v5：侧边栏收纳全部功能，顶栏左侧液态玻璃圆形菜单键打开侧边栏；
        // 二级页面显示返回键。
        if (!showBack) {
            Box(
                Modifier
                    .size(44.dp) // v9: 菜单键补到 44dp 触控基线
                    .shadow(6.dp, CircleShape, ambientColor = Color(0x260E7C72), spotColor = Color(0x260E7C72))
                    .background(GlassFillStrong, CircleShape)
                    .border(1.dp, GlassBorder, CircleShape)
                    .clickable { onMenu() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Menu, contentDescription = "打开侧边栏", tint = MindFlowText, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
        }
        if (showBack) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "返回",
                    tint = MindFlowTextSecondary,
                )
            }
        }
        if (showBack) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MindFlowText,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.size(48.dp))
        } else {
            Column {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MindFlowText,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "批准前不执行 · 执行完你审核",
                    style = MaterialTheme.typography.labelSmall,
                    color = MindFlowTextTertiary,
                )
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onSearch) {
                Icon(
                    Icons.Outlined.Notifications,
                    contentDescription = "消息通知",
                    tint = MindFlowTextSecondary,
                    modifier = Modifier.size(19.dp),
                )
            }
            Box(
                Modifier
                    .size(30.dp)
                    .background(MindFlowMint, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(initial, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
            Spacer(Modifier.width(6.dp))
        }
    }
}

// v6：底栏只在四个重要一级页出现，二级页全屏沉浸
private val BOTTOM_ROUTES = setOf(
    Routes.ASSISTANT,
    Routes.TASKS,
    Routes.APPROVALS,
    Routes.PROJECTS,
)

private data class BottomEntry(val route: String, val label: String, val icon: ImageVector)

// v5：底栏只放重要入口，其余全部在侧边栏
private val bottomEntries = listOf(
    BottomEntry(Routes.ASSISTANT, "助手", Icons.Outlined.AutoAwesome),
    BottomEntry(Routes.TASKS, "任务", Icons.Outlined.Assignment),
    BottomEntry(Routes.APPROVALS, "审批", Icons.Outlined.VerifiedUser),
    BottomEntry(Routes.PROJECTS, "项目", Icons.Outlined.Folder),
)

@Composable
private fun MindFlowBottomBar(
    route: String,
    pendingDecisionCount: Int,
    onNavigate: (String) -> Unit,
) {
    // v5 悬浮液态玻璃胶囊底栏：半透明 + 白色高光描边 + 柔投影，
    // 选中态为薄荷玻璃高亮块，内容从底栏下方透出。
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp), // v16: 与对话框同边距20dp、收窄
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .shadow(18.dp, RoundedCornerShape(999.dp), ambientColor = Color(0x330E7C72), spotColor = Color(0x330E7C72))
                .clip(RoundedCornerShape(999.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.88f), Color.White.copy(alpha = 0.66f)),
                    ),
                )
                .border(1.dp, GlassBorder, RoundedCornerShape(999.dp))
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            bottomEntries.forEach { entry ->
                val selected = route == entry.route
                Column(
                    modifier = Modifier
                        .weight(1f) // v9: 四项等宽，窄屏不挤、热区均匀
                        .semantics { this.selected = selected }
                        .clip(RoundedCornerShape(999.dp))
                        .then(
                            if (selected) Modifier
                                .background(MindFlowMint.copy(alpha = 0.16f), RoundedCornerShape(999.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(999.dp))
                            else Modifier,
                        )
                        .clickable { onNavigate(entry.route) }
                        .heightIn(min = 44.dp)
                        .padding(horizontal = 8.dp, vertical = 6.dp), // v16: 只图标、收窄
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (entry.route == Routes.APPROVALS && pendingDecisionCount > 0) {
                        BadgedBox(badge = { Badge { Text("$pendingDecisionCount") } }) {
                            BottomEntryIcon(entry, selected)
                        }
                    } else {
                        BottomEntryIcon(entry, selected)
                    }
                }
            }
        }
    }
}


// v16: 助手图标 = AI 形象（一个圆 + 两个长胶囊眼睛），其余入口用线性图标
// v17: 总裁反馈图标里面不要灰——选中深薄荷圆+白眼睛，未选中浅薄荷圆+深薄荷眼睛，全程无灰
@Composable
private fun BottomEntryIcon(entry: BottomEntry, selected: Boolean) {
    val tint = if (selected) MindFlowMint else MindFlowTextTertiary
    if (entry.route == Routes.ASSISTANT) {
        Canvas(Modifier.size(24.dp)) {
            val r = size.minDimension / 2f
            drawCircle(
                color = if (selected) MindFlowMint else Color(0xFFCDEEE0),
                radius = r,
                center = center,
            )
            val ew = size.width * 0.11f
            val eh = size.height * 0.42f
            val dx = size.width * 0.16f
            listOf(center.x - dx, center.x + dx).forEach { x ->
                drawRoundRect(
                    color = if (selected) Color.White else MindFlowMint,
                    topLeft = Offset(x - ew / 2f, center.y - eh / 2f),
                    size = Size(ew, eh),
                    cornerRadius = CornerRadius(ew / 2f, ew / 2f),
                )
            }
        }
    } else {
        Icon(entry.icon, contentDescription = entry.label, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun SessionLoading() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MindFlowBg),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                strokeWidth = 2.dp,
                color = MindFlowMint,
            )
            Spacer(Modifier.height(12.dp))
            Text("正在恢复登录状态…", color = MindFlowTextTertiary, fontSize = 11.sp)
        }
    }
}

private fun titleFor(route: String): String = when (route) {
    Routes.ASSISTANT -> "MindFlow"
    Routes.MESSAGES -> "消息"
    Routes.TASKS -> "任务"
    Routes.PROFILE -> "我的"
    Routes.WORKBENCH -> "工作台"
    Routes.AGENT -> "Agent 中心"
    Routes.TASK_DETAIL -> "待办详情"
    Routes.PROJECTS -> "项目管理"
    Routes.PROJECT_DETAIL -> "项目详情"
    Routes.CONNECTIONS -> "连接管理"
    Routes.DWS -> "钉钉消息采集"
    Routes.APPROVALS -> "审批"
    Routes.EXECUTION -> "执行跟踪"
    Routes.DELIVERY -> "结果审核"
    Routes.SETTINGS -> "设置"
    Routes.PRIVACY -> "隐私与权限"
    Routes.CHANGE_PASSWORD -> "修改密码"
    Routes.DELETE_ACCOUNT -> "注销账号"
    Routes.SHARED_CHATS -> "已分享的对话"
    Routes.DATA_TRANSFER -> "数据出境说明"
    else -> "MindFlow"
}
