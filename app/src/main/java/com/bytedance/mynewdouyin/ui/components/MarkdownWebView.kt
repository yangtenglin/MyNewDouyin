package com.bytedance.mynewdouyin.ui.components

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun MarkdownWebView(
    markdownText: String,
    modifier: Modifier = Modifier
) {
    var webViewHeight by remember { mutableStateOf(200.dp) }
    val context = LocalContext.current

    val htmlContent = generateHtmlFromMarkdown(markdownText)

    @SuppressLint("SetJavaScriptEnabled")
    AndroidView(
        factory = {
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.defaultTextEncodingName = "UTF-8"
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                settings.builtInZoomControls = false
                settings.displayZoomControls = false
                settings.textZoom = 100
                settings.domStorageEnabled = true
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        evaluateJavascript("javascript:window.Android.getHeight(document.body.scrollHeight);") { height ->
                            val cleanedHeight = height.replace("\"", "").toIntOrNull() ?: 200
                            webViewHeight = (cleanedHeight * context.resources.displayMetrics.density / 1.2).dp
                        }
                    }
                }
                addJavascriptInterface(object {
                    @android.webkit.JavascriptInterface
                    fun getHeight(height: Int) {
                        webViewHeight = (height * context.resources.displayMetrics.density / 1.2).dp
                    }
                }, "Android")
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .height(webViewHeight)
    ) {
        it.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
    }
}

private fun generateHtmlFromMarkdown(markdown: String): String {
    return """
    <!DOCTYPE html>
    <html>
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
        <style>
            * {
                margin: 0;
                padding: 0;
                box-sizing: border-box;
            }
            body {
                font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif;
                font-size: 14px;
                line-height: 1.6;
                color: #333;
                background-color: transparent;
                padding: 16px;
            }
            h1 {
                font-size: 24px;
                font-weight: bold;
                margin: 16px 0 8px 0;
                color: #222;
            }
            h2 {
                font-size: 20px;
                font-weight: bold;
                margin: 14px 0 7px 0;
                color: #222;
            }
            h3 {
                font-size: 18px;
                font-weight: bold;
                margin: 12px 0 6px 0;
                color: #222;
            }
            p {
                margin: 8px 0;
            }
            ul, ol {
                margin: 8px 0 8px 20px;
            }
            li {
                margin: 4px 0;
            }
            code {
                background-color: #f5f5f5;
                padding: 2px 6px;
                border-radius: 4px;
                font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
                font-size: 13px;
            }
            pre {
                background-color: #f5f5f5;
                padding: 12px;
                border-radius: 8px;
                overflow-x: auto;
                margin: 12px 0;
            }
            pre code {
                background-color: transparent;
                padding: 0;
                border-radius: 0;
            }
            a {
                color: #1976d2;
                text-decoration: none;
            }
            a:hover {
                text-decoration: underline;
            }
            img {
                max-width: 100%;
                height: auto;
                border-radius: 8px;
                margin: 8px 0;
            }
            blockquote {
                border-left: 4px solid #ddd;
                padding-left: 12px;
                margin: 12px 0;
                color: #666;
            }
            table {
                border-collapse: collapse;
                width: 100%;
                margin: 12px 0;
            }
            th, td {
                border: 1px solid #ddd;
                padding: 8px 12px;
                text-align: left;
            }
            th {
                background-color: #f5f5f5;
                font-weight: bold;
            }
        </style>
    </head>
    <body>
        ${convertMarkdownToHtml(markdown)}
    </body>
    </html>
    """.trimIndent()
}

private fun convertMarkdownToHtml(markdown: String): String {
    // 简单的Markdown到HTML转换
    return markdown
        // 标题
        .replace(Regex("^# (.*)$", RegexOption.MULTILINE), "<h1>$1</h1>")
        .replace(Regex("^## (.*)$", RegexOption.MULTILINE), "<h2>$1</h2>")
        .replace(Regex("^### (.*)$", RegexOption.MULTILINE), "<h3>$1</h3>")
        // 粗体
        .replace(Regex("\\*\\*(.*?)\\*\\*"), "<strong>$1</strong>")
        .replace(Regex("__(.*?)__"), "<strong>$1</strong>")
        // 斜体
        .replace(Regex("\\*(.*?)\\*"), "<em>$1</em>")
        .replace(Regex("_(.*?)_"), "<em>$1</em>")
        // 代码块
        .replace(Regex("```(\\w*?)\\n([\\s\\S]*?)```", RegexOption.MULTILINE), "<pre><code>$2</code></pre>")
        // 行内代码
        .replace(Regex("`(.*?)`"), "<code>$1</code>")
        // 链接
        .replace(Regex("\\[(.*?)\\]\\((.*?)\\)"), "<a href=\"$2\">$1</a>")
        // 图片
        .replace(Regex("!\\[(.*?)\\]\\((.*?)\\)"), "<img src=\"$2\" alt=\"$1\">")
        // 引用
        .replace(Regex("^> (.*)$", RegexOption.MULTILINE), "<blockquote>$1</blockquote>")
        // 无序列表
        .replace(Regex("^\\* (.*)$", RegexOption.MULTILINE), "<li>$1</li>")
        .replace(Regex("^- (.*)$", RegexOption.MULTILINE), "<li>$1</li>")
        // 有序列表
        .replace(Regex("^\\d+\\. (.*)$", RegexOption.MULTILINE), "<li>$1</li>")
        // 段落
        .replace(Regex("\\n\\n"), "</p><p>")
        // 清理
        .let { "<p>$it</p>" }
        .replace(Regex("<p></p>"), "")
        // 列表包装
        .replace(Regex("</li>\\s*<li>"), "</li><li>")
        .replace(Regex("<p><li>"), "<ul><li>")
        .replace(Regex("</li></p>"), "</li></ul>")
}
