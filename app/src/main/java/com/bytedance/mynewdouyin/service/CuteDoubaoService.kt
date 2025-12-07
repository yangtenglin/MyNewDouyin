package com.bytedance.mynewdouyin.service

import android.util.Log
import com.bytedance.mynewdouyin.config.RetrofitConfig
import com.bytedance.mynewdouyin.service.model.AIRequest
import com.bytedance.mynewdouyin.service.model.AIMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * AI助手服务，负责处理AI API调用和数据解析
 */
class CuteDoubaoService @Inject constructor() {

    companion object {
        private const val TAG = "CuteDoubaoService"
    }

    private val aiModelApiService = RetrofitConfig.createService<AIModelApiService>()

    private val AI_API_KEY = com.bytedance.mynewdouyin.BuildConfig.AI_API_KEY

    private val AI_MODEL = com.bytedance.mynewdouyin.BuildConfig.AI_MODEL

    suspend fun getAIResponse(
        userInput: String,
        friendData: String = "",
        chatData: String = ""
    ): String {
        Log.d(TAG, "用户输入: $userInput")
        Log.d(TAG, "好友数据: $friendData")
        Log.d(TAG, "聊天数据: $chatData")
        
        return withContext(Dispatchers.IO) {
            try {
                val systemPrompt = buildSystemPrompt(friendData, chatData)
                Log.d(TAG, "系统提示: $systemPrompt")

                val messages = listOf(
                    AIMessage("system", systemPrompt),
                    AIMessage("user", userInput)
                )
                Log.d(TAG, "请求消息: $messages")

                val request = AIRequest(
                    model = AI_MODEL,
                    messages = messages
                )
                Log.d(TAG, "请求对象: $request")
                Log.d(TAG, "使用模型: $AI_MODEL")

                Log.d(TAG, "开始调用AI API...")
                val response = aiModelApiService.getAIResponse(
                    authorization = "Bearer $AI_API_KEY",
                    request = request
                )
                Log.d(TAG, "API调用成功，响应: $response")

                val aiReply = response.choices.firstOrNull()?.message?.content ?: "抱歉，我现在无法回答您的问题，请稍后再试。"
                Log.d(TAG, "AI回复: $aiReply")
                aiReply
            } catch (e: Exception) {
                Log.e(TAG, "AI API调用失败", e)
                "抱歉，我现在无法回答您的问题，请稍后再试。"
            }
        }
    }

    /**
     * 构建系统提示，包含好友数据和聊天数据
     */
    private fun buildSystemPrompt(friendData: String, chatData: String): String {
        val prompt = StringBuilder()
        prompt.append("你是一个AI助手，可以帮助用户分析好友数据和聊天数据。")
        
        if (friendData.isNotEmpty()) {
            prompt.append("\n\n好友数据：")
            prompt.append(friendData)
        }
        
        if (chatData.isNotEmpty()) {
            prompt.append("\n\n聊天数据：")
            prompt.append(chatData)
        }
        
        prompt.append("\n\n请根据用户的问题和提供的数据，给出友好、准确的回答。")
        
        return prompt.toString()
    }
}