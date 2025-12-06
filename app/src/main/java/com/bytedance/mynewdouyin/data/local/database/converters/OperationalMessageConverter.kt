package com.bytedance.mynewdouyin.data.local.database.converters

import com.bytedance.mynewdouyin.data.model.OperationalMessageModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import jakarta.inject.Inject

class OperationalMessageConverter @Inject constructor() {

    private val gson = Gson()

    fun parseOperationalMessage(json: String): OperationalMessageModel {
        return try {
            gson.fromJson(json, object : TypeToken<OperationalMessageModel>() {}.type)
        } catch (e: Exception) {
            OperationalMessageModel(
                title = "",
                content = json,
                buttons = emptyList()
            )
        }
    }

    fun toJson(model: OperationalMessageModel): String {
        return gson.toJson(model)
    }
}