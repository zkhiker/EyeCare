package com.zk.app.eye.care.android.ui

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.zk.app.eye.care.android.viewmodel.SettingsViewModel
import com.zk.app.eye.care.android.viewmodel.SettingsUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                // 服务控制
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("服务状态", style = MaterialTheme.typography.titleMedium)
                            Switch(
                                checked = uiState.isServiceRunning,
                                onCheckedChange = {
                                    if (it) {
                                        viewModel.startService()
                                    } else {
                                        viewModel.stopService()
                                    }
                                }
                            )
                        }
                    }
                }

                // 距离警告设置
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text("距离警告", style = MaterialTheme.typography.titleMedium)
                        Slider(
                            value = uiState.warningDistance,
                            onValueChange = { viewModel.updateWarningDistance(it) },
                            valueRange = 0f..100f,
                            steps = 10,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("当前警告距离: ${uiState.warningDistance.toInt()}cm")
                    }
                }

                // 角度警告设置
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text("角度警告", style = MaterialTheme.typography.titleMedium)
                        Slider(
                            value = uiState.warningAngle,
                            onValueChange = { viewModel.updateWarningAngle(it) },
                            valueRange = 0f..90f,
                            steps = 9,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("当前警告角度: ${uiState.warningAngle.toInt()}度")
                    }
                }

                // 通知设置
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text("通知设置", style = MaterialTheme.typography.titleMedium)
                        Switch(
                            checked = uiState.isNotificationEnabled,
                            onCheckedChange = { viewModel.setNotificationEnabled(it) },
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        
                        // 通知类型选择
                        var expanded by remember { mutableStateOf(false) }
                        
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = it }
                        ) {
                            TextField(
                                value = uiState.notificationType,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("通知类型") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                listOf("振动", "声音", "两者").forEach { type ->
                                    DropdownMenuItem(
                                        text = { Text(type) },
                                        onClick = {
                                            viewModel.setNotificationType(type)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // 使用统计
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text("使用统计", style = MaterialTheme.typography.titleMedium)
                        Button(
                            onClick = { viewModel.showUsageStats() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("查看使用统计")
                        }
                    }
                }

                // 重置设置
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text("重置设置", style = MaterialTheme.typography.titleMedium)
                        Button(
                            onClick = {
                                viewModel.showDialog(
                                    "重置设置",
                                    "确定要重置所有设置吗？"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("重置设置")
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (uiState.showUsageStats) {
                UsageStatsDialog(
                    todayUsageTime = viewModel.getTodayUsageTime(),
                    monthlyUsageTime = viewModel.getMonthlyUsageTime(),
                    todayWarningCount = viewModel.getTodayWarningCount(),
                    monthlyWarningCount = viewModel.getMonthlyWarningCount(),
                    todayBreakCount = viewModel.getTodayBreakCount(),
                    monthlyBreakCount = viewModel.getMonthlyBreakCount(),
                    onDismiss = { viewModel.hideUsageStats() }
                )
            }
        }
    )

    if (uiState.showDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.hideDialog() },
            title = { Text(uiState.dialogTitle) },
            text = { Text(uiState.dialogMessage) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.hideDialog()
                        viewModel.resetToDefaults()
                    }
                ) {
                    Text("确认")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.hideDialog() }
                ) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun UsageStatsDialog(
    todayUsageTime: Long,
    monthlyUsageTime: Long,
    todayWarningCount: Int,
    monthlyWarningCount: Int,
    todayBreakCount: Int,
    monthlyBreakCount: Int,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("使用统计") },
        text = {
            Column {
                Text("今日使用时间: ${formatDuration(todayUsageTime)}")
                Text("本月使用时间: ${formatDuration(monthlyUsageTime)}")
                Text("今日警告次数: $todayWarningCount次")
                Text("本月警告次数: $monthlyWarningCount次")
                Text("今日休息次数: $todayBreakCount次")
                Text("本月休息次数: $monthlyBreakCount次")
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss
            ) {
                Text("确定")
            }
        }
    )
}

private fun formatDuration(milliseconds: Long): String {
    val hours = milliseconds / (1000 * 60 * 60)
    val minutes = (milliseconds % (1000 * 60 * 60)) / (1000 * 60)
    val seconds = (milliseconds % (1000 * 60)) / 1000
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}
