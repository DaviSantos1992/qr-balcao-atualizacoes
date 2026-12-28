package com.baba.local

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Atualização obrigatória: ao abrir, o app consulta update.json no repositório.
 * Se houver versão mais nova, a tela de atualização bloqueia o uso até atualizar.
 * Se a consulta falhar (sem internet, modo viagem), o app abre normalmente —
 * a babá nunca fica refém da internet para funcionar.
 */
data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val notes: String,
)

object UpdateChecker {
    // Ao fundir o PR na main, trocar o nome da branch por "main" aqui e republicar.
    const val MANIFEST_URL =
        "https://raw.githubusercontent.com/DaviSantos1992/qr-balcao-atualizacoes/cursor/plano-baba-eletronica-0704/app-baba/update.json"

    suspend fun fetchLatest(): UpdateInfo? = withContext(Dispatchers.IO) {
        try {
            val conn = URL(MANIFEST_URL).openConnection() as HttpURLConnection
            conn.connectTimeout = 4000
            conn.readTimeout = 4000
            conn.setRequestProperty("Cache-Control", "no-cache")
            if (conn.responseCode != 200) return@withContext null
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(text)
            UpdateInfo(
                versionCode = json.getInt("versionCode"),
                versionName = json.optString("versionName"),
                apkUrl = json.getString("apkUrl"),
                notes = json.optString("notes"),
            )
        } catch (e: Exception) {
            null
        }
    }
}
