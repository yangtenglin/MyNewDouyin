package com.bytedance.mynewdouyin.ui.message

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.bytedance.mynewdouyin.ui.conversation.ConversationPullToRefresh
import com.bytedance.mynewdouyin.viewmodel.ConversationListViewModel

@Composable
fun MessageScreen(
    modifier: Modifier = Modifier,
    onAvatarClick: (String) -> Unit,
    viewModel: ConversationListViewModel = hiltViewModel()
) {
    Column(modifier = modifier) {
        // 从ViewModel获取会话列表数据和加载状态
        val items by viewModel.conversations.collectAsState()
        val isLoading by viewModel.isLoading.collectAsState()
        val isRefreshing by viewModel.isRefreshing.collectAsState()

        ConversationPullToRefresh(
            items = items,
            isLoading = isLoading,
            isRefreshing = isRefreshing,
            onItemClick = { id ->
                viewModel.onItemClick(id)
            },
            onAvatarClick = onAvatarClick,
            onLoadMore = {
                viewModel.loadMore()
            },
            onRefresh = {
                viewModel.onRefresh()
            }
        )
    }
}