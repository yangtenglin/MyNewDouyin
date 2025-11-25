package com.bytedance.mynewdouyin.ui.navigation

import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItem(
    val route: String,  // 对应页面的路由
    val title: String,  // 底部栏显示的标题
    val icon: ImageVector  // 底部栏显示的图标
)