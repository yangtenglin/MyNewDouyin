package com.bytedance.mynewdouyin.ui.conversation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bytedance.mynewdouyin.R
import com.bytedance.mynewdouyin.data.model.ConversationModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.Indicator
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date

/**
 * 实现会话列表的下拉刷新功能
 */
@Composable
fun ConversationPullToRefresh(
    items: List<ConversationModel>,
    isLoading: Boolean,
    isRefreshing: Boolean,
    onItemClick: (String) -> Unit,
    onAvatarClick: (String) -> Unit,
    onLoadMore: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val refreshKey = remember { mutableStateOf(0) }
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            refreshKey.value++
            onRefresh()
        },
        modifier = modifier
    ) {
        ConversationList(
            items = items,
            isLoading = isLoading,
            onItemClick = onItemClick,
            onAvatarClick = onAvatarClick,
            onLoadMore = onLoadMore,
            refreshKey = refreshKey.value
        )
    }
}

@Composable
fun ConversationList(
    items: List<ConversationModel>,
    isLoading: Boolean,
    onItemClick: (String) -> Unit,
    onAvatarClick: (String) -> Unit,
    onLoadMore: () -> Unit,
    refreshKey: Int = 0
) {
    val listState = rememberLazyListState() //跟踪列表滚动位置和状态
    val scope = rememberCoroutineScope() //创建协程作用域，用于处理异步操作

    // 监听滚动到接近底部以触发加载更多
    LaunchedEffect(listState, items) {
        snapshotFlow { listState.layoutInfo }
            .map { layout -> layout.visibleItemsInfo.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .filter { lastIndex -> 
                // 当滚动到列表的80%位置或接近底部时触发加载更多
                (lastIndex >= items.size * 0.8 && items.isNotEmpty()) ||
                (lastIndex >= items.size - 1 && items.isNotEmpty())
            }
            .collect {
                onLoadMore()
            }
    }



    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize()
    ) {
        items(
            items = items,
            key = { "${it.conversationId}_$refreshKey" }
        ) { item ->
            ConversationRow(
                item = item, 
                onItemClick = { onItemClick(item.otherUserId) },
                onAvatarClick = { onAvatarClick(item.otherUserId) }
            )
            ConversationHorizontalDivider()
        }
        
        // 底部加载指示器
        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
fun ConversationRow(item: ConversationModel, onItemClick: () -> Unit, onAvatarClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick() }
            .padding(vertical = 12.dp, horizontal = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (item.conversationType == "system") {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "系统消息",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            } else {
                AsyncImage(
                    model = item.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onAvatarClick() },
                    contentScale = ContentScale.Crop,
                    error = painterResource(id = R.drawable.error_avatar)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier
                .weight(1f)
                .clickable{ onItemClick() }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.note?.takeIf { it.isNotEmpty() } ?: item.nickname,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    // 时间
                    Text(
                        text = item.formattedTime,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically){
                    Text(
                        text = item.lastMessage ?: "",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    if (item.unreadCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Badge(
                            containerColor = Color.Red,
                            contentColor = Color.White,
                            modifier = Modifier.size(18.dp)
                        ) {
                            Text(
                                text = if (item.unreadCount > 99) "99+" else item.unreadCount.toString(),
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .wrapContentSize(align = Alignment.Center)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConversationHorizontalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 0.3.dp,
    color: Color = MaterialTheme.colorScheme.surfaceVariant,
    startIndent: Dp = 76.dp,
    endIndent: Dp = 0.dp
){
    HorizontalDivider(
        modifier = modifier
            .padding(start = startIndent, end = endIndent),
        thickness = thickness,
        color = color
    )
}

