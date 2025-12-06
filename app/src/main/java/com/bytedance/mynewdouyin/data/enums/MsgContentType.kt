package com.bytedance.mynewdouyin.data.enums

enum class MsgContentType(val value: String) {
    TEXT("text"),
    IMAGE("image"),
    VIDEO("video"),
    VOICE("voice"),
    OPERATIONAL("operational"),
    SYSTEM("system");

    companion object {

        fun fromValue(value: String): MsgContentType {

            return values().find { it.value == value } ?: TEXT
        }
    }
}