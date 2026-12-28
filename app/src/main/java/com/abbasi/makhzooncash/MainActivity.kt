package com.abbasi.makhzooncash

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    private val smsPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("cash_setup", MODE_PRIVATE)
        setContent {
            var deviceName by remember { mutableStateOf(prefs.getString("device_name", "") ?: "") }
            var wallet by remember { mutableStateOf(prefs.getString("wallet", "") ?: "") }
            var opening by remember { mutableStateOf(prefs.getString("opening", "") ?: "") }
            var saved by remember { mutableStateOf(prefs.getBoolean("setup_done", false)) }
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("مخزون كاش", style = MaterialTheme.typography.headlineMedium)
                        Text("إعداد المحفظة على هذا الهاتف")
                        OutlinedTextField(deviceName, { deviceName = it }, label = { Text("اسم الهاتف / المحفظة") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(wallet, { wallet = it }, label = { Text("رقم محفظة فودافون كاش") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(opening, { opening = it }, label = { Text("الرصيد الافتتاحي بالجنيه") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                        Button(onClick = {
                            if (deviceName.isNotBlank() && wallet.isNotBlank() && opening.toDoubleOrNull() != null) {
                                prefs.edit().putString("device_name", deviceName.trim()).putString("wallet", wallet.trim())
                                    .putString("opening", opening).putBoolean("setup_done", true).apply()
                                saved = true
                                if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED)
                                    smsPermission.launch(Manifest.permission.RECEIVE_SMS)
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text(if (saved) "حفظ التعديلات" else "حفظ الإعداد") }
                        if (saved) Text("تم حفظ إعداد هذا الهاتف. استقبال الرسائل يحتاج موافقتك على صلاحية SMS.")
                        Text("التطبيق لا يرسل رسائل ولا يخفي نفسه. لن تُرفع أي بيانات قبل تفعيل ربط آمن بالخادم.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
