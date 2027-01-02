package com.mindflow.app.ui.theme

import androidx.compose.ui.graphics.Color

// 苹果式极简：浅灰底 + 纯白卡 + 墨色文字，深薄荷主强调，珊瑚辅助（品牌色不变）
val MindFlowBg = Color(0xFFF5F5F7)
val MindFlowSurface = Color(0xFFFFFFFF)
val MindFlowSurfaceHigh = Color(0xFFECECF0)
val MindFlowLine = Color(0xFFD2D2D7)
val MindFlowLineSoft = Color(0xFFE8E8ED)
val MindFlowText = Color(0xFF1D1D1F)
val MindFlowTextSecondary = Color(0xFF4A4A52) // v6: 玻璃底上加深二级文字
val MindFlowTextTertiary = Color(0xFF4F4F57) // v3: 加深小灰字对比度（验收清单 #6）

// v5 液态玻璃 token：半透明填充透出薄荷渐变底 + 白色高光描边 + 柔投影
val GlassFill = Color(0x94FFFFFF)        // v13: 58% 白，真机证明 84% 必扁，透出薄荷底才有玻璃感
val GlassFillSoft = Color(0x73FFFFFF)    // 次级/顶栏填充 ~65% 白
val GlassFillStrong = Color(0xD9FFFFFF)  // 悬浮底栏/侧边栏 ~90% 白，保证可读
val GlassBorder = Color(0xD9FFFFFF)      // 白色高光细描边，液态玻璃边缘光
val GlassBorderSoft = Color(0x99FFFFFF)
// v15 薄荷绿渐变背景：总裁反馈 v13/v14 背景太深，整体调浅清透。
// 玻璃层次改靠卡片边缘高光+柔投影定义（见 Common.kt MindFlowCard），不再靠加深背景衬托。
val MintGradientTop = Color(0xFFF8FCFA)    // 近白薄荷，顶部透气
val MintGradientMid = Color(0xFFEAF7F0)    // 浅薄荷
val MintGradientBottom = Color(0xFFD8F0E4) // 底部仅微染薄荷，不压深
// v5 分段 Tab：薄荷玻璃轨道 + 纯白选中块
val SegmentTrack = Color(0x66FFFFFF)
val SegmentSelected = Color(0xFFFFFFFF)
val GlassShadow = Color(0xFF1D3A36)

val MindFlowInk = Color(0xFF0B0B0C)
val MindFlowPaper = Color(0xFFF5F5F0)
val MindFlowMint = Color(0xFF0E7C72)
val MindFlowMintSoft = Color(0xFFA9EDE2)
val MindFlowAccent = Color(0xFFFF7A59)
val MindFlowGreen = Color(0xFF0E7C72)
val MindFlowWarmGrey = Color(0xFF808A86)

// 品牌 logo 色板：白底 + 深薄荷主形 + 珊瑚确认点
val MindFlowBrandCanvas = Color(0xFFFFFFFF)
val MindFlowBrandMint = Color(0xFF0E7C72)
val MindFlowBrandCoral = Color(0xFFFF7A59)

// 兼容旧命名：主色/成功统一为薄荷绿，警示/失败为珊瑚橙
val MindFlowCyan = MindFlowMint
val MindFlowTeal = MindFlowMint
val MindFlowBlue = MindFlowWarmGrey
val MindFlowViolet = MindFlowWarmGrey
// v9: 警示/失败改深一档——原珊瑚橙/浅红作小字在玻璃浅底上对比不足（<3:1），
// 深档作文字与白字按钮底均可读；品牌珊瑚点缀仍用 MindFlowAccent 不变。
val MindFlowAmber = Color(0xFFC2410C)
val MindFlowRed = Color(0xFFD92D20)
