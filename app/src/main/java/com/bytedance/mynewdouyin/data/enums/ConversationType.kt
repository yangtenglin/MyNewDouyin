package com.bytedance.mynewdouyin.data.enums

import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter

enum class ConversationType(val value: String) {
    PRIVATE("private"),
    SYSTEM("system");

    companion object {
        fun fromValue(value: String): ConversationType {
            return values().find { it.value == value } ?: PRIVATE
        }
    }
}

/**
 * Gson类型适配器，用于ConversationType枚举类的序列化和反序列化
 */
class ConversationTypeAdapter : TypeAdapter<ConversationType>() {
    override fun write(out: JsonWriter, value: ConversationType?) {
        if (value == null) {
            out.nullValue()
        } else {
            out.value(value.value)
        }
    }

    override fun read(reader: JsonReader): ConversationType? {
        return when (reader.peek()) {
            com.google.gson.stream.JsonToken.NULL -> {
                reader.nextNull()
                null
            }
            else -> {
                val value = reader.nextString()
                ConversationType.fromValue(value)
            }
        }
    }
}