package com.bytedance.mynewdouyin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.bytedance.mynewdouyin.constants.NavRoutes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTopBar (
    navController: NavController,
    isDispatcherRunning: Boolean,
    onToggleDispatcher: () -> Unit,
    onClearConversations: () -> Unit
) {
    CenterAlignedTopAppBar(
        windowInsets = WindowInsets(0, 0, 0, 0),
        title = {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                Text(
                    text="消息",
                    modifier = Modifier.padding(end = 50.dp) //TODO(需要更换topbar或者精准计算padding保证绝对居中)
                )
            }
        },
        modifier = Modifier,
        actions = {
            IconButton(
                onClick = {
                    navController.navigate(NavRoutes.SEARCH_SCREEN)
                }
            ) {
                Icon(Icons.Filled.Search, null)
            }
            // 下拉菜单实现
            var expanded by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "More options")
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(Color(0xFFF8F9FA))
                ) {
                    DropdownMenuItem(
                        text = { 
                            Text(
                                if (isDispatcherRunning) "关闭消息分发器" else "开启消息分发器"
                            ) 
                        },
                        onClick = {
                            onToggleDispatcher()
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("AI 助手") },
                        onClick = {
                            navController.navigate(NavRoutes.CUTE_DOUBAO_SCREEN)
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("我的") },
                        onClick = {
                            navController.navigate(NavRoutes.PROFILE_SCREEN)
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("无数据") },
                        onClick = {
                            onClearConversations()
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("数据看板") },
                        onClick = {
                            navController.navigate(NavRoutes.DATA_DASHBOARD_SCREEN)
                            expanded = false
                        }
                    )
                }
            }

        }
    )
}
