package com.bytedance.mynewdouyin.data.local.database.converters

import androidx.room.TypeConverter
import com.bytedance.mynewdouyin.data.enums.ConversationType
import com.bytedance.mynewdouyin.data.enums.MsgContentType
import com.bytedance.mynewdouyin.data.enums.MsgStatus
import com.bytedance.mynewdouyin.data.enums.SystemMsgType
import com.bytedance.mynewdouyin.data.enums.UserType

class MessageTypeConverters {

    @TypeConverter
    fun fromMsgContentType(value: String?): MsgContentType {
        return value?.let { MsgContentType.fromValue(it) } ?: MsgContentType.TEXT
    }

    @TypeConverter
    fun toMsgContentType(type: MsgContentType?): String {
        return type?.value ?: MsgContentType.TEXT.value
    }

    @TypeConverter
    fun fromMsgStatus(value: String?): MsgStatus {
        return value?.let { MsgStatus.fromValue(it) } ?: MsgStatus.UNREAD
    }

    @TypeConverter
    fun toMsgStatus(status: MsgStatus?): String {
        return status?.value ?: MsgStatus.UNREAD.value
    }

    @TypeConverter
    fun fromSystemMsgType(value: String?): SystemMsgType {
        return value?.let { SystemMsgType.fromValue(it) } ?: SystemMsgType.NOTIFICATION
    }

    @TypeConverter
    fun toSystemMsgType(type: SystemMsgType?): String {
        return type?.value ?: SystemMsgType.NOTIFICATION.value
    }

    @TypeConverter
    fun fromConversationType(value: String?): ConversationType {
        return value?.let { ConversationType.fromValue(it) } ?: ConversationType.PRIVATE
    }

    @TypeConverter
    fun toConversationType(type: ConversationType?): String {
        return type?.value ?: ConversationType.PRIVATE.value
    }

    @TypeConverter
    fun fromUserType(value: String?): UserType {
        return value?.let { UserType.fromValue(it) } ?: UserType.NORMAL_USER
    }

    @TypeConverter
    fun toUserType(type: UserType?): String {
        return type?.value ?: UserType.NORMAL_USER.value
    }
}