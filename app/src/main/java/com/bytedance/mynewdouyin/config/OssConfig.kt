package com.bytedance.mynewdouyin.config

data class OssConfig(
    val endpoint: String,
    val accessKeyId: String,
    val accessKeySecret: String,
    val bucketName: String
)