package com.bytedance.mynewdouyin.data.enums

import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter

enum class MsgStatus(val value: String) {
    UNREAD("unread"),
    READ("read"),
    PROCESSED("processed"),
    EXPIRED("expired"),
    DELETED("deleted");

    companion object {

        fun fromValue(value: String): MsgStatus {

            return MsgStatus.values().find { it.value == value } ?: UNREAD
        }
    }
}

/**
 * Gson类型适配器，用于MsgContentType枚举类的序列化和反序列化
 */
class MsgContentTypeAdapter : TypeAdapter<MsgContentType>() {
    override fun write(out: JsonWriter, value: MsgContentType?) {
        if (value == null) {
            out.nullValue()
        } else {
            out.value(value.value)
        }
    }

    override fun read(reader: JsonReader): MsgContentType {
        return when (reader.peek()) {
            com.google.gson.stream.JsonToken.NULL -> {
                reader.nextNull()
                MsgContentType.TEXT
            }
            else -> {
                val value = reader.nextString()
                MsgContentType.fromValue(value)
            }
        }
    }
}

class MsgStatusAdapter : TypeAdapter<MsgStatus>() {
    override fun write(out: JsonWriter, value: MsgStatus?) {
        if (value == null) {
            out.nullValue()
        } else {
            out.value(value.value)
        }
    }

    override fun read(reader: JsonReader): MsgStatus {
        return when (reader.peek()) {
            com.google.gson.stream.JsonToken.NULL -> {
                reader.nextNull()
                MsgStatus.UNREAD
            }
            else -> {
                val value = reader.nextString()
                MsgStatus.fromValue(value)
            }
        }
    }
}

