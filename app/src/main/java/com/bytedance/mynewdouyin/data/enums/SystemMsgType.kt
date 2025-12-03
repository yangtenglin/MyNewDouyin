package com.bytedance.mynewdouyin.data.enums

enum class SystemMsgType(val value: String) {
    NOTIFICATION("notification"),
    INTERACTION("interaction"),
    ANNOUNCEMENT("announcement"),
    ACTION_REQUIRED("action_required");

    companion object {
        fun fromValue(value: String): SystemMsgType {
            return values().find { it.value == value } ?: NOTIFICATION
        }
    }
}