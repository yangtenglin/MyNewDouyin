package com.bytedance.mynewdouyin

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bytedance.mynewdouyin.data.local.database.AppDatabase
import com.bytedance.mynewdouyin.ui.message.MessageScreen
import com.bytedance.mynewdouyin.ui.theme.MyNewDouyinTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    lateinit var database: AppDatabase
        private set
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //创建本地数据库
        database = AppDatabase.getDatabase(this)
        Log.d(TAG, "数据库创建成功")
        enableEdgeToEdge()
        setContent {
            MyNewDouyinTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    MessageScreen(
                        // 如果 MessageScreen 里有根布局 Modifier，可以把 padding 继续传进去
                        modifier = Modifier
                            .padding(innerPadding) // Scaffold 的 padding（含状态栏/导航栏）
                    )
                }
            }
        }
    }
}
