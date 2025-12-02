package com.bytedance.mynewdouyin.ui

import android.R.attr.navigationIcon
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.bytedance.mynewdouyin.data.model.OtherUserModel
import com.bytedance.mynewdouyin.ui.note.NoteText
import com.bytedance.mynewdouyin.viewmodel.ConversationDetailViewModel
import com.bytedance.mynewdouyin.viewmodel.NoteViewModel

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
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(text = "这是测试页面")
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