package com.bytedance.mynewdouyin.ui.screen

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.bytedance.mynewdouyin.data.model.ConversationModel

@Composable
fun DataDashboardScreen(
    conversations: List<ConversationModel>,
    dailyUnreadCount: Int,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(true) }

    var webView by remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(dailyUnreadCount) {
        val htmlContent = generateDashboardHtml(dailyUnreadCount)
        webView?.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
    }

    @SuppressLint("SetJavaScriptEnabled")
    AndroidView(
        factory = { 
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.defaultTextEncodingName = "UTF-8"
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        isLoading = false
                    }
                }
                
                // 初始加载
                val initialHtml = generateDashboardHtml(dailyUnreadCount)
                loadDataWithBaseURL(null, initialHtml, "text/html", "UTF-8", null)
                
                webView = this
            }
        },
        modifier = modifier.fillMaxSize()
    )

    // 显示加载指示器
    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

private fun generateDashboardHtml(unreadCount: Int): String {
    return """
    <!DOCTYPE html>
    <html lang="zh-CN">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>数据看板</title>
        <style>
            * {
                margin: 0;
                padding: 0;
                box-sizing: border-box;
            }
            body {
                font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif;
                background-color: #f5f7fa;
                color: #333;
                line-height: 1.6;
            }
            .container {
                max-width: 800px;
                margin: 0 auto;
                padding: 20px;
            }
            h1 {
                text-align: center;
                color: #1976d2;
                margin-bottom: 30px;
                font-size: 28px;
            }
            .dashboard-card {
                background-color: white;
                border-radius: 12px;
                padding: 24px;
                margin-bottom: 20px;
                box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
            }
            .card-title {
                font-size: 20px;
                font-weight: 600;
                margin-bottom: 16px;
                color: #2c3e50;
            }
            .stat-item {
                display: flex;
                justify-content: space-between;
                align-items: center;
                padding: 12px 0;
                border-bottom: 1px solid #e0e0e0;
            }
            .stat-item:last-child {
                border-bottom: none;
            }
            .stat-label {
                font-size: 16px;
                color: #7f8c8d;
            }
            .stat-value {
                font-size: 24px;
                font-weight: bold;
                color: #27ae60;
            }
            .highlight {
                background-color: #fff3cd;
                padding: 2px 8px;
                border-radius: 4px;
                color: #856404;
            }
            .chart-container {
                height: 200px;
                margin-top: 20px;
                display: flex;
                align-items: center;
                justify-content: center;
            }
            .bar-chart {
                display: flex;
                align-items: flex-end;
                height: 100%;
                gap: 12px;
            }
            .bar {
                flex: 1;
                background-color: #3498db;
                border-radius: 4px 4px 0 0;
                position: relative;
                transition: all 0.3s ease;
            }
            .bar:hover {
                background-color: #2980b9;
                transform: scaleY(1.05);
            }
            .bar-label {
                position: absolute;
                bottom: -25px;
                left: 50%;
                transform: translateX(-50%);
                font-size: 12px;
                color: #7f8c8d;
            }
            .bar-value {
                position: absolute;
                top: -25px;
                left: 50%;
                transform: translateX(-50%);
                font-size: 14px;
                font-weight: bold;
                color: #2c3e50;
            }
        </style>
    </head>
    <body>
        <div class="container">
            <h1> 数据看板</h1>
            
            <div class="dashboard-card">
                <h2 class="card-title"> 消息统计</h2>
                <div class="stat-item">
                    <span class="stat-label">今日未读消息数</span>
                    <span class="stat-value highlight">$unreadCount</span>
                </div>
            </div>
            

        </div>
    </body>
    </html>
    """.trimIndent()
}