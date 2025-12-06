package com.bytedance.mynewdouyin.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * 时间格式化工具类
 */
object TimeFormatUtils {

    /**
     * 会话列表时间文案规则（保持原有规则不变）
     * - 1 分钟内：刚刚
     * - 1 小时内：xx 分钟前
     * - 今天：xx:xx
     * - 昨天：昨天 xx:xx
     * - 7 天内：x 天前
     * - 其他：MM-dd
     */
    fun formatMessageTime(ts: Long): String {
        val currentTime = System.currentTimeMillis()
        val diff = currentTime - ts
        
        val calendar = Calendar.getInstance()
        val messageTime = Calendar.getInstance().apply { timeInMillis = ts }
        
        // 获取当前日期部分
        val today = Calendar.getInstance().apply { 
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0) 
        }
        
        val yesterday = Calendar.getInstance().apply { 
            timeInMillis = today.timeInMillis - 24 * 60 * 60 * 1000 
        }
        
        val sevenDaysAgo = Calendar.getInstance().apply { 
            timeInMillis = today.timeInMillis - 7 * 24 * 60 * 60 * 1000 
        }
        
        // 根据时间戳与当前时间的比较进行不同格式显示
        return when {
            diff < 60 * 1000 -> {
                "刚刚"
            }
            diff < 60 * 60 * 1000 -> {
                val minutes = (diff / (60 * 1000)).toInt()
                "${minutes}分钟前"
            }
            messageTime.after(today) -> {
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts))
            }
            messageTime.after(yesterday) -> {
                "昨天 " + SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts))
            }
            messageTime.after(sevenDaysAgo) -> {
                val days = ((currentTime - ts) / (24 * 60 * 60 * 1000)).toInt()
                "${days}天前"
            }
            else -> {
                SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date(ts))
            }
        }
    }
    
    /**
     * 聊天界面消息时间文案规则
     * - 1 分钟内：刚刚
     * - 1 小时内：xx 分钟前
     * - 今天：xx:xx
     * - 昨天：昨天 xx:xx
     * - 其他：MM-dd xx:xx
     */
    fun formatChatMessageTime(ts: Long): String {
        val currentTime = System.currentTimeMillis()
        val diff = currentTime - ts
        
        val calendar = Calendar.getInstance()
        val messageTime = Calendar.getInstance().apply { timeInMillis = ts }
        
        // 获取当前日期部分
        val today = Calendar.getInstance().apply { 
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0) 
        }
        
        val yesterday = Calendar.getInstance().apply { 
            timeInMillis = today.timeInMillis - 24 * 60 * 60 * 1000 
        }
        
        return when {
            diff < 60 * 1000 -> {
                "刚刚"
            }
            diff < 60 * 60 * 1000 -> {
                val minutes = (diff / (60 * 1000)).toInt()
                "${minutes}分钟前"
            }
            messageTime.after(today) -> {
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts))
            }
            messageTime.after(yesterday) -> {
                "昨天 " + SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts))
            }
            else -> {
                SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(ts))
            }
        }
    }
    
    /**
     * 格式化时间为HH:mm
     */
    fun formatTime(ts: Long): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts))
    }
    
    /**
     * 格式化日期为MM-dd
     */
    fun formatDate(ts: Long): String {
        return SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date(ts))
    }
    
    /**
     * 格式化日期时间为yyyy-MM-dd HH:mm:ss
     */
    fun formatDateTime(ts: Long): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(ts))
    }
}

fun Long.toMessageTime(): String {
    return TimeFormatUtils.formatMessageTime(this)
}
