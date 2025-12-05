package com.bytedance.mynewdouyin.ui

import android.R.attr.navigationIcon
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import com.bytedance.mynewdouyin.R
import com.bytedance.mynewdouyin.data.enums.MsgContentType
import com.bytedance.mynewdouyin.data.local.database.entity.Message
import com.bytedance.mynewdouyin.data.model.OtherUserModel
import com.bytedance.mynewdouyin.viewmodel.ConversationDetailViewModel
import com.bytedance.mynewdouyin.viewmodel.NoteViewModel
import com.jvziyaoyao.scale.image.previewer.ImagePreviewer
import com.jvziyaoyao.scale.image.previewer.TransformImageView
import com.jvziyaoyao.scale.zoomable.pager.PagerGestureScope
import com.jvziyaoyao.scale.zoomable.previewer.PreviewerState
import com.jvziyaoyao.scale.zoomable.previewer.rememberPreviewerState
import com.jvziyaoyao.scale.zoomable.zoomable.ZoomableGestureScope
import com.jvziyaoyao.scale.zoomable.zoomable.ZoomableView
import com.jvziyaoyao.scale.zoomable.zoomable.rememberZoomableState
import kotlinx.coroutines.launch
import kotlin.text.compareTo
import kotlin.text.get

@Composable
fun ConversationDetailScreen(
    userId: String,
    navController: NavController,
    viewModel: ConversationDetailViewModel = hiltViewModel()
) {

    LaunchedEffect(userId) {
        viewModel.setUserId(userId)
    }

    // 获取用户信息
    val otherUser by viewModel.otherUser.collectAsState()

    Scaffold(
        topBar = {
            otherUser?.let { user ->
                ConservationTopBar(
                    otherUser = user,
                    onBackClick = { navController.popBackStack() },
                )
            } ?: run {
//                ConservationTopBarLoading(onBackClick = { navController.popBackStack() })
            }
        },
        modifier = Modifier.fillMaxSize()
    ) {
        innerPadding ->
        val messages by viewModel.observeMessages().collectAsState(emptyList())
        val currentUserId by viewModel.currentUserId.collectAsState()
        
        // 收集所有图片消息
        val imageMessages = messages.filter { it.contentType == MsgContentType.IMAGE }
        val imageUrls = imageMessages.map { it.content }
        val previewerState = rememberPreviewerState(
            pageCount = { imageUrls.size }
        ) { if (it < imageUrls.size) imageUrls[it] else "" }
        val scope = rememberCoroutineScope()
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ChatMessageList(
                messages = messages, 
                currentUserId = currentUserId ?: "", 
                otherUserId = userId,
                otherUserAvatar = otherUser?.avatar,
                previewerState = previewerState,
                imageMessages = imageMessages
            )
        }

        if (imageUrls.isNotEmpty()) {
            ImagePreviewer(
                state = previewerState,
                imageLoader = { page ->
                    val painter = rememberAsyncImagePainter(model = if (page < imageUrls.size) imageUrls[page] else "")
                    Pair(painter, painter.intrinsicSize)
                },
                detectGesture = PagerGestureScope(
                    onTap = {
                        scope.launch {
                            previewerState.exitTransform()
                        }
                    }
                )
            )

            BackHandler(enabled = previewerState.visible) {
                scope.launch {
                    previewerState.exitTransform()
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConservationTopBar(
    otherUser: OtherUserModel,
    onBackClick: () ->Unit
){
    TopAppBar(
        windowInsets = WindowInsets(0, 0, 0, 0),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                otherUser.avatar?.let { avatarUrl ->
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = "用户头像",
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = otherUser.note?.takeIf { it.isNotEmpty() } ?: otherUser.nickname,
                    color = Color.Black
                )
            }
        },
        modifier = Modifier,
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回上一页",
                    modifier = Modifier,
                    tint = Color.Black
                )
            }
        },
    )
}

@Composable
fun ChatMessageList(
    messages: List<Message>, 
    currentUserId: String, 
    otherUserId: String, 
    otherUserAvatar: String?,
    previewerState: PreviewerState,
    imageMessages: List<Message>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(messages) {
            ChatMessageItem(
                message = it,
                isCurrentUser = it.senderId == currentUserId,
                otherUserAvatar = otherUserAvatar,
                previewerState = previewerState,
                imageMessages = imageMessages
            )
        }
    }
}

@Composable
fun ChatAvatar(
    avatarUrl: String?,
    modifier: Modifier = Modifier
){
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.Gray)
    ) {
        AsyncImage(
            model = avatarUrl,
            contentDescription = "聊天头像",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun ChatMessageItem(
    message: Message,
    isCurrentUser: Boolean,
    otherUserAvatar: String?,
    previewerState: PreviewerState,
    imageMessages: List<Message>
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isCurrentUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isCurrentUser) {
            ChatAvatar(
                avatarUrl = otherUserAvatar,
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        if (message.contentType == MsgContentType.IMAGE) {
            Column(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .padding(8.dp)
            ) {
                val scope = rememberCoroutineScope()
                
                // 找到当前图片在图片列表中的索引
                val imageIndex = imageMessages.indexOfFirst { it.id == message.id }
                
                TransformImageView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clickable {
                            scope.launch {
                                if (imageIndex != -1 && imageMessages.isNotEmpty()) {
                                    previewerState.enterTransform(imageIndex)
                                }
                            }
                        },
                    imageLoader = {
                        val painter = rememberAsyncImagePainter(model = message.content)
                        Triple(message.content, painter, painter.intrinsicSize)
                    },
                    transformState = previewerState,

                )


                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatTimestamp(message.timestamp),
                    color = Color.Black.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        } else {
            Card(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .padding(8.dp),
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isCurrentUser) 16.dp else 4.dp,
                    bottomEnd = if (isCurrentUser) 4.dp else 16.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrentUser) Color(0xFF4CAF50) else Color(0xFFFFFFFF)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // 显示文本消息
                    Text(
                        text = message.content,
                        color = if (isCurrentUser) Color.White else Color.Black,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatTimestamp(message.timestamp),
                        color = if (isCurrentUser) Color.White.copy(alpha = 0.8f) else Color.Black.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }

        if (isCurrentUser) {
            ChatAvatar(
                avatarUrl = "https://mydouyin-lin.oss-cn-hangzhou.aliyuncs.com/avatar/avatar_65.jpg",
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
    return sdf.format(date)
}