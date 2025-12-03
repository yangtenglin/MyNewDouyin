package com.bytedance.mynewdouyin.data.enums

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

