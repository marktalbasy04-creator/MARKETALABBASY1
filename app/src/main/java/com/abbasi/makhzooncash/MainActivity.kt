package com.abbasi.makhzooncash

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.*
import android.view.ViewGroup
import android.graphics.Typeface
import android.content.Context

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("cash_setup", Context.MODE_PRIVATE) }
    private lateinit var status: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showScreen()
        if (checkSelfPermission(Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECEIVE_SMS), 41)
        }
    }
    override fun onResume() { super.onResume(); if (::status.isInitialized) status.text = "تم رصد ${prefs.getInt("candidate_count", 0)} رسالة مرشحة على هذا الهاتف. لم يتم ربط المزامنة بعد." }
    private fun showScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(28, 36, 28, 24)
        }
        root.addView(TextView(this).apply { text = "مخزون كاش"; textSize = 28f; setTypeface(null, Typeface.BOLD) })
        root.addView(TextView(this).apply { text = "إعداد المحفظة — أحمد كرم"; textSize = 18f; setPadding(0, 12, 0, 20) })
        val name = EditText(this).apply { hint = "اسم الهاتف / المحفظة"; setText(prefs.getString("device_name", "أحمد كرم")) }
        val wallet = EditText(this).apply { hint = "رقم محفظة فودافون كاش"; inputType = 3; setText(prefs.getString("wallet_number", "")) }
        val balance = EditText(this).apply { hint = "الرصيد الافتتاحي بالجنيه"; inputType = 8194; setText(prefs.getString("opening_balance", "")) }
        listOf(name, wallet, balance).forEach { root.addView(it, LinearLayout.LayoutParams(-1, 58)) }
        val save = Button(this).apply { text = "حفظ الإعدادات" }
        root.addView(save)
        status = TextView(this).apply { textSize = 15f; setPadding(0, 20, 0, 0) }
        root.addView(status)
        save.setOnClickListener {
            val n = name.text.toString().trim()
            val w = wallet.text.toString().trim()
            val b = balance.text.toString().trim()
            if (n.isEmpty() || w.length < 10 || b.isEmpty() || b.toDoubleOrNull() == null || b.toDouble() < 0) {
                status.text = "راجع الاسم ورقم المحفظة والرصيد الافتتاحي."
            } else {
                prefs.edit().putString("device_name", n).putString("wallet_number", w)
                    .putString("opening_balance", b).apply()
                status.text = "تم حفظ الإعدادات على هذا الهاتف. استقبال الرسائل يعتمد على صلاحيات أندرويد."
            }
        }
        setContentView(ScrollView(this).apply { addView(root) })
    }
}
