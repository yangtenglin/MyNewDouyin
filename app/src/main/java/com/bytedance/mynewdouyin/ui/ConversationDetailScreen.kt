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
import androidx.compose.material3.ButtonDefaults.buttonColors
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
import android.widget.Toast
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Mic
import androidx.compose.ui.platform.LocalContext
import com.bytedance.mynewdouyin.constants.NavRoutes
import com.bytedance.mynewdouyin.data.local.database.entity.Message
import com.bytedance.mynewdouyin.data.model.OtherUserModel
import com.bytedance.mynewdouyin.ui.components.BackButton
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
                    navController = navController
                )
            } ?: run {
//                ConservationTopBarLoading(onBackClick = { navController.popBackStack() })
            }
        },
        bottomBar = {
            MessageInputBar(
                onSendMessage = { },
                onVoiceClick = {  },
                onEmojiClick = {  },
                onMoreClick = {  }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) {
        innerPadding ->
        ChatContentArea(
            userId = userId,
            viewModel = viewModel,
            otherUser = otherUser,
            navController = navController,
            innerPadding = innerPadding
        )
    }
}


@Composable
fun ChatContentArea(
    userId: String,
    viewModel: ConversationDetailViewModel,
    otherUser: OtherUserModel?,
    navController: NavController,
    innerPadding: PaddingValues
) {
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
            navController = navController,
            previewerState = previewerState,
            imageMessages = imageMessages,
            viewModel = viewModel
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageInputBar(
    onSendMessage: (String) -> Unit,
    onVoiceClick: () -> Unit,
    onEmojiClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF2F2F2))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // 语音输入按钮
        IconButton(onClick = onVoiceClick) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "语音输入",
                tint = Color(0xFF666666),
                modifier = Modifier.size(24.dp)
            )
        }
        
        // 消息输入框
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "发送消息",
                        color = Color(0xFF999999),
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // 表情按钮
                    IconButton(onClick = onEmojiClick) {
                        Icon(
                            imageVector = Icons.Default.Face,
                            contentDescription = "表情",
                            tint = Color(0xFF666666),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
        
        // 加号功能按钮
        IconButton(onClick = onMoreClick) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "更多",
                tint = Color(0xFF666666),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConservationTopBar(
    otherUser: OtherUserModel,
    onBackClick: () ->Unit,
    navController: NavController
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
                            .clip(CircleShape)
                            .clickable {
                                navController.navigate("${com.bytedance.mynewdouyin.constants.NavRoutes.NOTE_SCREEN}/${otherUser.id}")
                            },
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
            BackButton(onClick = onBackClick)
        },
    )
}

@Composable
fun ChatMessageList(
    messages: List<Message>, 
    currentUserId: String, 
    otherUserId: String, 
    otherUserAvatar: String?, 
    navController: NavController,
    previewerState: PreviewerState,
    imageMessages: List<Message>,
    viewModel: ConversationDetailViewModel
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp) // 减少消息项之间的间距
    ) {
        // 分组显示消息，按时间间隔分组
        val groupedMessages = groupMessagesByTime(messages)
        
        groupedMessages.forEach { (timestamp, messageGroup) ->
            // 添加时间戳分隔线
            item {
                ChatTimeDivider(timestamp)
            }
            
            // 显示该组内的消息
            items(messageGroup) {
                ChatMessageItem(
                    message = it,
                    isCurrentUser = it.senderId == currentUserId,
                    otherUserAvatar = otherUserAvatar,
                    otherUserId = otherUserId,
                    navController = navController,
                    previewerState = previewerState,
                    imageMessages = imageMessages,
                    viewModel = viewModel,
                    onOperationalButtonClick = viewModel::handleOperationalButtonClick
                )
            }
        }
    }
}

@Composable
fun ChatTimeDivider(timestamp: Long) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = com.bytedance.mynewdouyin.utils.TimeFormatUtils.formatChatMessageTime(timestamp),
            color = Color(0xFF999999),
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

// 按时间间隔分组消息，每3分钟一组
fun groupMessagesByTime(messages: List<Message>): Map<Long, List<Message>> {
    if (messages.isEmpty()) {
        return emptyMap()
    }
    
    // 先按时间排序
    val sortedMessages = messages.sortedBy { it.timestamp }
    val grouped = mutableMapOf<Long, MutableList<Message>>()
    
    // 第一组起始时间
    var currentGroupTime = sortedMessages.first().timestamp
    grouped[currentGroupTime] = mutableListOf(sortedMessages.first())
    
    // 遍历剩余消息，每3分钟（180秒）为一组
    for (i in 1 until sortedMessages.size) {
        val currentMessage = sortedMessages[i]
        val previousMessage = sortedMessages[i - 1]
        
        // 如果当前消息与上一条消息间隔超过3分钟（180000毫秒），则创建新分组
        if (currentMessage.timestamp - previousMessage.timestamp > 3 * 60 * 1000) {
            currentGroupTime = currentMessage.timestamp
            grouped[currentGroupTime] = mutableListOf()
        }
        
        grouped[currentGroupTime]?.add(currentMessage)
    }
    
    return grouped
}

