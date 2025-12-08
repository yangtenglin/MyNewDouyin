package com.bytedance.mynewdouyin

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bytedance.mynewdouyin.constants.NavRoutes
import com.bytedance.mynewdouyin.data.local.database.AppDatabase
import androidx.hilt.navigation.compose.hiltViewModel
import com.bytedance.mynewdouyin.ui.screen.ConversationDetailScreen
import com.bytedance.mynewdouyin.ui.screen.CuteDoubaoScreen
import com.bytedance.mynewdouyin.ui.screen.DataDashboardScreen
import com.bytedance.mynewdouyin.ui.screen.SearchView
import com.bytedance.mynewdouyin.ui.screen.MessageScreen
import com.bytedance.mynewdouyin.ui.screen.NoteScreen
import com.bytedance.mynewdouyin.ui.screen.ProfileScreen
import com.bytedance.mynewdouyin.ui.theme.MyNewDouyinTheme
import com.bytedance.mynewdouyin.viewmodel.ConversationListViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    //TODO：图像下载刷新需要很长时间
    // 日志标识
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
                val navController = rememberNavController()
                
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { // 安全内边距
                    innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = NavRoutes.MESSAGE_SCREEN,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(NavRoutes.MESSAGE_SCREEN) {
                            MessageScreen(
                                onAvatarClick = { userId ->
                                    // 跳转到noteScreen
                                    navController.navigate("${NavRoutes.NOTE_SCREEN}/$userId")
                                },
                                onItemClick = { userId ->
                                    navController.navigate("${NavRoutes.CONSERVATION_DETAIL_SCREEN}/$userId")
                                },
                                navController = navController,
                                modifier = Modifier
                            )
                        }
                        composable("${NavRoutes.NOTE_SCREEN}/{userId}") { backStackEntry ->
                            val userId = backStackEntry.arguments?.getString("userId") ?: ""
                            NoteScreen(userId = userId, navController = navController)
                        }
                        composable("${NavRoutes.CONSERVATION_DETAIL_SCREEN}/{userId}") { backStackEntry ->
                            val userId = backStackEntry.arguments?.getString("userId") ?: ""
                            ConversationDetailScreen(userId = userId, navController = navController)
                        }
                        composable(NavRoutes.SEARCH_SCREEN) {
                            SearchView(navController = navController)
                        }
                        composable(NavRoutes.PROFILE_SCREEN) {
                            ProfileScreen(navController = navController)
                        }
                        composable(NavRoutes.CUTE_DOUBAO_SCREEN) {
                            CuteDoubaoScreen(navController = navController)
                        }
                        composable(NavRoutes.DATA_DASHBOARD_SCREEN) {
                            val viewModel: ConversationListViewModel = hiltViewModel()
                            val conversations by viewModel.conversations.collectAsState()
                            DataDashboardScreen(
                                conversations = conversations,
                                navController = navController
                            )
                        }
                    }
                }
            }
        }
    }
}
