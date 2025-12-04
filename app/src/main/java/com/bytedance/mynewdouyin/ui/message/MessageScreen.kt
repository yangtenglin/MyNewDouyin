package com.bytedance.mynewdouyin.ui.message

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.bytedance.mynewdouyin.ui.MainTopBar
import com.bytedance.mynewdouyin.ui.conversation.ConversationPullToRefresh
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
    val showToast by viewModel.showToast.collectAsState()

    LaunchedEffect(showToast) {
        if (showToast) {
            Toast.makeText(context, "加载更多", Toast.LENGTH_SHORT).show()
            // 重置状态，确保Toast只显示一次
            viewModel.resetToastState()
        }
    }
    Column(modifier = modifier) {
        // 从ViewModel获取会话列表数据和加载状态
        val items by viewModel.conversations.collectAsState()
        val isLoading by viewModel.isLoading.collectAsState()
        val isRefreshing by viewModel.isRefreshing.collectAsState()

        MainTopBar(
            navController = navController,
            isDispatcherRunning = viewModel.isDispatcherRunning.collectAsState().value,
            onToggleDispatcher = { viewModel.toggleMessageDispatcher() }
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
            }
        )
    }
}

