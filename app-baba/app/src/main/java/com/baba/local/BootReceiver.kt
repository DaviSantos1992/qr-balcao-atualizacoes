package com.baba.local

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Abre a babá sozinha quando o aparelho liga/reinicia (se a opção estiver ligada nos Ajustes). */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val prefs = context.getSharedPreferences("baba", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("bootStart", true)) return
        context.startActivity(
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        // Se a vigia em segundo plano estava ligada, ela volta junto
        if (prefs.getBoolean("vigiaBg", false)) {
            runCatching { VigiaService.start(context) }
        }
    }
}
