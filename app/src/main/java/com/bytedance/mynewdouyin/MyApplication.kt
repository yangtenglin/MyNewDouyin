package com.bytedance.mynewdouyin

import android.app.Application
import android.content.Context
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.CachePolicy
import coil3.request.crossfade
import coil3.util.DebugLogger
import coil3.util.Logger
import com.alibaba.sdk.android.oss_android_sdk.BuildConfig
import com.bytedance.mynewdouyin.data.dispatcher.MessageDispatcher
import dagger.hilt.android.HiltAndroidApp
import jakarta.inject.Inject
import okhttp3.OkHttpClient
import okio.Path.Companion.toOkioPath
import java.util.concurrent.TimeUnit

/**
 * 提供依赖注入
 */
@HiltAndroidApp
class MyApplication : Application(), SingletonImageLoader.Factory{

    @Inject
    lateinit var messageDispatcher: MessageDispatcher

    override fun onCreate() {
        super.onCreate()
        // 启动消息分发器
        // messageDispatcher.start() 默认不启动
    }

    override fun onTerminate() {
        super.onTerminate()
        // 停止消息分发器
        messageDispatcher.stop()
    }

    override fun newImageLoader(context: Context): ImageLoader =
        ImageLoader.Builder(context)
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, 0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(filesDir.resolve("coil_cache").toOkioPath())
                    .maxSizeBytes(1024 * 1024 * 100)
                    .build()
            }
            .components {
                val okHttpClient = OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS) // 连接超时 10 秒
                    .readTimeout(10, TimeUnit.SECONDS)    // 读取超时 10 秒
                    .writeTimeout(10, TimeUnit.SECONDS)   // 写入超时 10 秒
                    .retryOnConnectionFailure(true) // 网络连接失败时重试
                    .build()
                add(OkHttpNetworkFetcherFactory(callFactory = { okHttpClient }))
            }
            .crossfade(true)
            .apply {
                if (BuildConfig.DEBUG) {
                    logger(DebugLogger(Logger.Level.Verbose))
                }
            }
            .build()
}