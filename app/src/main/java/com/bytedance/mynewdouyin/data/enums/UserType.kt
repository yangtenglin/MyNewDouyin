package com.bytedance.mynewdouyin.data.enums

import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter


enum class UserType(val value: String) {
    NORMAL_USER("normal_user"),
    SYSTEM_USER("system_user");

    companion object {
        fun fromValue(value: String): UserType {
            return UserType.values().find { it.value == value } ?: NORMAL_USER
        }
    }
}

/**
 * Gson类型适配器，用于UserType枚举类的序列化和反序列化
 */
class UserTypeAdapter : TypeAdapter<UserType>() {
    override fun write(out: JsonWriter, value: UserType?) {
        if (value == null) {
            out.nullValue()
        } else {
            out.value(value.value)
        }
    }

    override fun read(reader: JsonReader): UserType? {
        return when (reader.peek()) {
            com.google.gson.stream.JsonToken.NULL -> {
                reader.nextNull()
                null
            }
            else -> {
                val value = reader.nextString()
                UserType.fromValue(value)
            }
        }
    }
}