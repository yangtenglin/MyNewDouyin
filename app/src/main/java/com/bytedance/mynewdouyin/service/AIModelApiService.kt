package com.bytedance.mynewdouyin.service

import com.bytedance.mynewdouyin.service.model.AIResponse
import com.bytedance.mynewdouyin.service.model.AIRequest
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Header

/**
 * AI大模型API服务接口
 */
interface AIModelApiService {

    @POST("chat/completions")
    suspend fun getAIResponse(
        @Header("Authorization") authorization: String,
        @Body request: AIRequest
    ): AIResponse
}