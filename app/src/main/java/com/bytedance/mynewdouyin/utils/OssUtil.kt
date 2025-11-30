package com.bytedance.mynewdouyin.utils

import android.content.Context
import com.alibaba.sdk.android.oss.OSS
import com.alibaba.sdk.android.oss.OSSClient
import com.alibaba.sdk.android.oss.callback.OSSCompletedCallback
import com.alibaba.sdk.android.oss.callback.OSSProgressCallback
import com.alibaba.sdk.android.oss.common.auth.OSSPlainTextAKSKCredentialProvider
import com.alibaba.sdk.android.oss.model.GetObjectRequest
import com.alibaba.sdk.android.oss.model.GetObjectResult
import com.alibaba.sdk.android.oss.model.PutObjectRequest
import com.alibaba.sdk.android.oss.model.PutObjectResult

class OssUtil(private val context: Context) {

    // These values should be obtained from your server or configuration
    private val endpoint = "oss-cn-hangzhou.aliyuncs.com"
    private val accessKeyId = "REDACTED"
    private val accessKeySecret = "REDACTED"
    private val bucketName = "mydouyin-lin"

    // Using plain text credential provider which doesn't require securityToken
    private val credentialProvider = OSSPlainTextAKSKCredentialProvider(accessKeyId, accessKeySecret)

    val oss = OSSClient(context.applicationContext, endpoint, credentialProvider)

    /**
     * 下载文件
     * @param bucketName 存储桶名称
     * @param objectKey 文件在OSS上的路径
     * @param localFilePath 本地保存路径
     * @param progressCallback 下载进度回调
     * @param completedCallback 下载完成回调
     */
    fun downloadFile(
        objectKey: String,
        localFilePath: String,
        progressCallback: OSSProgressCallback<GetObjectRequest>? = null,
        completedCallback: OSSCompletedCallback<GetObjectRequest, GetObjectResult>
    ) {
        val getObjectRequest = GetObjectRequest(bucketName, objectKey)
        getObjectRequest.setProgressListener(progressCallback)
        oss.asyncGetObject(getObjectRequest, completedCallback)
    }
}