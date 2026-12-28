package com.abbasi.makhzooncash

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import java.security.MessageDigest

class CashSmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val prefs = context.getSharedPreferences("cash_setup", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("setup_done", false)) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        val body = messages.joinToString("") { it.messageBody.orEmpty() }
        val sender = messages.firstOrNull()?.originatingAddress.orEmpty()
        // Restrict processing to likely Vodafone Cash sender/message patterns; never persist raw SMS text.
        val text = body.lowercase()
        val isCash = (sender.contains("vodafone", true) || text.contains("vodafone cash") || text.contains("فودافون كاش")) &&
            Regex("(جنيه|egp|le|تم تحويل|استلمت|سحب|إيداع|transfer|received|withdraw|deposit)", RegexOption.IGNORE_CASE).containsMatchIn(body)
        if (!isCash) return
        val fingerprint = MessageDigest.getInstance("SHA-256").digest((sender + "|" + body).toByteArray()).joinToString("") { "%02x".format(it) }
        // Queue a normalized event locally. Parsing and server sync are intentionally disabled until
        // transaction formats and authenticated device enrollment are finalized.
        prefs.edit().putString("last_cash_sms_fingerprint", fingerprint).apply()
    }
}
