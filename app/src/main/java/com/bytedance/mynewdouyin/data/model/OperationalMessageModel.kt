package com.bytedance.mynewdouyin.data.model

data class OperationalMessageModel(
    val title: String,           // 消息标题
    val content: String,         // 消息内容
    val buttons: List<MessageButton>, // 按钮列表
    val imageUrl: String? = null // 图片URL
)

data class MessageButton(
    val text: String,          // 按钮文字
    val type: String,          // 按钮类型
    val action: String,        // 按钮点击后的动作
    val actionParams: Map<String, String>? = null // 动作参数
)