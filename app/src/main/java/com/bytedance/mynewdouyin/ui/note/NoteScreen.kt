package com.bytedance.mynewdouyin.ui.note

import android.content.Context
import android.view.Surface
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    modifier: Modifier = Modifier,
    viewModel: NoteViewModel = hiltViewModel()
) {

    LaunchedEffect(userId) {
        viewModel.setUserId(userId)
    }

    // 获取用户信息
    val otherUser by viewModel.otherUser.collectAsState()

    Column(modifier = modifier) {
        Top(viewModel)
        TitleText()
        otherUser?.let {
            NoteText(otherUser = it)
        }
        Avatar()
        SystemText(SystemText.SET_NOTE)
        TextField(viewModel)
        SystemText(SystemText.LABEL)

    }
}

@Composable
fun NoteText(otherUser: OtherUserModel){
    Text(text = otherUser.note?.takeIf { it.isNotEmpty() } ?: otherUser.nickname,
        color = Color.Blue)
}

@Composable
fun TitleText(){
    Text(text="设置备注和标签",
        style = TextStyle(
            fontWeight = FontWeight.W900,
            fontSize = 20.sp,
            letterSpacing = 7.sp
        ),
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    )
}

@Composable
fun TextField(
    viewModel: NoteViewModel
){
    val noteText by viewModel.noteText.collectAsState()
    val otherUser by viewModel.otherUser.collectAsState()

    OutlinedTextField(
        value = noteText,
        onValueChange = { viewModel.updateNoteText(it) },
        label = { Text("请输入备注名称") },
        placeholder = { 
            Text(
                text = otherUser?.note?.takeIf { it.isNotEmpty() } ?: "新的备注名称"
            ) 
        },
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    )
}

@Composable
fun SystemText(systemText: String){
    Text(text = systemText)
}

@Composable
fun Top(viewModel: NoteViewModel){
    val context = LocalContext.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TextButton(onClick = { onCancel(context) }) {
            Text(text = "取消", fontSize = 16.sp)
        }
        Button(
            onClick = { onComplete(context, viewModel) },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00C853)
            )
        ) {
            Text(text = "完成", color = Color.White, fontSize = 16.sp)
        }
    }
}

fun onCancel(context: Context){
    Toast.makeText(context, "用户点击了取消", Toast.LENGTH_SHORT).show()
}

fun onComplete(context: Context, viewModel: NoteViewModel){
    viewModel.saveNote()
    Toast.makeText(context, "备注已保存", Toast.LENGTH_SHORT).show()
}

@Composable
fun Avatar() {

    Surface(
        shape = CircleShape
    ) {
        Image(
            painter = painterResource(id = R.drawable.test),
            contentDescription = null,
            modifier = Modifier.size(350.dp),
            contentScale = ContentScale.Crop
        )
    }

}