@Composable
fun ChatAvatar(
    avatarUrl: String?,
    userId: String? = null,
    navController: NavController? = null,
    modifier: Modifier = Modifier
){
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.Gray)
            .then(
                if (userId != null && navController != null) {
                    Modifier.clickable {
                        navController.navigate("${NavRoutes.NOTE_SCREEN}/$userId")
                    }
                } else {
                    Modifier
                }
            )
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
    otherUserId: String,
    navController: NavController,
    previewerState: PreviewerState,
    imageMessages: List<Message>,
    viewModel: ConversationDetailViewModel,
    onOperationalButtonClick: (String, Map<String, String>?) -> Unit= {_, _ ->}
) {
    // 系统消息特殊处理
    if (message.contentType == MsgContentType.SYSTEM) {
        SystemMessageItem(message)
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isCurrentUser) Alignment.End else Alignment.Start
    ) {
        // 消息内容
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isCurrentUser) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Top
        ) {
            if (!isCurrentUser) {
                ChatAvatar(
                    avatarUrl = otherUserAvatar,
                    userId = otherUserId,
                    navController = navController,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .align(Alignment.Top)
                )
            }

            // 统一调用不同类型的消息组件
            when (message.contentType) {
                MsgContentType.IMAGE -> {
                    ImageMessageItem(
                        message = message,
                        isCurrentUser = isCurrentUser,
                        previewerState = previewerState,
                        imageMessages = imageMessages
                    )
                }
                MsgContentType.OPERATIONAL -> {
                    OperationalMessageItem(
                        message = message,
                        viewModel = viewModel,
                        onButtonClick = onOperationalButtonClick
                    )
                }
                MsgContentType.TEXT -> {
                    TextMessageItem(
                        message = message,
                        isCurrentUser = isCurrentUser
                    )
                }
                else -> {
                    TextMessageItem(
                        message = message,
                        isCurrentUser = isCurrentUser
                    )
                }
            }

            if (isCurrentUser) {
                ChatAvatar(
                    avatarUrl = "https://mydouyin-lin.oss-cn-hangzhou.aliyuncs.com/avatar/avatar_65.jpg",
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .align(Alignment.Top)
                )
            }
        }
    }
}

@Composable
fun SystemMessageItem(message: Message) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = message.content,
            color = Color(0xFF999999),
            fontSize = 12.sp,
            modifier = Modifier
                .padding(8.dp)
                .background(
                    color = Color(0xFFF2F2F2),
                    shape = RoundedCornerShape(12.dp)
                )
        )
    }
}

@Composable
fun TextMessageItem(
    message: Message,
    isCurrentUser: Boolean
) {
    Card(
        modifier = Modifier
            .widthIn(max = 280.dp)
            .padding(2.dp),
        shape = RoundedCornerShape(
            topStart = 16.dp,
            topEnd = 16.dp,
            bottomStart = if (isCurrentUser) 4.dp else 16.dp,
            bottomEnd = if (isCurrentUser) 16.dp else 4.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentUser) Color(0xFF4285F4) else Color(0xFFFFFFFF)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = message.content,
                color = if (isCurrentUser) Color.White else Color.Black,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun ImageMessageItem(
    message: Message,
    isCurrentUser: Boolean,
    previewerState: PreviewerState,
    imageMessages: List<Message>
) {
    Column(
        modifier = Modifier
            .widthIn(max = 200.dp)
            .padding(2.dp)
    ) {
        val scope = rememberCoroutineScope()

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
    }
}

@Composable
fun OperationalMessageItem(
    message: Message,
    viewModel: ConversationDetailViewModel,
    onButtonClick: (String, Map<String, String>?) -> Unit
) {
    // 使用ViewModel中的方法解析运营消息内容
    val operationalMessage = viewModel.parseOperationalMessage(message.content)

    val context = LocalContext.current
    
    Card(
        modifier = Modifier
            .widthIn(max = 320.dp)
            .padding(8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF5F5F5)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // 运营消息标题
            Text(
                text = operationalMessage.title,
                color = Color.Black,
                fontSize = 18.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            // 运营消息内容
            Text(
                text = operationalMessage.content,
                color = Color.Black.copy(alpha = 0.8f),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // 运营消息按钮区域
            if (operationalMessage.buttons.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    operationalMessage.buttons.forEach { button ->
                        androidx.compose.material3.Button(
                            onClick = {
                                onButtonClick(button.action, button.actionParams)
                                Toast.makeText(
                                    context,
                                    "点击了${button.text}，动作：${button.action}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = if (button.type == "primary") {
                                buttonColors(
                                    containerColor = Color(0xFFFF2442),
                                    contentColor = Color.White
                                )
                            } else {
                                buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color.Black
                                )
                            }
                        ) {
                            Text(
                                text = button.text,
                                fontSize = 14.sp,
                                fontWeight = if (button.type == "primary") {
                                    androidx.compose.ui.text.font.FontWeight.Bold
                                } else {
                                    androidx.compose.ui.text.font.FontWeight.Normal
                                }
                            )
                        }
                    }
                }
            }
            
            // 消息时间
            Text(
                text = formatTimestamp(message.timestamp),
                color = Color.Black.copy(alpha = 0.4f),
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 8.dp)
            )
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
    return sdf.format(date)
}