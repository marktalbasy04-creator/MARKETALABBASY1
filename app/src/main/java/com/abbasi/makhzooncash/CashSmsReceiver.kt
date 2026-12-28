package com.abbasi.makhzooncash

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log

class CashSmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val prefs = context.getSharedPreferences("cash_setup", Context.MODE_PRIVATE)
        if (prefs.getString("wallet_number", null).isNullOrBlank()) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        messages.forEach { sms ->
            val body = sms.messageBody ?: return@forEach
            // Keep no raw SMS content. Until Vodafone's exact sender/template is verified,
            // only count candidate transaction notices locally for testing.
            val looksLikeCash = body.contains("فودافون كاش", true) ||
                body.contains("Vodafone Cash", true) ||
                body.contains("تم تحويل", true) || body.contains("استلمت", true)
            val hasAmount = Regex("""(?:جنيه|EGP|LE|ج.م)?\s*([0-9]+(?:[.,][0-9]{1,2})?)""", RegexOption.IGNORE_CASE).containsMatchIn(body)
            if (looksLikeCash && hasAmount) {
                val count = prefs.getInt("candidate_count", 0) + 1
                prefs.edit().putInt("candidate_count", count).apply()
                Log.i("MakhzoonCash", "Candidate transaction notice captured (count=$count)")
            }
        }
    }
}
