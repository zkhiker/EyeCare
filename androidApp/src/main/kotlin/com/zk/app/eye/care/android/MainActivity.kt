package com.zk.app.eye.care.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.zk.app.eye.care.android.ui.SettingsScreen
import com.zk.app.eye.care.android.ui.theme.EyeCareTheme
import com.zk.app.eye.care.android.viewmodel.MainViewModel
import com.zk.app.eye.care.android.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeCareTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val settingsViewModel: SettingsViewModel = viewModel()
                    val mainViewModel: MainViewModel = viewModel()

                    NavHost(
                        navController = navController,
                        startDestination = "settings"
                    ) {
                        composable("settings") {
                            SettingsScreen(
                                viewModel = settingsViewModel,
                                onBackClick = { finish() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EyeCareApp() {
    val navController = rememberNavController()
    val viewModel = viewModel<SettingsViewModel>()
    
    NavHost(navController = navController, startDestination = "main") {
        composable("main") {
            MainScreen(
                onSettingsClick = { navController.navigate("settings") { popUpTo("main") } }
            )
        }
        composable("settings") {
            SettingsScreen(
                context = LocalContext.current,
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(onSettingsClick: () -> Unit) {
    var distance by remember { mutableStateOf<Float?>(null) }
    var isTooClose by remember { mutableStateOf(false) }
    var timeElapsed by remember { mutableIntStateOf(0) }
    var usageCount by remember { mutableIntStateOf(0) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("护眼助手") },
                navigationIcon = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "设置")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            if (isTooClose) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(MaterialTheme.colorScheme.error)
                ) {
                    Text(
                        text = "请注意：您距离屏幕太近了！",
                        color = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            
            distance?.let {
                Text(
                    text = "当前距离: ${it.toInt()} 厘米",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            
            Text(
                text = "已使用时间: ${timeElapsed / 60}分${timeElapsed % 60}秒",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            
            Text(
                text = "今日使用次数: $usageCount/5",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}