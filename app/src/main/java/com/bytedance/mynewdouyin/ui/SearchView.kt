package com.bytedance.mynewdouyin.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.bytedance.mynewdouyin.data.model.ConversationModel
import com.bytedance.mynewdouyin.viewmodel.ConversationListViewModel
import com.bytedance.mynewdouyin.constants.NavRoutes
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.runtime.collectAsState
import com.bytedance.mynewdouyin.ui.conversation.ConversationList

@Composable
fun SearchView(navController: NavController, viewModel: ConversationListViewModel = hiltViewModel()) {
    // 管理搜索状态
    var query by rememberSaveable { mutableStateOf("" ) }
    var searchResults by rememberSaveable { mutableStateOf(listOf<ConversationModel>()) }
    
    // 获取所有会话数据
    val allConversations by viewModel.conversations.collectAsState()

    Search(
        query = query,
        onQueryChange = { newQuery -> 
            query = newQuery
            searchResults = performSearch(newQuery, allConversations)
        },
        onSearch = { searchQuery ->
            searchResults = performSearch(searchQuery, allConversations)
        },
        searchResults = searchResults,
        onResultClick = { selectedConversation ->
            navController.navigate("${NavRoutes.CONSERVATION_DETAIL_SCREEN}/${selectedConversation.otherUserId}")
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Search(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    searchResults: List<ConversationModel>,
    onResultClick: (ConversationModel) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: @Composable () -> Unit = { Text("搜索消息") },
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    
    // 当有搜索结果且query不为空时，自动展开搜索结果列表
    val shouldShowResults = query.isNotBlank() && searchResults.isNotEmpty()
    val displayExpanded = expanded || shouldShowResults

    Box(
        modifier
            .fillMaxSize()
            .semantics { isTraversalGroup = true }
    ) {
        SearchBar(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .semantics { traversalIndex = 0f },
            colors = SearchBarDefaults.colors(
                containerColor = Color.Transparent
            ),
            inputField = {
                SearchBarDefaults.InputField(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSearch = {
                        onSearch(query)
                        expanded = true
                    },
                    expanded = displayExpanded,
                    onExpandedChange = { expanded = it },
                    placeholder = placeholder,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon
                )
            },
            expanded = displayExpanded,
            onExpandedChange = { expanded = it },

        ) {
            ConversationList(
                items = searchResults,
                isLoading = false,
                searchKeyword = query,
                onItemClick = { otherUserId ->
                    val conversation = searchResults.find { it.otherUserId == otherUserId }
                    if (conversation != null) {
                        onResultClick(conversation)
                    }
                    expanded = false
                },
                onAvatarClick = { otherUserId ->
                },
                onLoadMore = {}
            )
        }
    }
}

//TODO(在输入进行搜索之后系统级返回事件失效)
fun performSearch(query: String, allConversations: List<ConversationModel>): List<ConversationModel> {
    if (query.isBlank()) {
        return emptyList()
    }
    
    val lowercaseQuery = query.lowercase()
    return allConversations.filter {
        // 搜索昵称、备注或最后一条消息
        it.nickname.lowercase().contains(lowercaseQuery) ||
        (it.note?.lowercase()?.contains(lowercaseQuery) ?: false) ||
        (it.lastMessage?.lowercase()?.contains(lowercaseQuery) ?: false)
    }
}