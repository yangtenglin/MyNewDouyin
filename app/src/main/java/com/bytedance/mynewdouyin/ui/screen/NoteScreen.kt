package com.bytedance.mynewdouyin.ui.screen

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.bytedance.mynewdouyin.constants.SystemText
import com.bytedance.mynewdouyin.viewmodel.NoteViewModel

private const val TAG = "NoteScreen"

@Composable
fun NoteScreen(
    userId: String,
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: NoteViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    LaunchedEffect(userId) {
        viewModel.setUserId(userId)
    }

    // 获取用户信息
    val otherUser by viewModel.otherUser.collectAsState()
    val noteText by viewModel.noteText.collectAsState()
    val phoneText by viewModel.phoneText.collectAsState()
    val photoUrls by viewModel.photoUrls.collectAsState()
    
    // 电话号码校验状态
    val isPhoneValid by remember { derivedStateOf { viewModel.isValidPhone() } }

    var selectedImageIndex by remember { mutableStateOf(-1) }
    val isUploading by viewModel.isUploading.collectAsState()
    
    // 初始化照片URL
    LaunchedEffect(otherUser) {
        otherUser?.let {
            Log.d(TAG, "初始化用户数据，id: ${it.id}, note: ${it.note}, photos: ${it.photoOne}, ${it.photoTwo}, ${it.photoThree}")
            viewModel.updateNoteText(it.note ?: "")
            viewModel.updatePhoneText(it.phoneNumber ?: "")
            viewModel.initPhotoUrls(it.photoOne, it.photoTwo, it.photoThree)
        }
    }
    
    // 图片选择启动器
    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        Log.d(TAG, "图片选择结果返回，resultCode: ${result.resultCode}, hasData: ${result.data != null}")
        if (result.resultCode == android.app.Activity.RESULT_OK && result.data != null) {
            val imageUri = result.data?.data
            Log.d(TAG, "图片选择成功，Uri: $imageUri")
            imageUri?.let { uri ->
                if (selectedImageIndex != -1) {
                    Log.d(TAG, "开始上传选择的图片，索引: $selectedImageIndex")
                    viewModel.uploadImageToOss(context, uri, selectedImageIndex)
                }
            }
        } else {
            Log.d(TAG, "图片选择取消或失败，resultCode: ${result.resultCode}")
        }
    }
    
    // 启动图片选择
    fun startImagePicker(index: Int) {
        Log.d(TAG, "用户开始选择照片，索引: $index")
        selectedImageIndex = index
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "image/*"
        pickImageLauncher.launch(intent)
    }

    Column(
        modifier =  Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp),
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
        
        // 照片备注部分
        SystemText("照片备注")
        PhotoSection(
            photoUrls = photoUrls,
            onAddPhoto = { index -> startImagePicker(index) },
            onRemovePhoto = { index -> viewModel.updatePhotoUrl(index, null) }
        )
        
        // 上传状态提示
        if (isUploading) {
            Text(
                text = "上传中...",
                fontSize = 14.sp,
                color = Color(0xFF00C853),
                modifier = Modifier
                    .padding(top = 8.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}



@Composable
fun PhotoSection(
    photoUrls: List<String?>,
    onAddPhoto: (Int) -> Unit,
    onRemovePhoto: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        for (i in 0..2) {
            val photoUrl = photoUrls[i]
            PhotoItem(
                url = photoUrl,
                index = i,
                isLastEmpty = photoUrl == null,
                onAddPhoto = onAddPhoto,
                onRemovePhoto = onRemovePhoto
            )
        }
    }
}

@Composable
fun PhotoItem(
    url: String?,
    index: Int,
    isLastEmpty: Boolean,
    onAddPhoto: (Int) -> Unit,
    onRemovePhoto: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .size(100.dp)
            .background(Color(0xFFF8F8F8), RoundedCornerShape(12.dp))
            .clickable {
                if (url == null) {
                    Log.d(TAG, "点击空照片位置，索引: $index")
                    onAddPhoto(index)
                }
            }
    ) {
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = "Photo ${index + 1}",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Image(
                imageVector = Icons.Filled.Clear,
                contentDescription = "Remove photo",
                colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier
                    .size(24.dp)
                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50.dp))
                    .padding(4.dp)
                    .align(Alignment.TopEnd)
                    .clickable {
                        Log.d(TAG, "用户点击删除照片按钮，索引: $index, 当前URL: $url")
                        onRemovePhoto(index)
                        Log.d(TAG, "照片删除成功，索引: $index")
                    }
            )
        } else {
            Image(
                imageVector = Icons.Filled.Add,
                contentDescription = "Add photo",
                colorFilter = ColorFilter.tint(Color.Gray),
                modifier = Modifier
                    .size(48.dp)
                    .align(Alignment.Center)
            )
            Text(
                text = "添加照片",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
            )
        }
    }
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
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier
                .width(50.dp)
                .height(30.dp)

        ) {
            Text(
                text = "退出",
                fontSize = 16.sp,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Button(
            modifier = Modifier.size(width = 50.dp, height = 30.dp),
            onClick = { onComplete(context, viewModel, navController) },
            enabled = (viewModel.isValidPhone() || phoneText.isEmpty()),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00C853),
                disabledContainerColor = Color(0xFFA5D6A7),
            ),
            shape = RoundedCornerShape(6.dp),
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
