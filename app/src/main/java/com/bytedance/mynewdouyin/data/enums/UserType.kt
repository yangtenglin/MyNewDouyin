package com.bytedance.mynewdouyin.data.enums


enum class UserType(val value: String) {
    NORMAL_USER("normal_user"),
    SYSTEM_USER("system_user");

    companion object {
        fun fromValue(value: String): UserType {
            return UserType.values().find { it.value == value } ?: NORMAL_USER
        }
    }
}