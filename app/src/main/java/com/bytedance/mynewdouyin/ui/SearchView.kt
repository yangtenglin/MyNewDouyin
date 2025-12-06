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
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.LaunchedEffect
import com.bytedance.mynewdouyin.data.model.ConversationModel
import com.bytedance.mynewdouyin.viewmodel.ConversationListViewModel
import com.bytedance.mynewdouyin.constants.NavRoutes
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ColorFilter
import com.bytedance.mynewdouyin.ui.conversation.ConversationList

@Composable
fun SearchView(navController: NavController, viewModel: ConversationListViewModel = hiltViewModel()) {
    // 管理搜索状态
    var query by rememberSaveable { mutableStateOf("" ) }
    var searchResults by rememberSaveable { mutableStateOf(listOf<ConversationModel>()) }
    
    // 获取所有会话数据
    val allConversations by viewModel.conversations.collectAsState()

    
    // 处理返回键逻辑
    val handleBackPress: () -> Unit = { navController.navigateUp() }
    BackHandler(onBack = handleBackPress)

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
        },
        onBackPress = handleBackPress,
        navController = navController
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Search(
    modifier: Modifier = Modifier,
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    searchResults: List<ConversationModel>,
    onResultClick: (ConversationModel) -> Unit,
    onBackPress: () -> Unit = {},
    navController: NavController,
    placeholder: @Composable () -> Unit = { Text("搜索联系人或聊天记录") },
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        expanded = true
        focusRequester.requestFocus()
    }

    // 当有搜索结果且query不为空时，自动展开搜索结果列表
    val shouldShowResults = query.isNotBlank() && searchResults.isNotEmpty()
    val displayExpanded = expanded || shouldShowResults

    Box(
        modifier
            .fillMaxSize()
            .semantics { isTraversalGroup = true }
    ) {
        SearchBar(
            windowInsets = WindowInsets(0, 1, 0, 0),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .semantics { traversalIndex = 0f },
            colors = SearchBarDefaults.colors(
                containerColor = Color.Transparent,
            ),

            inputField = {
                SearchBarDefaults.InputField(
                    modifier = Modifier
                        .focusRequester(focusRequester)
                        .padding(start = 12.dp, end = 12.dp),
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
                    trailingIcon = trailingIcon ?: {
                        Image(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = "Clear",
                            colorFilter = ColorFilter.tint(Color(0x66000000)),
                            modifier = Modifier
                                .clickable{ onQueryChange("") }
                                .size(26.dp)
                        )
                    },
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    )
                )
            },
            expanded = displayExpanded,
            onExpandedChange = { expanded = it },

        ) {
            BackHandler(onBack = onBackPress)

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
                onAvatarClick = { userId ->
                    navController.navigate("${NavRoutes.NOTE_SCREEN}/$userId")
                },
                onLoadMore = {}
            )
        }
    }
}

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