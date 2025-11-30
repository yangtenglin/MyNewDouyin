package com.bytedance.mynewdouyin

import android.app.Application
import com.bytedance.mynewdouyin.data.dispatcher.MessageDispatcher
import dagger.hilt.android.HiltAndroidApp
import jakarta.inject.Inject

/**
 * 提供依赖注入
 */
@HiltAndroidApp
class MyApplication : Application(){

    @Inject
    lateinit var messageDispatcher: MessageDispatcher

    override fun onCreate() {
        super.onCreate()
        // 启动消息分发器
        messageDispatcher.start()
    }

    override fun onTerminate() {
        super.onTerminate()
        // 停止消息分发器
        messageDispatcher.stop()
    }
}