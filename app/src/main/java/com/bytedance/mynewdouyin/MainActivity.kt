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
import com.bytedance.mynewdouyin.ui.theme.MyNewDouyinTheme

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
//                val navController = rememberNavController()
//                // 获取当前导航栈的顶层路由
//                val currentBackStack by navController.currentBackStackEntryAsState()
//                val currentRoute = currentBackStack?.destination?.route

            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyNewDouyinTheme {
        Greeting("Android")
    }
}