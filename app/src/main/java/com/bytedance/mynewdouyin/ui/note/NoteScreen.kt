package com.bytedance.mynewdouyin.ui.note

import android.content.Context
import android.view.Surface
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.LightGray
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.bytedance.mynewdouyin.R
import com.bytedance.mynewdouyin.constants.SystemText
import com.bytedance.mynewdouyin.data.model.OtherUserModel
import com.bytedance.mynewdouyin.ui.conversation.ConversationList
import com.bytedance.mynewdouyin.viewmodel.ConversationListViewModel
import com.bytedance.mynewdouyin.viewmodel.NoteViewModel
import org.w3c.dom.Text

@Composable
fun NoteScreen(
    userId: String,
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: NoteViewModel = hiltViewModel()
) {

    LaunchedEffect(userId) {
        viewModel.setUserId(userId)
    }

    // 获取用户信息
    val otherUser by viewModel.otherUser.collectAsState()
    val noteText by viewModel.noteText.collectAsState()
    val phoneText by viewModel.phoneText.collectAsState()
    
    // 电话号码校验状态
    val isPhoneValid by remember { derivedStateOf { viewModel.isValidPhone() } }

    // 当otherUser变化时，初始化noteText为当前备注名和phoneText为当前电话
    LaunchedEffect(otherUser) {
        otherUser?.let {
            viewModel.updateNoteText(it.note ?: "")
            viewModel.updatePhoneText(it.phoneNumber ?: "")
        }
    }

    Column(
        modifier =  Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp),
//        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Top(viewModel, navController)
        TitleText()
        SystemText(SystemText.NICKNAME)
        otherUser?.let { user ->
            NoteTextField(
                noteText = user.nickname ?: "未知",
                onValueChange = {},
                placeholderText = "未知",
                enabled = false
            )
        }
        SystemText(SystemText.SET_NOTE)
        NoteTextField(
            noteText = noteText,
            onValueChange = { viewModel.updateNoteText(it) },
            placeholderText = otherUser?.nickname ?: "新的备注名称"
        )
        SystemText(SystemText.PHONE)
        NoteTextField(
            noteText = phoneText,
            onValueChange = { viewModel.updatePhoneText(it) },
            placeholderText = "请输入电话号码"
        )
        // 电话号码错误提示
        if (phoneText.isNotEmpty() && !isPhoneValid) {
            Text(
                text = "电话号码必须是1开头且11位",
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 10.dp, top = 4.dp)
            )
        }
        SystemText(SystemText.LABEL)
        SystemText(SystemText.NOTE_PHOTO)
    }
}

@Composable
fun UserText(
    otherUser: OtherUserModel?,
    displayProperty: (OtherUserModel) -> String?,
    fallbackText: String = "未知"
    ){
    val text = otherUser?.let { user ->
        displayProperty(user)?.takeIf { it.isNotEmpty() }
    } ?: fallbackText

    Text(
        text = text,
        color = Color.Blue,
        modifier = Modifier
            .padding(top = 2.dp)
    )
}

@Composable
fun TitleText(){
    Text(text="设置备注",
        style = TextStyle(
            fontWeight = FontWeight.W900,
            fontSize = 20.sp,
            letterSpacing = 7.sp
        ),
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 28.dp)
    )
}

@Composable
fun NoteTextField(
    noteText: String,
    onValueChange: (String) -> Unit,
    placeholderText: String,
    enabled: Boolean = true
){
    TextField(
        value = noteText,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholderText
            )
        },
        enabled = enabled,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            cursorColor = Color(0xFF2196F3),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            focusedPlaceholderColor = Color.Gray,
            unfocusedPlaceholderColor = Color.Gray,
            disabledPlaceholderColor = Color.Gray,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            disabledTextColor = Color.Black
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .background(
                color = Color(0xFFF8F8F8),
                shape = RoundedCornerShape(12.dp)
            ),
        trailingIcon = if (enabled) {
            @Composable {
                Image(
                    imageVector = Icons.Filled.Clear,
                    contentDescription = "Clear",
                    colorFilter = ColorFilter.tint(Color(0x66000000)),
                    modifier = Modifier
                        .clickable{ onValueChange("") }
                        .size(20.dp)
                )
            }
        } else null
    )
}

@Composable
fun SystemText(systemText: String){
    Text(
        text = systemText,
        modifier = Modifier.padding(start = 10.dp)
    )
}

@Composable
fun Top(viewModel: NoteViewModel, navController: NavController){
    val context = LocalContext.current
    // 从viewModel收集phoneText状态
    val phoneText by viewModel.phoneText.collectAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(
            onClick = { onCancel(context, navController) },
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .width(60.dp) // 固定宽度
                .height(36.dp) // 固定高度

        ) {
            Text(
                text = "退出",
                fontSize = 16.sp,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Button(
            modifier = Modifier.size(width = 60.dp, height = 36.dp),
            onClick = { onComplete(context, viewModel, navController) },
            enabled = (viewModel.isValidPhone() || phoneText.isEmpty()),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00C853),
                disabledContainerColor = Color(0xFFA5D6A7),
            ),
            contentPadding = PaddingValues(0.dp)
        ) {
            Text(text = "保存", color = Color.White, fontSize = 12.sp)
        }
    }
}

fun onCancel(context: Context, navController: NavController){
    navController.popBackStack()
}

fun onComplete(context: Context, viewModel: NoteViewModel, navController: NavController){
    if (viewModel.isValidPhone() || viewModel.phoneText.value.isEmpty()) {
        viewModel.saveNote()
        Toast.makeText(context, "备注已保存", Toast.LENGTH_SHORT).show()
        navController.popBackStack()
    } else {
        Toast.makeText(context, "电话号码格式不正确", Toast.LENGTH_SHORT).show()
    }
}
