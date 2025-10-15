package com.wxforwarder.app.ui

import android.app.Activity
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wxforwarder.app.core.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(activity: Activity, context: Context) {
    val scope = remember { CoroutineScope(Dispatchers.IO) }
    val configState = ConfigManager.config
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: return@launch
            val cfg = ConfigRepository(context).parse(json)
            // 简化：直接覆盖内存配置
            (ConfigManager as Any) // no-op placeholder
        }
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val cfg = configState.value ?: return@launch
            val json = JsonUtils.toJson(cfg)
            context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
        }
    }

    Column(Modifier.padding(16.dp)) {
        Text("群映射设置", style = MaterialTheme.typography.titleLarge)
        Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
            Button(onClick = { importLauncher.launch(arrayOf("application/json")) }) { Text("导入") }
            Button(modifier = Modifier.padding(start = 12.dp), onClick = { exportLauncher.launch("wxforwarder_config.json") }) { Text("导出") }
        }
        Divider(Modifier.padding(vertical = 12.dp))
        Text("当前映射（示例）")
        Text("测试1 → 测试2", modifier = Modifier.clickable { })
    }
}


