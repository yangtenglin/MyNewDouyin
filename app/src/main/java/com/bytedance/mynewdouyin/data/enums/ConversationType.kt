package com.bytedance.mynewdouyin.data.enums

enum class ConversationType(val value: String) {
    PRIVATE("private"),
    SYSTEM("system");

    companion object {
        fun fromValue(value: String): ConversationType {
            return values().find { it.value == value } ?: PRIVATE
        }
    }
}