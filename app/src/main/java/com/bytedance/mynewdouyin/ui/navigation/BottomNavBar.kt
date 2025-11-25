package com.bytedance.mynewdouyin.ui.navigation
//
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Home
//import androidx.compose.material.icons.filled.Person
//import androidx.compose.material3.ExperimentalMaterial3Api
//import androidx.compose.runtime.Composable
//
//val bottomNavItems = listOf(
//    BottomNavItem(
//        route = "home",  // 对应首页路由
//        title = "首页",
//        icon = Icons.Default.Home
//    ),
//    BottomNavItem(
//        route = "profile",  // 对应个人页路由
//        title = "我的",
//        icon = Icons.Default.Person
//    )
//    // 可添加更多导航项（如发现、消息等）
//)
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun BottomNavigationBar(
//    navController: NavController,
//    currentRoute: String?  // 当前显示的路由，用于高亮选中项
//) {
//    NavigationBar(
//        modifier = Modifier.fillMaxWidth(),
//        containerColor = MaterialTheme.colorScheme.surface
//    ) {
//        bottomNavItems.forEach { item ->
//            NavigationBarItem(
//                selected = currentRoute == item.route,
//                onClick = {
//                    // 点击切换到对应路由的页面
//                    navController.navigate(item.route) {
//                        // 避免多次点击创建多个实例
//                        launchSingleTop = true
//                        // 移除回退栈中相同路由的历史
//                        popUpTo(navController.graph.startDestinationId) {
//                            saveState = true
//                        }
//                        restoreState = true
//                    }
//                },
//                icon = { /* 这里可以用Icon组件显示item.icon */ },
//                label = { Text(text = item.title) },
//                alwaysShowLabel = false  // 未选中时是否显示标题
//            )
//        }
//    }
//}