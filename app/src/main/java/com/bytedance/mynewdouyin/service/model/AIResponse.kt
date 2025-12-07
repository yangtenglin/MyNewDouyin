package com.bytedance.mynewdouyin.service.model

data class AIResponse(
    val id: String,
    val object_type: String,
    val created: Long,
    val model: String,
    val choices: List<AIChoice>,
    val usage: AIUsage
)

data class AIChoice(
    val index: Int,
    val message: AIMessage,
    val finish_reason: String
)

data class AIUsage(
    val prompt_tokens: Int,
    val completion_tokens: Int,
    val total_tokens: Int
)