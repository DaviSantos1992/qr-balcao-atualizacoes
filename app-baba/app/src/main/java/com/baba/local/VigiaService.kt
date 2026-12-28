package com.baba.local

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Ponte entre o serviço e a tela: o serviço deixa o alerta aqui e a tela abre no Alerta. */
object AlertBus {
    @Volatile
    var pendingKind: String? = null
}

private fun appendHistory(context: Context, kind: String) {
    val prefs = context.getSharedPreferences("baba", Context.MODE_PRIVATE)
    val now = System.currentTimeMillis()
    val raw = prefs.getString("historyRaw", "") ?: ""
    val lines = (raw.split("\n").filter { it.isNotBlank() } + "$now|$kind")
        .filter { line ->
            val ts = line.substringBefore("|").toLongOrNull() ?: 0L
            now - ts < 30L * 24 * 3600_000L
        }
        .takeLast(3000)
    prefs.edit().putString("historyRaw", lines.joinToString("\n")).apply()
}

/**
 * Vigia em segundo plano: continua monitorando com o app em segundo plano
 * ou o celular bloqueado. Quem detecta neste modo é a própria câmera
 * (movimento e som/choro via eventos ONVIF na rede local).
 * Ao detectar, abre a tela de Alerta por cima do bloqueio.
 */
class VigiaService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var loopJob: Job? = null
    private var ptz: OnvifPtz? = null
    private var ptzKey: String = ""
    private val lastAlertAt = mutableMapOf<String, Long>()
    private var downWarned = false
    private var downOpen = false
    private var downSince = 0L

    // Se o celular perde a carga enquanto a camera esta fora do ar, e provavel queda de energia geral
    private val powerReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: Context, intent: android.content.Intent) {
            if (intent.action == android.content.Intent.ACTION_POWER_DISCONNECTED && downOpen) {
                appendHistory(this@VigiaService, "energia")
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannels()
        runCatching {
            registerReceiver(
                powerReceiver,
                android.content.IntentFilter().apply {
                    addAction(android.content.Intent.ACTION_POWER_DISCONNECTED)
                    addAction(android.content.Intent.ACTION_POWER_CONNECTED)
                }
            )
        }
        startForeground(NOTIF_MONITOR, buildMonitorNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (loopJob?.isActive != true) {
            loopJob = scope.launch { monitorLoop() }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(powerReceiver) }
        loopJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    private suspend fun CoroutineScope.monitorLoop() {
        while (isActive) {
            val prefs = getSharedPreferences("baba", Context.MODE_PRIVATE)
            val ip = prefs.getString("ip", "") ?: ""
            val user = prefs.getString("user", "") ?: ""
            val pass = prefs.getString("pass", "") ?: ""
            if (ip.isBlank()) {
                delay(5000)
                continue
            }
            val key = "$ip|$user|$pass"
            if (key != ptzKey) {
                ptzKey = key
                ptz = OnvifPtz(ip, user, pass)
            }
            val kinds = runCatching { ptz?.pullEventKinds() }.getOrNull()
            val now = System.currentTimeMillis()
            if (kinds == null) {
                // Câmera sem responder: marca o período sem monitoramento (cobertura)
                if (downSince == 0L) downSince = now
                else if (now - downSince > 60_000L && !downOpen) {
                    appendHistory(this@VigiaService, "offline")
                    downOpen = true
                }
                // Mais de 5 min sem câmera durante a vigia: avisa na hora
                if (downOpen && !downWarned && now - downSince > 5 * 60_000L) {
                    downWarned = true
                    fireCameraDown()
                }
            } else {
                if (downOpen) {
                    appendHistory(this@VigiaService, "online")
                    downOpen = false
                }
                downSince = 0L
                downWarned = false
                val silenced = prefs.getLong("silencedUntil", 0L)
                if (now >= silenced) {
                    if ("sound" in kinds && prefs.getBoolean("soundOn", true)) {
                        fireAlert("sound", "Som (choro)")
                    } else if ("motion" in kinds && prefs.getBoolean("motionOn", true)) {
                        fireAlert("motion", "Movimento no berço")
                    }
                }
            }
            delay(2500)
        }
    }

    private fun fireAlert(kindCode: String, label: String) {
        val now = System.currentTimeMillis()
        if (now - (lastAlertAt[kindCode] ?: 0L) < 45_000L) return
        lastAlertAt[kindCode] = now
        appendHistory(this, kindCode)
        AlertBus.pendingKind = label

        val openIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(EXTRA_ALERT_KIND, label)
        }
        val pending = PendingIntent.getActivity(
            this, 7, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(this, CHANNEL_ALERT)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Babá Local — $label")
            .setContentText("Detectado agora. Toque para ver o bebê.")
            .setCategory(Notification.CATEGORY_ALARM)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setContentIntent(pending)
            .setFullScreenIntent(pending, true)
            .setAutoCancel(true)
            .build()
        getSystemService(NotificationManager::class.java)?.notify(NOTIF_ALERT, notification)
    }

    private fun fireCameraDown() {
        AlertBus.pendingKind = "Câmera fora do ar"
        val openIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(EXTRA_ALERT_KIND, "Câmera fora do ar")
        }
        val pending = PendingIntent.getActivity(
            this, 9, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(this, CHANNEL_ALERT)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Babá Local — câmera fora do ar")
            .setContentText("A câmera não responde há mais de 5 minutos durante a vigia.")
            .setCategory(Notification.CATEGORY_ALARM)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setContentIntent(pending)
            .setFullScreenIntent(pending, true)
            .setAutoCancel(true)
            .build()
        getSystemService(NotificationManager::class.java)?.notify(NOTIF_ALERT, notification)
    }

    private fun buildMonitorNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pending = PendingIntent.getActivity(
            this, 3, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(this, CHANNEL_MONITOR)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Babá Local — vigiando")
            .setContentText("A vigia está ativa, mesmo com a tela bloqueada.")
            .setContentIntent(pending)
            .setOngoing(true)
            .build()
    }

    private fun createChannels() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_MONITOR, "Vigia ativa", NotificationManager.IMPORTANCE_LOW)
        )
        val alertChannel = NotificationChannel(
            CHANNEL_ALERT, "Alertas do bebê", NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Acende a tela quando a vigia detecta som ou movimento"
            setSound(
                Settings.System.DEFAULT_ALARM_ALERT_URI,
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            enableVibration(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(alertChannel)
        if (Build.VERSION.SDK_INT >= 29) {
            // canal de alerta em tela cheia usa o canal de alertas
        }
    }

    companion object {
        const val EXTRA_ALERT_KIND = "alertKind"
        private const val CHANNEL_MONITOR = "vigia_modo"
        private const val CHANNEL_ALERT = "vigia_alertas"
        private const val NOTIF_MONITOR = 41
        private const val NOTIF_ALERT = 42

        fun start(context: Context) {
            androidx.core.content.ContextCompat.startForegroundService(
                context, Intent(context, VigiaService::class.java)
            )
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, VigiaService::class.java))
        }
    }
}
