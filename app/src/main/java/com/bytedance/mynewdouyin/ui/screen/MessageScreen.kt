package com.bytedance.mynewdouyin.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.bytedance.mynewdouyin.ui.components.MainTopBar
import com.bytedance.mynewdouyin.utils.NetworkUtil
import com.bytedance.mynewdouyin.viewmodel.ConversationListViewModel

@Composable
fun MessageScreen(
    modifier: Modifier = Modifier,
    onAvatarClick: (String) -> Unit,
    onItemClick: (String) -> Unit,
    navController: NavController,
    viewModel: ConversationListViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    
    // 初始化网络状态检测工具
    val networkUtil = remember {
        NetworkUtil(context)
    }

    DisposableEffect(Unit) {
        networkUtil.startMonitoring()

        onDispose {
            networkUtil.stopMonitoring()
        }
    }

    val isConnected by networkUtil.isConnected
    
    Column(modifier = modifier) {
        // 从ViewModel获取会话列表数据和加载状态
        val items by viewModel.conversations.collectAsState()
        val isLoading by viewModel.isLoading.collectAsState()
        val isRefreshing by viewModel.isRefreshing.collectAsState()
        val hasMore by viewModel.hasMore.collectAsState()

        MainTopBar(
            navController = navController,
            isDispatcherRunning = viewModel.isDispatcherRunning.collectAsState().value,
            onToggleDispatcher = { viewModel.toggleMessageDispatcher() },
            onClearConversations = { viewModel.clearConversations() }
        )

        ConversationPullToRefresh(
            items = items,
            isLoading = isLoading,
            isRefreshing = isRefreshing,
            onAvatarClick = onAvatarClick,
            onItemClick = onItemClick,
            onLoadMore = {
                viewModel.loadMore()
            },
            onRefresh = {
                viewModel.onRefresh()
            },
            isConnected = isConnected,
            hasMore = hasMore
        )
    }
}

