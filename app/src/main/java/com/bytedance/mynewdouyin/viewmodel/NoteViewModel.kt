package com.bytedance.mynewdouyin.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alibaba.sdk.android.oss.ClientException
import com.alibaba.sdk.android.oss.ServiceException
import com.bytedance.mynewdouyin.data.model.OtherUserModel
import com.bytedance.mynewdouyin.data.respository.OtherUserRepository
import com.bytedance.mynewdouyin.utils.OssUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val otherUserRepository: OtherUserRepository
) : ViewModel() {
    private val _userId = MutableStateFlow("")
    private val _noteText = MutableStateFlow("")
    private val _phoneText = MutableStateFlow("")
    private val _photoUrls = MutableStateFlow<List<String?>>(listOf(null, null, null))
    private val _isUploading = MutableStateFlow(false)
    
    val userId: StateFlow<String> = _userId
    val noteText: StateFlow<String> = _noteText
    val phoneText: StateFlow<String> = _phoneText
    val photoUrls: StateFlow<List<String?>> = _photoUrls
    val isUploading: StateFlow<Boolean> = _isUploading
    
    /**
     * 将图片上传到OSS
     */
    fun uploadImageToOss(
        context: Context,
        imageUri: Uri,
        index: Int
    ) {
        _isUploading.value = true
        Log.d(TAG, "开始上传照片，索引: $index, Uri: $imageUri")
        
        try {
            val ossUtil = OssUtil(context)
            // 生成OSS上的文件路径
            val objectKey = "photos/${UUID.randomUUID()}.jpg"
            Log.d(TAG, "OSS文件路径: $objectKey")
            
            // 使用OSS SDK的PutObjectRequest直接从Uri上传
            val putObjectRequest = com.alibaba.sdk.android.oss.model.PutObjectRequest(
                ossUtil.bucketName, 
                objectKey, 
                imageUri
            )
            
            // 异步上传
            ossUtil.oss.asyncPutObject(putObjectRequest, object : com.alibaba.sdk.android.oss.callback.OSSCompletedCallback<com.alibaba.sdk.android.oss.model.PutObjectRequest, com.alibaba.sdk.android.oss.model.PutObjectResult> {
                override fun onSuccess(request: com.alibaba.sdk.android.oss.model.PutObjectRequest?, result: com.alibaba.sdk.android.oss.model.PutObjectResult?) {
                    Log.d(TAG, "OSS上传成功，ETag: ${result?.eTag}")
                    val url = ossUtil.getFileUrl(objectKey)
                    Log.d(TAG, "生成文件URL: $url")
                    updatePhotoUrl(index, url)
                    _isUploading.value = false
                    Log.d(TAG, "照片上传完成，索引: $index")
                }
                
                override fun onFailure(request: com.alibaba.sdk.android.oss.model.PutObjectRequest?, clientException: ClientException?, serviceException: ServiceException?) {
                    Log.e(TAG, "OSS上传失败", clientException)
                    if (serviceException != null) {
                        Log.e(TAG, "ServiceException: ${serviceException.statusCode}, ${serviceException.errorCode}, ${serviceException.message}")
                    }
                    _isUploading.value = false
                }
            })
        } catch (e: Exception) {
            Log.e(TAG, "照片上传失败，索引: $index", e)
            e.printStackTrace()
            _isUploading.value = false
        }
    }
    
    val otherUser: StateFlow<OtherUserModel?> = _userId
        .flatMapLatest { id ->
            otherUserRepository.observeOtherUser(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // 当otherUser变化时，初始化照片URL
    fun initPhotoUrls(photoOne: String?, photoTwo: String?, photoThree: String?) {
        _photoUrls.value = listOf(photoOne, photoTwo, photoThree)
    }

    fun updateNoteText(text: String) {
        _noteText.value = text
    }

    fun updatePhoneText(text: String) {
        _phoneText.value = text
    }

    fun updatePhotoUrl(index: Int, url: String?) {
        if (index in 0..2) {
            val newUrls = _photoUrls.value.toMutableList()
            newUrls[index] = url
            _photoUrls.value = newUrls
        }
    }

    // 验证电话号码是否有效（1开头且11位）
    fun isValidPhone(): Boolean {
        val phone = _phoneText.value
        return phone.matches(Regex("^1\\d{10}$")) || phone.isEmpty()
    }

    fun saveNote() {
        viewModelScope.launch {
            if (userId.value.isNotEmpty() && isValidPhone()) {
                otherUserRepository.updateNote(userId.value, _noteText.value)
                otherUserRepository.updatePhone(userId.value, _phoneText.value)
                
                val urls = _photoUrls.value
                otherUserRepository.updatePhotos(
                    userId.value,
                    urls[0],
                    urls[1],
                    urls[2]
                )
            }
        }
    }

    fun setUserId(id: String) {
        _userId.value = id
    }
    
    companion object {
        private const val TAG = "NoteViewModel"
    }
}