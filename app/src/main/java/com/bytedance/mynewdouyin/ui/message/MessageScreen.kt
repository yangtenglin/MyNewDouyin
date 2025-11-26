package com.bytedance.mynewdouyin.ui.message

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.bytedance.mynewdouyin.ui.conversation.ConversationList
import com.bytedance.mynewdouyin.viewmodel.ConversationListViewModel

@Composable
fun MessageScreen(
    modifier: Modifier = Modifier,
    viewModel: ConversationListViewModel = hiltViewModel()
) {
    Column(modifier = modifier) {
        val items by viewModel.conversations.collectAsState()

        ConversationList(
            items = items,
            onItemClick = { id ->
                viewModel.onItemClick(id)
            },
            onLoadMore = {
                viewModel.loadMore()
            }
        )
    }
}