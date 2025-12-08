package com.bytedance.mynewdouyin.utils

import android.content.Context
import com.alibaba.sdk.android.oss.OSSClient
import com.alibaba.sdk.android.oss.callback.OSSCompletedCallback
import com.alibaba.sdk.android.oss.common.auth.OSSPlainTextAKSKCredentialProvider
import com.alibaba.sdk.android.oss.model.PutObjectRequest
import com.alibaba.sdk.android.oss.model.PutObjectResult

class OssUtil(private val context: Context) {

    // TODO(使用配置类)
    private val endpoint = "oss-cn-hangzhou.aliyuncs.com"
    private val accessKeyId = "REDACTED"
    private val accessKeySecret = "REDACTED"
    val bucketName = "mydouyin-lin"

    // Using plain text credential provider which doesn't require securityToken
    private val credentialProvider = OSSPlainTextAKSKCredentialProvider(accessKeyId, accessKeySecret)

    val oss = OSSClient(context.applicationContext, endpoint, credentialProvider)

    /**
     * 异步上传文件
     */
    fun uploadFileAsync(
        objectKey: String,
        localFilePath: String,
        callback: OSSCompletedCallback<PutObjectRequest, PutObjectResult>
    ) {
        val putObjectRequest = PutObjectRequest(bucketName, objectKey, localFilePath)
        oss.asyncPutObject(putObjectRequest, callback)
    }
    
    /**
     * 获取完整的文件URL
     */
    fun getFileUrl(objectKey: String): String {
        return "https://$bucketName.$endpoint/$objectKey"
    }
}