package com.bytedance.mynewdouyin.ui.note

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.bytedance.mynewdouyin.data.model.OtherUserModel
import com.bytedance.mynewdouyin.ui.conversation.ConversationList
import com.bytedance.mynewdouyin.viewmodel.ConversationListViewModel
import com.bytedance.mynewdouyin.viewmodel.NoteViewModel

@Composable
fun NoteScreen(
    userId: String,
    modifier: Modifier = Modifier,
    viewModel: NoteViewModel = hiltViewModel()
) {

    LaunchedEffect(userId) {
        viewModel.setUserId(userId)
    }

    // 收集用户信息
    val otherUser by viewModel.otherUser.collectAsState()

    Column(modifier = modifier) {
        otherUser?.let {
            NoteText(otherUser = it)
        }
    }
}

@Composable
fun NoteText(otherUser: OtherUserModel){
    Text(text = otherUser.nickname, color = Color.Blue)
}