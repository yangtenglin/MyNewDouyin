package com.bytedance.mynewdouyin.service.model

data class AIRequest(
    val model: String,
    val messages: List<AIMessage>,
    val temperature: Double = 0.7,
    val max_tokens: Int = 10240
)

data class AIMessage(
    val role: String,
    val content: String
)