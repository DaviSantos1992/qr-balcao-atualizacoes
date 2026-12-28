package com.baba.local

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.BatteryManager
import android.os.Vibrator
import android.view.TextureView
import android.os.Bundle
import android.view.WindowManager
import android.Manifest
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ControlCamera
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.util.VLCVideoLayout
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private enum class Screen { LIVE, CAMERA, VIGIA, AJUSTES, REPOUSO, ALERTA, POSICOES, POSICAO_EDIT, RELATORIO, BEBE }
private enum class ConnState { CONNECTING, OK, LOST, NO_CAMERA }

private class Prefs(context: Context) {
    private val p = context.getSharedPreferences("baba", Context.MODE_PRIVATE)
    var ip: String
        get() = p.getString("ip", "") ?: ""
        set(v) = p.edit().putString("ip", v).apply()
    var user: String
        get() = p.getString("user", "") ?: ""
        set(v) = p.edit().putString("user", v).apply()
    var pass: String
        get() = p.getString("pass", "") ?: ""
        set(v) = p.edit().putString("pass", v).apply()
    var liveStream: String
        get() = p.getString("liveStream", "stream1") ?: "stream1"
        set(v) = p.edit().putString("liveStream", v).apply()
    var soundOn: Boolean
        get() = p.getBoolean("soundOn", true)
        set(v) = p.edit().putBoolean("soundOn", v).apply()
    var motionOn: Boolean
        get() = p.getBoolean("motionOn", true)
        set(v) = p.edit().putBoolean("motionOn", v).apply()
    var soundThreshold: Int
        get() = p.getInt("soundThreshold", 55)
        set(v) = p.edit().putInt("soundThreshold", v).apply()
    var motionSens: Int
        get() = p.getInt("motionSens", 50)
        set(v) = p.edit().putInt("motionSens", v).apply()
    var onTimeSec: Int
        get() = p.getInt("onTimeSec", 30)
        set(v) = p.edit().putInt("onTimeSec", v).apply()
    var lowLim: Int
        get() = p.getInt("lowLim", 30)
        set(v) = p.edit().putInt("lowLim", v).apply()
    var highLim: Int
        get() = p.getInt("highLim", 85)
        set(v) = p.edit().putInt("highLim", v).apply()
    // Quadro do berço: 4 cantos livres (esquerda, topo, direita, baixo), 0..1
    var maskL: Float
        get() = p.getFloat("maskL", 0.36f)
        set(v) = p.edit().putFloat("maskL", v).apply()
    var maskT: Float
        get() = p.getFloat("maskT", 0.42f)
        set(v) = p.edit().putFloat("maskT", v).apply()
    var maskR: Float
        get() = p.getFloat("maskR", 0.74f)
        set(v) = p.edit().putFloat("maskR", v).apply()
    var maskB: Float
        get() = p.getFloat("maskB", 0.80f)
        set(v) = p.edit().putFloat("maskB", v).apply()
    var listenOn: Boolean
        get() = p.getBoolean("listenOn", true)
        set(v) = p.edit().putBoolean("listenOn", v).apply()
    var brightnessPref: Float
        get() = p.getFloat("brightness", 0.7f)
        set(v) = p.edit().putFloat("brightness", v).apply()
    var volumePref: Int
        get() = p.getInt("volume", 80)
        set(v) = p.edit().putInt("volume", v).apply()
    var fillModePref: Boolean
        get() = p.getBoolean("fillMode", false)
        set(v) = p.edit().putBoolean("fillMode", v).apply()
    var bootStart: Boolean
        get() = p.getBoolean("bootStart", true)
        set(v) = p.edit().putBoolean("bootStart", v).apply()
    var vigiaBg: Boolean
        get() = p.getBoolean("vigiaBg", false)
        set(v) = p.edit().putBoolean("vigiaBg", v).apply()
    var silencedUntilPref: Long
        get() = p.getLong("silencedUntil", 0L)
        set(v) = p.edit().putLong("silencedUntil", v).apply()
    var ptzToken1: String
        get() = p.getString("ptzToken1", "") ?: ""
        set(v) = p.edit().putString("ptzToken1", v).apply()
    var ptzToken2: String
        get() = p.getString("ptzToken2", "") ?: ""
        set(v) = p.edit().putString("ptzToken2", v).apply()
    var ptzToken3: String
        get() = p.getString("ptzToken3", "") ?: ""
        set(v) = p.edit().putString("ptzToken3", v).apply()
    var ptzToken4: String
        get() = p.getString("ptzToken4", "") ?: ""
        set(v) = p.edit().putString("ptzToken4", v).apply()
    /** Quadro (zona) de cada posição. A do Berço (0) também é a zona da vigia. */
    fun posMask(idx: Int): List<Float> = listOf(
        p.getFloat("pm${idx}L", maskL),
        p.getFloat("pm${idx}T", maskT),
        p.getFloat("pm${idx}R", maskR),
        p.getFloat("pm${idx}B", maskB)
    )

    fun posMaskSet(idx: Int): Boolean = p.getBoolean("pm${idx}Set", idx == 0)

    fun savePosMask(idx: Int, l: Float, top: Float, r: Float, b: Float) {
        p.edit()
            .putFloat("pm${idx}L", l).putFloat("pm${idx}T", top)
            .putFloat("pm${idx}R", r).putFloat("pm${idx}B", b)
            .putBoolean("pm${idx}Set", true)
            .apply()
        if (idx == 0) {
            maskL = l; maskT = top; maskR = r; maskB = b
        }
    }

    /** Posições/áreas: nomes editáveis e quantidade livre. Migra as 4 originais. */
    fun loadPositions(): MutableList<PosItem> {
        val raw = p.getString("posNames", "") ?: ""
        if (raw.isBlank()) {
            val defaults = listOf("Berço", "Porta", "Trocador", "Visão completa")
            return defaults.mapIndexed { idx, name ->
                PosItem(name, p.getString("ptzToken${idx + 1}", "") ?: "")
            }.toMutableList()
        }
        return raw.split("\n").filter { it.isNotBlank() }.mapIndexed { idx, name ->
            PosItem(name, p.getString("posToken$idx", "") ?: "")
        }.toMutableList()
    }

    fun savePositions(list: List<PosItem>) {
        val e = p.edit()
        e.putString("posNames", list.joinToString("\n") { it.name })
        list.forEachIndexed { idx, item -> e.putString("posToken$idx", item.token) }
        e.apply()
    }

    var activePosPref: Int
        get() = p.getInt("activePos", -1)
        set(v) = p.edit().putInt("activePos", v).apply()

    var eventLog: String
        get() = p.getString("eventLog", "") ?: ""
        set(v) = p.edit().putString("eventLog", v).apply()
    var babyName: String
        get() = p.getString("babyName", "") ?: ""
        set(v) = p.edit().putString("babyName", v).apply()
    /** Historico real da vigia: uma linha "epochMillis|tipo" por evento (motion, sound, offline, online). */
    var historyRaw: String
        get() = p.getString("historyRaw", "") ?: ""
        set(v) = p.edit().putString("historyRaw", v).apply()
}

private data class HistEvent(val ts: Long, val kind: String)

private data class PosItem(val name: String, val token: String)

private data class Awakening(val start: Long, val end: Long, val kinds: Set<String>, val count: Int)

private fun parseHistory(raw: String): List<HistEvent> =
    raw.split("\n").mapNotNull { line ->
        val parts = line.split("|")
        val ts = parts.getOrNull(0)?.toLongOrNull() ?: return@mapNotNull null
        val kind = parts.getOrNull(1) ?: return@mapNotNull null
        HistEvent(ts, kind)
    }.sortedBy { it.ts }

private fun groupAwakenings(events: List<HistEvent>, gapMin: Long = 10): List<Awakening> {
    val evs = events.filter { it.kind == "motion" || it.kind == "sound" }
    if (evs.isEmpty()) return emptyList()
    val out = mutableListOf<Awakening>()
    var start = evs.first().ts
    var end = evs.first().ts
    var kinds = mutableSetOf(evs.first().kind)
    var count = 1
    for (e in evs.drop(1)) {
        if (e.ts - end <= gapMin * 60_000L) {
            end = e.ts
            kinds += e.kind
            count++
        } else {
            out += Awakening(start, end, kinds, count)
            start = e.ts; end = e.ts; kinds = mutableSetOf(e.kind); count = 1
        }
    }
    out += Awakening(start, end, kinds, count)
    return out
}

/** Inicio da noite (19h) a que um instante pertence. */
private fun nightStartFor(ts: Long): Long {
    val cal = java.util.Calendar.getInstance()
    cal.timeInMillis = ts
    if (cal.get(java.util.Calendar.HOUR_OF_DAY) < 19) cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
    cal.set(java.util.Calendar.HOUR_OF_DAY, 19)
    cal.set(java.util.Calendar.MINUTE, 0)
    cal.set(java.util.Calendar.SECOND, 0)
    cal.set(java.util.Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

private fun fmtClock(ts: Long): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts))

private fun fmtDur(totalMin: Long): String {
    if (totalMin < 60) return "${totalMin} min"
    val h = totalMin / 60
    val m = totalMin % 60
    return if (m == 0L) "${h}h" else "${h}h${"%02d".format(m)}"
}

private fun kindLabel(kind: String): String = when (kind) {
    "sound" -> "choro/som"
    "motion" -> "movimento"
    else -> kind
}

/** Gera o PDF do relatório da noite e abre o compartilhar do Android (a pessoa escolhe para onde mandar). */
private fun shareNightPdf(context: Context, babyName: String, nightLabel: String, lines: List<String>) {
    runCatching {
        val doc = android.graphics.pdf.PdfDocument()
        val page = doc.startPage(android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create())
        val canvas = page.canvas
        val title = android.graphics.Paint().apply {
            color = android.graphics.Color.rgb(27, 58, 88)
            textSize = 22f
            isFakeBoldText = true
        }
        val head = android.graphics.Paint().apply {
            color = android.graphics.Color.rgb(59, 130, 196)
            textSize = 15f
            isFakeBoldText = true
        }
        val body = android.graphics.Paint().apply {
            color = android.graphics.Color.rgb(40, 48, 58)
            textSize = 12.5f
        }
        val foot = android.graphics.Paint().apply {
            color = android.graphics.Color.rgb(120, 130, 140)
            textSize = 9.5f
        }
        var y = 56f
        canvas.drawText("Babá Local — Como foi a noite", 40f, y, title); y += 26f
        canvas.drawText(if (babyName.isNotBlank()) "Bebê: $babyName" else "Bebê", 40f, y, head); y += 20f
        canvas.drawText(nightLabel, 40f, y, head); y += 28f
        for (line in lines) {
            if (line.isBlank()) { y += 10f; continue }
            val paint = if (line.startsWith("—")) head else body
            canvas.drawText(line.removePrefix("— "), 40f, y, paint)
            y += 18f
            if (y > 770f) break
        }
        canvas.drawText("Dados reais registrados pela vigia neste aparelho, sem nuvem. Babá Local.", 40f, 812f, foot)
        doc.finishPage(page)
        val dir = java.io.File(context.cacheDir, "relatorios").apply { mkdirs() }
        val file = java.io.File(dir, "relatorio-noite.pdf")
        java.io.FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Babá Local — como foi a noite")
            putExtra(Intent.EXTRA_TEXT, "Segue o relatório da noite em PDF.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, "Enviar relatório para…"))
    }
}

private data class CropTransform(val scale: Float, val tx: Float, val ty: Float, val rotation: Float)

/**
 * Como mostrar so a area selecionada na tela (sempre deitada):
 * - escala uniforme (nunca estica/deforma);
 * - se a area e "em pe" (mais alta que larga), gira 90 graus para ela deitar
 *   na tela com o zoom correto; senao, entra deitada como esta.
 */
private fun cropTransform(mask: List<Float>, width: Float, height: Float): CropTransform {
    val cx = (mask[0] + mask[2]) / 2f
    val cy = (mask[1] + mask[3]) / 2f
    val regionW = (mask[2] - mask[0]) * width
    val regionH = (mask[3] - mask[1]) * height
    return if (regionH > regionW) {
        // Area em pe: deita (90 graus) e encaixa inteira sem deformar
        val s = minOf(width / regionH, height / regionW)
        val vx = (cx - 0.5f) * width * s
        val vy = (cy - 0.5f) * height * s
        CropTransform(s, vy, -vx, 90f)
    } else {
        val s = minOf(width / regionW, height / regionH)
        CropTransform(s, -(cx - 0.5f) * width * s, -(cy - 0.5f) * height * s, 0f)
    }
}

private val Accent = Color(0xFF3B82C4)
private val BgDark = Color(0xFF0D1116)
private val Panel = Color(0xFF182029)
private val GoodGreen = Color(0xFF35A06F)
private val AlertRed = Color(0xFFD64545)

class MainActivity : ComponentActivity() {
    private fun hideSystemBars() {
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
        androidx.core.view.WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(VigiaService.EXTRA_ALERT_KIND)?.let { AlertBus.pendingKind = it }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (android.os.Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        intent?.getStringExtra(VigiaService.EXTRA_ALERT_KIND)?.let { AlertBus.pendingKind = it }
        hideSystemBars()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = BgDark, surface = Panel)) {
                Surface(modifier = Modifier.fillMaxSize(), color = BgDark) {
                    BabaApp()
                }
            }
        }
    }
}

@Composable
private fun MaskOverlay(modifier: Modifier = Modifier, alert: Boolean = false,
                        maskL: Float = 0.36f, maskT: Float = 0.42f, maskR: Float = 0.74f, maskB: Float = 0.80f) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val color = if (alert) AlertRed else Color(0xFF39B8C9)
        drawRect(
            color,
            topLeft = Offset(w * maskL, h * maskT),
            size = Size(w * (maskR - maskL), h * (maskB - maskT)),
            style = Stroke(5f)
        )
        listOf(
            Offset(w * maskL, h * maskT), Offset(w * maskR, h * maskT),
            Offset(w * maskL, h * maskB), Offset(w * maskR, h * maskB)
        ).forEach { drawCircle(color, radius = 9f, center = it) }
    }
}

/**
 * Player VLC único do app inteiro. Ele nunca é destruído ao trocar de tela:
 * só desconecta da superfície e para. Destruir/recriar o player nativo a
 * cada navegação derrubava o app (fechava ao abrir Vigia/Bateria/Ajustes).
 */
private class VlcHolder(context: Context) {
    private val libVlc = LibVLC(
        context,
        arrayListOf("--rtsp-tcp", "--network-caching=250", "--clock-jitter=0", "--clock-synchro=0")
    )
    val player: MediaPlayer = MediaPlayer(libVlc)
    private var lastUri: String? = null
    private var lastOnConn: ((ConnState) -> Unit)? = null
    var muted: Boolean = false
    var volumeLevel: Int = 80

    fun applyMuted(m: Boolean) {
        muted = m
        runCatching { player.setVolume(if (m) 0 else volumeLevel) }
    }

    fun applyVolumeLevel(v: Int) {
        volumeLevel = v.coerceIn(0, 100)
        if (!muted) runCatching { player.setVolume(volumeLevel) }
    }

    fun reconnect() {
        val uri = lastUri ?: return
        val cb = lastOnConn ?: return
        play(uri, cb)
    }

    fun play(uri: String, onConn: (ConnState) -> Unit) {
        lastUri = uri
        lastOnConn = onConn
        var hasPlayed = false
        player.setEventListener { event ->
            when (event.type) {
                MediaPlayer.Event.Playing -> { hasPlayed = true; onConn(ConnState.OK) }
                // O VLC continua mandando Opening/Buffering com o video ja rodando;
                // depois do primeiro Playing, isso nao volta para "Conectando"
                MediaPlayer.Event.Opening, MediaPlayer.Event.Buffering ->
                    if (!hasPlayed) onConn(ConnState.CONNECTING)
                MediaPlayer.Event.EncounteredError, MediaPlayer.Event.EndReached -> {
                    hasPlayed = false
                    onConn(ConnState.LOST)
                }
            }
        }
        val media = Media(libVlc, android.net.Uri.parse(uri))
        media.addOption(":rtsp-tcp")
        media.addOption(":network-caching=250")
        player.media = media
        media.release()
        player.play()
        runCatching { player.setVolume(if (muted) 0 else volumeLevel) }
    }

    fun attach(layout: VLCVideoLayout) {
        runCatching { player.attachViews(layout, null, false, false) }
    }

    fun detachAndStop() {
        runCatching { player.detachViews() }
        runCatching { player.stop() }
    }
}

/**
 * Monitor da vigia: segundo player (stream2, mudo) ligado a um TextureView
 * escondido na tela de repouso. Compara os quadros de verdade, só dentro do
 * quadro do berço, e devolve a intensidade do movimento (0..1).
 */
private class FrameMonitor(context: Context) {
    private val libVlc = LibVLC(
        context,
        arrayListOf("--rtsp-tcp", "--network-caching=250", "--clock-jitter=0", "--clock-synchro=0")
    )
    private val player: MediaPlayer = MediaPlayer(libVlc)
    private var view: TextureView? = null
    private var prev: IntArray? = null

    fun start(textureView: TextureView, uri: String) {
        view = textureView
        prev = null
        runCatching {
            player.setVolume(0)
            player.vlcVout.setVideoView(textureView)
            player.vlcVout.attachViews()
            val media = Media(libVlc, android.net.Uri.parse(uri))
            media.addOption(":rtsp-tcp")
            media.addOption(":network-caching=250")
            player.media = media
            media.release()
            player.play()
        }
    }

    fun stop() {
        runCatching { player.stop() }
        runCatching { player.vlcVout.detachViews() }
        view = null
        prev = null
    }

    /** Foto do quadro atual (cópia), para usar de fundo ao montar o quadro do berço. */
    fun snapshot(): Bitmap? = try {
        view?.bitmap?.copy(Bitmap.Config.ARGB_8888, false)
    } catch (e: Exception) {
        null
    }

    /** Diferença média (0..1) entre o quadro atual e o anterior, só dentro do quadro do berço. */
    fun motionLevel(l: Float, t: Float, r: Float, b: Float): Float? {
        val bmp = try { view?.bitmap } catch (e: Exception) { null } ?: return null
        val small = Bitmap.createScaledBitmap(bmp, 48, 27, true)
        if (small !== bmp) bmp.recycle()
        val w = 48
        val h = 27
        val px = IntArray(w * h)
        small.getPixels(px, 0, w, 0, 0, w, h)
        small.recycle()
        val gray = IntArray(w * h) { i ->
            val c = px[i]
            ((android.graphics.Color.red(c) + android.graphics.Color.green(c) + android.graphics.Color.blue(c)) / 3)
        }
        val before = prev
        prev = gray
        if (before == null) return null
        val x0 = (l * w).roundToInt().coerceIn(0, w - 1)
        val x1 = (r * w).roundToInt().coerceIn(x0 + 1, w)
        val y0 = (t * h).roundToInt().coerceIn(0, h - 1)
        val y1 = (b * h).roundToInt().coerceIn(y0 + 1, h)
        var sum = 0L
        var n = 0
        for (y in y0 until y1) for (x in x0 until x1) {
            sum += kotlin.math.abs(gray[y * w + x] - before[y * w + x])
            n++
        }
        return if (n == 0) null else (sum.toFloat() / n / 255f)
    }
}

@Composable
private fun VideoBox(vlc: VlcHolder, ip: String, user: String, pass: String, stream: String,
                     modifier: Modifier = Modifier, showMask: Boolean = false, alert: Boolean = false,
                     maskL: Float = 0.36f, maskT: Float = 0.42f, maskR: Float = 0.74f, maskB: Float = 0.80f,
                     onConn: (ConnState) -> Unit = {}) {
    if (ip.isBlank()) {
        LaunchedEffect(Unit) { onConn(ConnState.NO_CAMERA) }
        Box(modifier.background(Color(0xFF141B23)), contentAlignment = Alignment.Center) {
            Text("Nenhuma câmera configurada", color = Color(0xFF9AA7B4), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        return
    }
    LaunchedEffect(ip, user, pass, stream) {
        onConn(ConnState.CONNECTING)
        val uri = "rtsp://${android.net.Uri.encode(user)}:${android.net.Uri.encode(pass)}@$ip:554/$stream"
        vlc.play(uri, onConn)
    }
    DisposableEffect(Unit) {
        onDispose { vlc.detachAndStop() }
    }
    Box(modifier = modifier) {
        AndroidView(
            factory = { ctx ->
                VLCVideoLayout(ctx).also { layout -> vlc.attach(layout) }
            },
            onRelease = { vlc.detachAndStop() },
            modifier = Modifier.fillMaxSize()
        )
        if (showMask) {
            MaskOverlay(Modifier.fillMaxSize(), alert, maskL, maskT, maskR, maskB)
        }
    }
}

@Composable
private fun Tile(label: String, modifier: Modifier = Modifier, primary: Boolean = false, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = if (primary) ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White)
        else ButtonDefaults.buttonColors(containerColor = Color(0xFF2A3646), contentColor = Color.White)
    ) { Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun IconTile(icon: ImageVector, label: String, modifier: Modifier = Modifier, primary: Boolean = false, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 1.dp, vertical = 4.dp),
        colors = if (primary) ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White)
        else ButtonDefaults.buttonColors(containerColor = Color(0xFF2A3646), contentColor = Color.White)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(19.dp))
            Text(label, fontSize = 8.sp, maxLines = 1)
        }
    }
}

@Composable
private fun BackTitle(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar") }
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun HoldPtzButton(label: String, x: Float, y: Float, ptz: OnvifPtz?, onStatus: (String) -> Unit, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    Box(
        modifier = modifier.height(46.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF2A3646))
            .pointerInput(ptz, x, y) {
                detectTapGestures(onPress = {
                    if (ptz == null) {
                        onStatus("Configure a câmera para mover (ONVIF)")
                    } else {
                        scope.launch { runCatching { ptz.move(x, y) }.onFailure { onStatus("Mover falhou: ${it.message}") } }
                        tryAwaitRelease()
                        scope.launch { ptz.stop() }
                    }
                })
            },
        contentAlignment = Alignment.Center
    ) { Text(label, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
}

private fun isCharging(context: Context): Boolean {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    return status == BatteryManager.BATTERY_STATUS_CHARGING
}

private fun batteryPct(context: Context): Int {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    return if (level >= 0 && scale > 0) level * 100 / scale else -1
}



@Composable
private fun DragJoystick(ptz: OnvifPtz?, onStatus: (String) -> Unit, modifier: Modifier = Modifier, onMove: () -> Unit = {}) {
    val scope = rememberCoroutineScope()
    var knob by remember { mutableStateOf(Offset.Zero) }
    Box(
        modifier = modifier.size(108.dp).clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f))
            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
            .pointerInput(ptz) {
                val maxR = size.width / 2f - 28.dp.toPx()
                var lastSend = 0L
                var lastQx = 99f
                var lastQy = 99f
                detectDragGestures(
                    onDragEnd = { scope.launch { ptz?.stop() }; knob = Offset.Zero },
                    onDragCancel = { scope.launch { ptz?.stop() }; knob = Offset.Zero },
                    onDrag = { change, amount ->
                        change.consume()
                        var nx = knob.x + amount.x
                        var ny = knob.y + amount.y
                        val len = kotlin.math.sqrt(nx * nx + ny * ny)
                        if (len > maxR) { nx *= maxR / len; ny *= maxR / len }
                        knob = Offset(nx, ny)
                        val vx = (nx / maxR) * 0.7f
                        val vy = (-ny / maxR) * 0.7f
                        val qx = (vx * 4).roundToInt() / 4f
                        val qy = (vy * 4).roundToInt() / 4f
                        val now = System.currentTimeMillis()
                        if (ptz != null && (qx != lastQx || qy != lastQy) && now - lastSend > 200) {
                            lastSend = now; lastQx = qx; lastQy = qy
                            onMove()
                            if (kotlin.math.abs(qx) < 0.2f && kotlin.math.abs(qy) < 0.2f) {
                                scope.launch { ptz.stop() }
                            } else {
                                scope.launch {
                                    runCatching { ptz.move(qx, qy) }
                                        .onFailure { onStatus("Mover falhou: ${it.message}") }
                                }
                            }
                        }
                        if (ptz == null) onStatus("Configure a câmera para mover (ONVIF)")
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.offset { IntOffset(knob.x.roundToInt(), knob.y.roundToInt()) }
                .size(52.dp).clip(CircleShape).background(Color(0xFFC9D6E2))
        )
    }
}

@Composable
private fun BabaApp() {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var screen by remember { mutableStateOf(Screen.LIVE) }
    var ip by remember { mutableStateOf(prefs.ip) }
    var user by remember { mutableStateOf(prefs.user) }
    var pass by remember { mutableStateOf(prefs.pass) }
    var liveStream by remember { mutableStateOf(prefs.liveStream) }
    var status by remember { mutableStateOf("Pronto") }
    var menuOpen by remember { mutableStateOf(false) }
    var chromeVisible by remember { mutableStateOf(true) }
    var brightness by remember { mutableFloatStateOf(prefs.brightnessPref) }
    var brightOpen by remember { mutableStateOf(false) }
    var fillMode by remember { mutableStateOf(prefs.fillModePref) }
    var connState by remember { mutableStateOf(if (prefs.ip.isBlank()) ConnState.NO_CAMERA else ConnState.CONNECTING) }
    LaunchedEffect(brightness) {
        prefs.brightnessPref = brightness
        (context as? android.app.Activity)?.let { act ->
            val attrs = act.window.attributes
            attrs.screenBrightness = brightness
            act.window.attributes = attrs
        }
    }
    var ptzOpen by remember { mutableStateOf(false) }
    var editingPos by remember { mutableIntStateOf(0) }
    var activePos by remember { mutableIntStateOf(prefs.activePosPref) }
    var positions by remember { mutableStateOf<List<PosItem>>(prefs.loadPositions()) }

    fun persistPositions(list: List<PosItem>) {
        positions = list
        prefs.savePositions(list)
    }
    var dispZoom by remember { mutableFloatStateOf(1f) }
    var dispPanX by remember { mutableFloatStateOf(0f) }
    var dispPanY by remember { mutableFloatStateOf(0f) }
    var motive by remember { mutableStateOf("Som (choro)") }
    var lastEvent by remember { mutableStateOf("nenhum evento ainda") }
    var eventLog by remember { mutableStateOf(prefs.eventLog) }
    var historyRaw by remember { mutableStateOf(prefs.historyRaw) }

    fun recordHistory(kind: String) {
        val now = System.currentTimeMillis()
        val lines = (historyRaw.split("\n").filter { it.isNotBlank() } + "$now|$kind")
            .filter { line ->
                val ts = line.substringBefore("|").toLongOrNull() ?: 0L
                now - ts < 30L * 24 * 3600_000L
            }
            .takeLast(3000)
        historyRaw = lines.joinToString("\n")
        prefs.historyRaw = historyRaw
    }
    var silencedUntil by remember { mutableLongStateOf(prefs.silencedUntilPref) }
    var bgOn by remember { mutableStateOf(prefs.vigiaBg) }
    var babyName by remember { mutableStateOf(prefs.babyName) }
    var listenOn by remember { mutableStateOf(prefs.listenOn) }
    var volume by remember { mutableIntStateOf(prefs.volumePref) }
    var volOpen by remember { mutableStateOf(false) }
    var lastPtzMoveAt by remember { mutableLongStateOf(0L) }
    var bercouReturned by remember { mutableStateOf(false) }
    var reconnectAttempts by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val vlc = remember { VlcHolder(context.applicationContext) }
    val monitor = remember { FrameMonitor(context.applicationContext) }

    val ptz = remember(ip, user, pass) {
        if (ip.isNotBlank()) OnvifPtz(ip, user, pass) else null
    }

    fun triggerAlert(kindLabel: String, record: Boolean = true) {
        if (System.currentTimeMillis() < silencedUntil) return
        motive = kindLabel
        if (record) recordHistory(if (kindLabel.startsWith("Som")) "sound" else "motion")
        val nowTxt = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        lastEvent = "$nowTxt · $kindLabel"
        val lines = (listOf(lastEvent) + eventLog.split("\n").filter { it.isNotBlank() }).take(6)
        eventLog = lines.joinToString("\n")
        prefs.eventLog = eventLog
        runCatching {
            (context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator)?.vibrate(400)
            ToneGenerator(AudioManager.STREAM_ALARM, 80).startTone(ToneGenerator.TONE_PROP_BEEP, 350)
        }
        screen = Screen.ALERTA
    }

    // Alerta vindo da vigia em segundo plano: abre nesta tela mesmo com o app atras
    LaunchedEffect(Unit) {
        while (true) {
            val kind = AlertBus.pendingKind
            if (kind != null) {
                AlertBus.pendingKind = null
                triggerAlert(kind, record = false)
            }
            delay(700)
        }
    }

    // Liga/desliga da vigia em segundo plano (com permissao de notificacao no Android 13+)
    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    fun setBgVigia(on: Boolean) {
        bgOn = on
        prefs.vigiaBg = on
        if (on) {
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            VigiaService.start(context)
            status = "Vigia em segundo plano ligada"
        } else {
            VigiaService.stop(context)
            status = "Vigia em segundo plano desligada"
        }
    }

    // Reconexão automática: caiu -> tenta de novo; se o IP mudou (viagem), procura a câmera de novo
    LaunchedEffect(connState) {
        if (connState == ConnState.OK) reconnectAttempts = 0
        if (connState == ConnState.LOST && ip.isNotBlank()) {
            status = "Conexão caiu — tentando de novo…"
            delay(3000)
            reconnectAttempts++
            if (reconnectAttempts >= 3) {
                val found = OnvifPtz.discover()
                if (found != null && found != ip) {
                    ip = found
                    prefs.ip = found
                    status = "Câmera encontrada no novo endereço: $found"
                    reconnectAttempts = 0
                    return@LaunchedEffect
                }
                reconnectAttempts = 0
            }
            vlc.reconnect()
        }
    }

    // Ouvir o quarto: aplica o mudo no player principal
    LaunchedEffect(listenOn, volume) {
        vlc.applyVolumeLevel(volume)
        vlc.applyMuted(!listenOn)
    }

    // Retorno automático ao Berço: 30 s depois de soltar o joystick, se houver posição salva
    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            val token = prefs.ptzToken1
            if (screen == Screen.LIVE && token.isNotBlank() && lastPtzMoveAt > 0L && !bercouReturned &&
                System.currentTimeMillis() - lastPtzMoveAt > 30_000
            ) {
                bercouReturned = true
                scope.launch {
                    runCatching { ptz?.gotoPreset(token) }
                        .onSuccess { activePos = 0; prefs.activePosPref = 0 }
                }
            }
        }
    }

    // ---- Atualização obrigatória ao abrir ----
    var pendingUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
    var updateChecked by remember { mutableStateOf(false) }
    var checkTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(checkTick) {
        val latest = UpdateChecker.fetchLatest()
        if (latest != null && latest.versionCode > BuildConfig.VERSION_CODE) pendingUpdate = latest
        updateChecked = true
    }
    if (!updateChecked) {
        Column(
            Modifier.fillMaxSize().background(BgDark),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Babá Local", fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text("Verificando atualização…", color = Color(0xFF9AA7B4))
        }
        return
    }
    pendingUpdate?.let { info ->
        Column(
            Modifier.fillMaxSize().background(BgDark).padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Atualização obrigatória", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text(
                "Nova versão ${info.versionName} disponível. Este app só volta a funcionar depois de atualizar.",
                color = Color(0xFFC9D4E0)
            )
            if (info.notes.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(info.notes, color = Color(0xFFE0A63C), fontSize = 14.sp)
            }
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, android.net.Uri.parse(info.apkUrl))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                },
                modifier = Modifier.height(58.dp)
            ) { Text("Atualizar agora", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = { updateChecked = false; pendingUpdate = null; checkTick++ }) {
                Text("Já atualizei — verificar de novo")
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Sem internet a verificação não acontece e o app abre normal (modo viagem).",
                fontSize = 12.sp, color = Color(0xFF5F6E7E)
            )
        }
        return
    }

    when (screen) {
        Screen.LIVE -> {
            Box(Modifier.fillMaxSize()) {
                val cropMask = if (activePos in 0..3 && prefs.posMaskSet(activePos)) prefs.posMask(activePos) else null
                VideoBox(vlc, ip, user, pass, liveStream,
                    Modifier.fillMaxSize().graphicsLayer {
                        val base = if (fillMode) 1.28f else 1f
                        var sx = base * dispZoom
                        var sy = base * dispZoom
                        var tx = dispPanX
                        var ty = dispPanY
                        if (cropMask != null) {
                            val ct = cropTransform(cropMask, size.width, size.height)
                            rotationZ = ct.rotation
                            tx += ct.tx * dispZoom
                            ty += ct.ty * dispZoom
                            sx *= ct.scale
                            sy *= ct.scale
                        }
                        scaleX = sx
                        scaleY = sy
                        translationX = tx
                        translationY = ty
                    },
                    onConn = { connState = it })
                // Toque no vídeo: com menu aberto, fecha o menu; sem menu, mostra/esconde as bordas.
                // Pinca (2 dedos) = zoom digital da exibicao; arrastar move a imagem ampliada; 2 toques volta.
                Box(
                    Modifier.fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    if (menuOpen) menuOpen = false else chromeVisible = !chromeVisible
                                },
                                onDoubleTap = {
                                    dispZoom = 1f; dispPanX = 0f; dispPanY = 0f
                                }
                            )
                        }
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoomChange, _ ->
                                val nz = (dispZoom * zoomChange).coerceIn(1f, 4f)
                                dispZoom = nz
                                if (nz <= 1.01f) {
                                    dispPanX = 0f; dispPanY = 0f
                                } else {
                                    val maxX = size.width * (nz - 1f) / 2f
                                    val maxY = size.height * (nz - 1f) / 2f
                                    dispPanX = (dispPanX + pan.x).coerceIn(-maxX, maxX)
                                    dispPanY = (dispPanY + pan.y).coerceIn(-maxY, maxY)
                                }
                            }
                        }
                )
                if (cropMask != null) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 46.dp),
                        shape = RoundedCornerShape(14.dp), color = Color.Black.copy(alpha = 0.5f)
                    ) {
                        Text(
                            "Mostrando área: ${positions.getOrNull(activePos)?.name ?: "Área"} — toque aqui para ver tudo",
                            Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                .pointerInput(Unit) { detectTapGestures(onTap = { activePos = -1; prefs.activePosPref = -1 }) },
                            fontSize = 11.sp, color = Color(0xFF7FD4E6)
                        )
                    }
                }
                if (dispZoom > 1.05f) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 46.dp),
                        shape = RoundedCornerShape(14.dp), color = Color.Black.copy(alpha = 0.5f)
                    ) {
                        Text(
                            "Ampliado ${"%.1f".format(dispZoom)}× — arraste para ver o resto; dois toques volta",
                            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize = 11.sp, color = Color.White
                        )
                    }
                }
                // Pilula Ao vivo: fixa na tela, cor mostra o estado da conexao
                Surface(
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
                    shape = RoundedCornerShape(16.dp), color = Color.Black.copy(alpha = 0.45f)
                ) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(9.dp).clip(CircleShape).background(
                                when (connState) {
                                    ConnState.OK -> GoodGreen
                                    ConnState.CONNECTING -> Color(0xFFE0A63C)
                                    ConnState.LOST -> AlertRed
                                    ConnState.NO_CAMERA -> Color(0xFFE0A63C)
                                }
                            )
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            when (connState) {
                                ConnState.OK -> "Ao vivo"
                                ConnState.CONNECTING -> "Conectando…"
                                ConnState.LOST -> "Reconectando…"
                                ConnState.NO_CAMERA -> "Sem câmera"
                            },
                            fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                if (chromeVisible) {
                Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(Modifier.align(Alignment.CenterStart), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(if (ip.isBlank()) AlertRed else GoodGreen))
                        Spacer(Modifier.width(6.dp))
                        Text(if (ip.isBlank()) "Sem câmera" else babyName.ifBlank { "MC210 · Berço" }, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically) {
                        Text("${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())} · ${batteryPct(context)}%", fontSize = 12.sp, color = Color(0xFFD7E1EC))
                        if (isCharging(context)) {
                            Spacer(Modifier.width(3.dp))
                            Icon(Icons.Filled.Bolt, contentDescription = "Carregando", tint = GoodGreen, modifier = Modifier.size(14.dp))
                        }
                    }
                }
                Button(
                    onClick = { menuOpen = !menuOpen },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp).size(54.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Accent)
                ) { Text("☰", fontSize = 26.sp) }
                }

                if (chromeVisible && !menuOpen) {
                    DragJoystick(ptz, { status = it }, Modifier.align(Alignment.BottomStart).padding(16.dp), onMove = { lastPtzMoveAt = System.currentTimeMillis(); bercouReturned = false })
                }

                if (menuOpen) {
                    Column(
                        Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                            .background(Color(0xF0141B23)).padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        // Uma linha so com tudo; tocar fora do menu fecha (sem botao Fechar)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconTile(Icons.Filled.Brightness6, "Brilho", Modifier.weight(1f)) { brightOpen = !brightOpen; volOpen = false }
                            IconTile(if (listenOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff, if (listenOn) "Ouvir" else "Mudo", Modifier.weight(1f)) {
                                volOpen = !volOpen; brightOpen = false
                            }
                            IconTile(Icons.Filled.FitScreen, "Tela", Modifier.weight(1f)) { fillMode = !fillMode; prefs.fillModePref = fillMode }
                            IconTile(Icons.Filled.Visibility, "Vigia", Modifier.weight(1f)) { menuOpen = false; screen = Screen.VIGIA }
                            IconTile(Icons.Filled.Place, "Posições", Modifier.weight(1f)) { menuOpen = false; screen = Screen.POSICOES }
                            IconTile(Icons.Filled.Snooze, "Soneca", Modifier.weight(1f)) { menuOpen = false; screen = Screen.REPOUSO }
                            IconTile(Icons.Filled.ChildCare, babyName, Modifier.weight(1f)) { menuOpen = false; screen = Screen.BEBE }
                            IconTile(Icons.Filled.Settings, "Ajustes", Modifier.weight(1f)) { menuOpen = false; screen = Screen.AJUSTES }
                        }
                        if (brightOpen) {
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Brightness6, contentDescription = "Brilho", modifier = Modifier.size(20.dp))
                                Slider(brightness, { brightness = it }, valueRange = 0.05f..1f, modifier = Modifier.weight(1f))
                                Text("${(brightness * 100).roundToInt()}%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (volOpen) {
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(if (listenOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff, contentDescription = "Volume", modifier = Modifier.size(20.dp))
                                Slider(
                                    volume.toFloat(),
                                    { volume = it.roundToInt(); prefs.volumePref = volume },
                                    valueRange = 0f..100f,
                                    modifier = Modifier.weight(1f)
                                )
                                Text("$volume%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                OutlinedButton(onClick = { listenOn = !listenOn; prefs.listenOn = listenOn }) {
                                    Text(if (listenOn) "Silenciar" else "Ouvir")
                                }
                            }
                        }
                    }
                }
            }
        }

        Screen.CAMERA -> {
            var testResult by remember { mutableStateOf("") }
            Column(Modifier.fillMaxSize().padding(18.dp).verticalScroll(rememberScrollState())) {
                BackTitle("2 · Configurar Câmera — Mercusys MC210") { screen = Screen.LIVE }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = true, onClick = {}, label = { Text("1 · Procurar") })
                    FilterChip(selected = false, onClick = {}, label = { Text("2 · Conta da Câmera") })
                    FilterChip(selected = false, onClick = {}, label = { Text("3 · Testar e salvar") })
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(ip, { ip = it.trim() }, label = { Text("IP da câmera (ex.: 192.168.0.120)") }, modifier = Modifier.weight(1.4f), singleLine = true)
                    Button(onClick = {
                        testResult = "Procurando na rede…"
                        scope.launch {
                            val found = OnvifPtz.discover()
                            if (found != null) { ip = found; testResult = "Câmera encontrada: $found" } else testResult = "Nada respondeu. Confira o Wi-Fi 2,4 GHz ou digite o IP."
                        }
                    }, modifier = Modifier.weight(1f).height(56.dp)) { Text("Procurar câmera") }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(user, { user = it }, label = { Text("Usuário da Conta da Câmera") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(pass, { pass = it }, label = { Text("Senha (RTSP/ONVIF)") }, modifier = Modifier.weight(1f), singleLine = true,
                        visualTransformation = PasswordVisualTransformation())
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Stream ao vivo:", fontWeight = FontWeight.SemiBold)
                    FilterChip(selected = liveStream == "stream1", onClick = { liveStream = "stream1" }, label = { Text("stream1 · 2K") })
                    FilterChip(selected = liveStream == "stream2", onClick = { liveStream = "stream2" }, label = { Text("stream2 · leve") })
                    Spacer(Modifier.weight(1f))
                }
                if (testResult.isNotBlank()) Text(testResult, Modifier.padding(vertical = 8.dp), color = Color(0xFFE0A63C))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        testResult = "Testando…"
                        scope.launch {
                            val rtsp = if (ip.isNotBlank()) OnvifPtz.tcpReachable(ip, 554) else false
                            val onvifMsg = if (ip.isNotBlank() && user.isNotBlank()) {
                                runCatching { OnvifPtz(ip, user, pass).testConnection() }.getOrElse { "ONVIF falhou: ${it.message}" }
                            } else "ONVIF: preencha usuário/senha"
                            testResult = "RTSP (554): ${if (rtsp) "OK" else "sem resposta"} · $onvifMsg"
                        }
                    }) { Text("Testar vídeo e movimento") }
                    Button(onClick = {
                        prefs.ip = ip; prefs.user = user; prefs.pass = pass; prefs.liveStream = liveStream
                        status = "Câmera salva"
                        screen = Screen.LIVE
                    }) { Text("Salvar e ir ao Ao Vivo") }
                    OutlinedButton(onClick = { screen = Screen.LIVE }) { Text("Cancelar") }
                }
                Text("Confira o resultado do teste de conexão antes de salvar. Em viagem, use Procurar de novo nesta rede.", Modifier.padding(top = 10.dp), fontSize = 12.sp, color = Color(0xFF9AA7B4))
                Spacer(Modifier.height(12.dp))
                Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF182635)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Assistente: vou viajar (rede nova)", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Um toque: procura a câmera nesta rede, testa vídeo e movimento e, se estiver tudo ok, salva e abre o Ao Vivo.",
                            fontSize = 12.sp, color = Color(0xFF9AA7B4)
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = {
                            testResult = "Viagem: procurando a câmera nesta rede…"
                            scope.launch {
                                val found = OnvifPtz.discover()
                                if (found == null) {
                                    testResult = "Viagem: não achei a câmera. Confira se o repetidor está no mesmo nome/senha de casa e se a câmera já ligou."
                                    return@launch
                                }
                                ip = found
                                testResult = "Viagem: achei em $found. Testando…"
                                val rtsp = OnvifPtz.tcpReachable(found, 554)
                                val onvifMsg = if (user.isNotBlank()) {
                                    runCatching { OnvifPtz(found, user, pass).testConnection() }
                                        .getOrElse { "ONVIF falhou: ${it.message}" }
                                } else "ONVIF: sem usuário/senha"
                                if (rtsp) {
                                    prefs.ip = found; prefs.user = user; prefs.pass = pass; prefs.liveStream = liveStream
                                    testResult = "Viagem: tudo certo em $found ($onvifMsg). Salvei e vou ao Ao Vivo."
                                    status = "Câmera da viagem salva: $found"
                                    screen = Screen.LIVE
                                } else {
                                    testResult = "Viagem: a câmera respondeu na rede, mas o vídeo (554) não. Teste de novo em alguns segundos."
                                }
                            }
                        }) { Text("Estou em rede nova — procurar e configurar") }
                    }
                }
            }
        }

        Screen.VIGIA -> {
            var soundOn by remember { mutableStateOf(prefs.soundOn) }
            var motionOn by remember { mutableStateOf(prefs.motionOn) }
            var soundThr by remember { mutableFloatStateOf(prefs.soundThreshold.toFloat()) }
            var motionSens by remember { mutableFloatStateOf(prefs.motionSens.toFloat()) }
            var onTime by remember { mutableIntStateOf(prefs.onTimeSec) }
            Column(Modifier.fillMaxSize().padding(18.dp).verticalScroll(rememberScrollState())) {
                BackTitle("3 · Vigia — quando a tela acende e apaga") { screen = Screen.LIVE }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f).padding(end = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Detectar som (choro)", fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.weight(1f))
                            Switch(soundOn, { soundOn = it; prefs.soundOn = it })
                        }
                        Text("Limiar do som: ${soundThr.roundToInt()}", fontSize = 13.sp, color = Color(0xFF9AA7B4))
                        Slider(soundThr, { soundThr = it; prefs.soundThreshold = it.roundToInt() }, valueRange = 0f..100f)
                        Text("Choro sustenta ~0,5 s e acende. Barulho curto, não.", fontSize = 12.sp, color = Color(0xFF9AA7B4))
                    }
                    Column(Modifier.weight(1f).padding(start = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Movimento no berço", fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.weight(1f))
                            Switch(motionOn, { motionOn = it; prefs.motionOn = it })
                        }
                        Text("Sensibilidade: ${motionSens.roundToInt()}", fontSize = 13.sp, color = Color(0xFF9AA7B4))
                        Slider(motionSens, { motionSens = it; prefs.motionSens = it.roundToInt() }, valueRange = 0f..100f)
                        Text(
                            "O quadro do berço (zona vigiada) é ajustado em Posições → Editar, sobre a imagem da câmera.",
                            fontSize = 12.sp, color = Color(0xFF9AA7B4)
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { screen = Screen.RELATORIO }) { Text("Como foi a noite (relatório)") }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Medidor ao vivo (dentro do quadro do berço)", fontWeight = FontWeight.SemiBold)
                Text("Mexa no berço e veja a barrinha subir. Se passar da marca, a vigia dispara.", fontSize = 12.sp, color = Color(0xFF9AA7B4))
                var liveLevel by remember { mutableFloatStateOf(0f) }
                val meterUri = remember(ip, user, pass) {
                    "rtsp://${android.net.Uri.encode(user)}:${android.net.Uri.encode(pass)}@$ip:554/stream2"
                }
                DisposableEffect(Unit) { onDispose { monitor.stop() } }
                LaunchedEffect(Unit) {
                    while (true) {
                        monitor.motionLevel(prefs.maskL, prefs.maskT, prefs.maskR, prefs.maskB)?.let { liveLevel = it }
                        delay(350)
                    }
                }
                if (ip.isNotBlank()) {
                    AndroidView(
                        factory = { ctx -> TextureView(ctx).also { tv -> monitor.start(tv, meterUri) } },
                        onRelease = { monitor.stop() },
                        modifier = Modifier.fillMaxWidth().height(110.dp).padding(top = 6.dp)
                    )
                }
                val thrNow = 0.10f - prefs.motionSens * 0.0008f
                Spacer(Modifier.height(6.dp))
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { (liveLevel / 0.15f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(10.dp),
                    color = if (liveLevel > thrNow) AlertRed else GoodGreen,
                    trackColor = Color(0xFF2A3646)
                )
                Text(
                    "Movimento agora: ${(liveLevel * 100).roundToInt()}% · dispara acima de ${(thrNow * 100).roundToInt()}% (sensibilidade ${prefs.motionSens})",
                    fontSize = 12.sp, color = if (liveLevel > thrNow) AlertRed else Color(0xFF9AA7B4)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "A vigia roda na tela Soneca/Repouso: o movimento é medido nos quadros dentro do quadro do berço e o som/choro é detectado pela própria câmera. Ao detectar, esta tela acende no Alerta, vibra, apita e anota o horário abaixo.",
                    fontSize = 12.sp, color = Color(0xFF9AA7B4)
                )
                if (eventLog.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text("Últimos eventos", fontWeight = FontWeight.SemiBold)
                    eventLog.split("\n").filter { it.isNotBlank() }.forEach {
                        Text("• $it", Modifier.padding(top = 3.dp), fontSize = 13.sp, color = Color(0xFFC9D4E0))
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tela acesa sem novo evento:", fontWeight = FontWeight.SemiBold)
                    listOf(15, 30, 60).forEach { sec ->
                        FilterChip(selected = onTime == sec, onClick = { onTime = sec; prefs.onTimeSec = sec }, label = { Text("$sec s") })
                    }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = { screen = Screen.LIVE }) { Text("Voltar ao Ao Vivo") }
                }
            }
        }

        Screen.POSICOES -> {
            var renaming by remember { mutableIntStateOf(-1) }
            var renameText by remember { mutableStateOf("") }
            Column(Modifier.fillMaxSize().padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { BackTitle("Posições da câmera") { screen = Screen.LIVE } }
                    IconButton(onClick = {
                        val nova = PosItem("Nova área ${positions.size + 1}", "")
                        val newIdx = positions.size
                        persistPositions(positions + nova)
                        editingPos = newIdx
                        screen = Screen.POSICAO_EDIT
                    }) {
                        Icon(Icons.Filled.Add, contentDescription = "Adicionar área", modifier = Modifier.size(30.dp))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Toque em Ir e a câmera vai direto para a posição mostrando a área dela. Editar abre a câmera em tela cheia para posicionar e cercar a área; o lápis renomeia.",
                    fontSize = 12.sp, color = Color(0xFF9AA7B4)
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { editingPos = 0; screen = Screen.POSICAO_EDIT },
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) { Text("Ajustar quadro do berço (zona da vigia)") }
                Spacer(Modifier.height(8.dp))
                positions.forEachIndexed { idx, item ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (renaming == idx) {
                            OutlinedTextField(
                                renameText,
                                { renameText = it },
                                label = { Text("Nome da área") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            Button(onClick = {
                                val nome = renameText.trim().ifBlank { item.name }
                                persistPositions(positions.toMutableList().also { it[idx] = item.copy(name = nome) })
                                renaming = -1
                                status = "Área renomeada para $nome"
                            }) { Text("OK") }
                            OutlinedButton(onClick = { renaming = -1 }) { Text("X") }
                        } else {
                            Text(item.name, Modifier.weight(1f), fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                            IconButton(onClick = { renaming = idx; renameText = item.name }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Renomear", modifier = Modifier.size(19.dp))
                            }
                            Text(if (item.token.isBlank()) "não salva" else "salva", fontSize = 12.sp, color = Color(0xFF9AA7B4))
                            Button(
                                onClick = {
                                    if (ptz == null) { status = "Configure a câmera primeiro"; return@Button }
                                    scope.launch {
                                        var token = item.token
                                        if (token.isBlank()) {
                                            token = runCatching { ptz.getPresets()[item.name] }.getOrNull().orEmpty()
                                            if (token.isNotBlank()) {
                                                persistPositions(positions.toMutableList().also { it[idx] = item.copy(token = token) })
                                            }
                                        }
                                        if (token.isBlank()) {
                                            status = "Posição ${item.name} ainda não foi salva — toque em Editar para criar"
                                        } else {
                                            runCatching { ptz.gotoPreset(token) }
                                                .onSuccess {
                                                    lastPtzMoveAt = System.currentTimeMillis()
                                                    bercouReturned = idx == 0
                                                    activePos = idx
                                                    prefs.activePosPref = idx
                                                    status = "Câmera indo para ${item.name}" + if (prefs.posMaskSet(idx)) " — o Ao Vivo mostra a área dela" else ""
                                                }
                                                .onFailure { status = "Ir para ${item.name} falhou: ${it.message}" }
                                        }
                                    }
                                },
                                modifier = Modifier.height(44.dp)
                            ) { Text("Ir") }
                            OutlinedButton(
                                onClick = { editingPos = idx; screen = Screen.POSICAO_EDIT },
                                modifier = Modifier.height(44.dp)
                            ) { Text("Editar") }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(status, fontSize = 13.sp, color = Color(0xFFE0A63C))
                Text(
                    "Toque no + (canto superior direito) para adicionar mais áreas. Com o Berço salvo, a câmera volta sozinha para ele 30 s depois de mexer no joystick.",
                    Modifier.padding(top = 6.dp), fontSize = 11.sp, color = Color(0xFF9AA7B4)
                )
            }
        }

        Screen.POSICAO_EDIT -> {
            val name = positions.getOrNull(editingPos)?.name ?: "Área"
            val editUri = remember(ip, user, pass, liveStream) {
                "rtsp://${android.net.Uri.encode(user)}:${android.net.Uri.encode(pass)}@$ip:554/$liveStream"
            }
            var editStatus by remember { mutableStateOf("Mova a câmera, arraste as pontas azuis e toque em Salvar") }
            val posMaskInit = remember(editingPos) { prefs.posMask(editingPos) }
            var eml by remember(editingPos) { mutableFloatStateOf(posMaskInit[0]) }
            var emt by remember(editingPos) { mutableFloatStateOf(posMaskInit[1]) }
            var emr by remember(editingPos) { mutableFloatStateOf(posMaskInit[2]) }
            var emb by remember(editingPos) { mutableFloatStateOf(posMaskInit[3]) }
            var showAreaOnly by remember(editingPos) { mutableStateOf(false) }
            var eZoom by remember { mutableFloatStateOf(1f) }
            var ePanX by remember { mutableFloatStateOf(0f) }
            var ePanY by remember { mutableFloatStateOf(0f) }
            var editSize by remember { mutableStateOf(IntSize.Zero) }
            DisposableEffect(Unit) { onDispose { monitor.stop() } }
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier.fillMaxSize()
                        .onSizeChanged { editSize = it }
                        .graphicsLayer {
                            if (showAreaOnly) {
                                val ct = cropTransform(listOf(eml, emt, emr, emb), size.width, size.height)
                                scaleX = ct.scale
                                scaleY = ct.scale
                                translationX = ct.tx
                                translationY = ct.ty
                                rotationZ = ct.rotation
                            } else {
                                scaleX = eZoom
                                scaleY = eZoom
                                translationX = ePanX
                                translationY = ePanY
                            }
                        }
                ) {
                    if (ip.isNotBlank()) {
                        AndroidView(
                            factory = { ctx -> TextureView(ctx).also { tv -> monitor.start(tv, editUri) } },
                            onRelease = { monitor.stop() },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(Modifier.fillMaxSize().background(Color(0xFF141B23)), contentAlignment = Alignment.Center) {
                            Text("Nenhuma câmera configurada", color = Color(0xFF9AA7B4))
                        }
                    }
                    // O quadro azul aqui e editavel: cada ponta se move sozinha e salva junto com a posicao
                    if (!showAreaOnly) MascaraEditor(
                        eml, emt, emr, emb,
                        onCorner = { idx, dx, dy ->
                            when (idx) {
                                0 -> { eml = (eml + dx).coerceIn(0f, emr - 0.08f); emt = (emt + dy).coerceIn(0f, emb - 0.08f) }
                                1 -> { emr = (emr + dx).coerceIn(eml + 0.08f, 1f); emt = (emt + dy).coerceIn(0f, emb - 0.08f) }
                                2 -> { emr = (emr + dx).coerceIn(eml + 0.08f, 1f); emb = (emb + dy).coerceIn(emt + 0.08f, 1f) }
                                3 -> { eml = (eml + dx).coerceIn(0f, emr - 0.08f); emb = (emb + dy).coerceIn(emt + 0.08f, 1f) }
                            }
                            prefs.savePosMask(editingPos, eml, emt, emr, emb)
                        },
                        onMoveAll = { dx, dy ->
                            val w = emr - eml
                            val h = emb - emt
                            eml = (eml + dx).coerceIn(0f, 1f - w)
                            emt = (emt + dy).coerceIn(0f, 1f - h)
                            emr = eml + w
                            emb = emt + h
                            prefs.savePosMask(editingPos, eml, emt, emr, emb)
                        },
                        modifier = Modifier.fillMaxSize(),
                        pinchEnabled = true,
                        onPinch = { factor, px, py ->
                            val nz = (eZoom * factor).coerceIn(1f, 4f)
                            eZoom = nz
                            if (nz <= 1.01f) {
                                ePanX = 0f; ePanY = 0f
                            } else if (editSize.width > 0) {
                                val maxX = editSize.width * (nz - 1f) / 2f
                                val maxY = editSize.height * (nz - 1f) / 2f
                                ePanX = (ePanX + px).coerceIn(-maxX, maxX)
                                ePanY = (ePanY + py).coerceIn(-maxY, maxY)
                            }
                        }
                    )
                }
                Surface(
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 52.dp),
                    shape = RoundedCornerShape(12.dp), color = Color.Black.copy(alpha = 0.5f)
                ) {
                    Text(
                        "Quadro azul = zona do berço da vigia · arraste cada ponta",
                        Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp, color = Color(0xFF7FD4E6)
                    )
                }
                Row(
                    Modifier.align(Alignment.TopStart).padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { screen = Screen.POSICOES }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = Color.Black.copy(alpha = 0.5f)) {
                        Text("Editando: $name", Modifier.padding(horizontal = 10.dp, vertical = 5.dp), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                DragJoystick(
                    ptz, { editStatus = it },
                    Modifier.align(Alignment.BottomStart).padding(16.dp),
                    onMove = { lastPtzMoveAt = System.currentTimeMillis(); bercouReturned = false }
                )
                if (eZoom > 1.05f) {
                    OutlinedButton(
                        onClick = { eZoom = 1f; ePanX = 0f; ePanY = 0f },
                        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                    ) { Text("Voltar ao tamanho normal") }
                }
                Column(
                    Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(shape = RoundedCornerShape(12.dp), color = Color.Black.copy(alpha = 0.5f)) {
                        Text(editStatus, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 12.sp, color = Color(0xFFE0A63C))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showAreaOnly = !showAreaOnly }) {
                            Text(if (showAreaOnly) "Ver tudo" else "Ver só a área")
                        }
                        OutlinedButton(onClick = { screen = Screen.POSICOES }) { Text("Cancelar") }
                        Button(onClick = {
                            if (ptz == null) { editStatus = "Configure a câmera primeiro"; return@Button }
                            editStatus = "Salvando…"
                            scope.launch {
                                runCatching { ptz.setPreset(name) }
                                    .onSuccess { token ->
                                        persistPositions(positions.toMutableList().also { list ->
                                            if (editingPos in list.indices) {
                                                list[editingPos] = list[editingPos].copy(token = token)
                                            }
                                        })
                                        status = "Posição $name salva nesta vista"
                                        screen = Screen.POSICOES
                                    }
                                    .onFailure { editStatus = "Salvar falhou: ${it.message}" }
                            }
                        }) { Text("Salvar nesta posição") }
                    }
                }
            }
        }

        Screen.BEBE -> {
            Column(Modifier.fillMaxSize().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { screen = Screen.LIVE }) { Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar") }
                    Icon(Icons.Filled.ChildCare, contentDescription = null, modifier = Modifier.size(30.dp), tint = Accent)
                    Spacer(Modifier.width(8.dp))
                    Text(babyName.ifBlank { "Bebê" }, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(24.dp))
                Icon(Icons.Filled.ChildCare, contentDescription = null, modifier = Modifier.size(72.dp), tint = Color(0xFF3A4756))
                Spacer(Modifier.height(12.dp))
                Text(
                    if (babyName.isNotBlank()) "Área do(a) $babyName" else "Área do bebê",
                    fontSize = 18.sp, fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Aqui vão ficar guardadas as informações do bebê. A gente completa esta área juntos na próxima etapa.",
                    Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    fontSize = 13.sp, color = Color(0xFF9AA7B4)
                )
            }
        }

        Screen.RELATORIO -> {
            var selectedNight by remember { mutableLongStateOf(nightStartFor(System.currentTimeMillis())) }
            val allEvents = remember(historyRaw) { parseHistory(historyRaw) }
            val winStart = selectedNight
            val winEnd = winStart + 12 * 3600_000L
            val isCurrent = winStart == nightStartFor(System.currentTimeMillis())
            val effEnd = if (isCurrent) minOf(winEnd, System.currentTimeMillis()) else winEnd
            val nightEvents = allEvents.filter { it.ts in winStart..winEnd }
            val awakenings = groupAwakenings(nightEvents)
            var longestMin = 0L
            run {
                var prev = winStart
                for (a in awakenings) {
                    longestMin = maxOf(longestMin, (a.start - prev) / 60_000L)
                    prev = maxOf(prev, a.end)
                }
                longestMin = maxOf(longestMin, (effEnd - prev) / 60_000L)
            }
            var downtimeMin = 0L
            run {
                var downAt: Long? = null
                for (e in nightEvents) {
                    if (e.kind == "offline" && downAt == null) downAt = e.ts
                    if (e.kind == "online" && downAt != null) {
                        downtimeMin += (e.ts - downAt) / 60_000L
                        downAt = null
                    }
                }
                if (downAt != null) downtimeMin += (effEnd - downAt) / 60_000L
            }
            val totalMin = maxOf(1L, (effEnd - winStart) / 60_000L)
            val coveragePct = (((totalMin - downtimeMin).coerceAtLeast(0) * 100) / totalMin).toInt()
            val outages = mutableListOf<Triple<Long, Long, Boolean>>()
            run {
                var start: Long? = null
                var power = false
                for (e in nightEvents) {
                    when (e.kind) {
                        "offline" -> if (start == null) { start = e.ts; power = false }
                        "energia" -> if (start != null) power = true
                        "online" -> if (start != null) {
                            outages += Triple(start!!, e.ts, power)
                            start = null
                        }
                    }
                }
                if (start != null) outages += Triple(start!!, effEnd, power)
            }
            val week = (6 downTo 0).map { back ->
                val start = winStart - back * 24 * 3600_000L
                val evs = allEvents.filter { it.ts in start..(start + 12 * 3600_000L) }
                start to groupAwakenings(evs).size
            }
            val maxWeek = maxOf(1, week.maxOf { it.second })
            val nightLabel = "Noite de " + SimpleDateFormat("EEEE, dd/MM", Locale.getDefault()).format(Date(winStart)) + " (19h às 07h)"
            val nomeBebe = babyName
            Column(Modifier.fillMaxSize().padding(18.dp).verticalScroll(rememberScrollState())) {
                BackTitle("7 · Como foi a noite") { screen = Screen.VIGIA }
                Spacer(Modifier.height(4.dp))
                Text(
                    (if (nomeBebe.isNotBlank()) "$nomeBebe · " else "") + nightLabel,
                    fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Accent
                )
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("${awakenings.size}", fontSize = 34.sp, fontWeight = FontWeight.Bold)
                        Text("despertares (eventos próximos contam como um só)", fontSize = 12.sp, color = Color(0xFF9AA7B4))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(fmtDur(longestMin), fontSize = 34.sp, fontWeight = FontWeight.Bold, color = GoodGreen)
                        Text("maior tempo seguido dormindo", fontSize = 12.sp, color = Color(0xFF9AA7B4))
                    }
                    Column(Modifier.weight(1f)) {
                        Text("$coveragePct%", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = if (coveragePct >= 90) GoodGreen else Color(0xFFE0A63C))
                        Text(
                            if (downtimeMin > 0) "da noite monitorada (sem vigia: ${fmtDur(downtimeMin)})" else "da noite monitorada, sem quedas registradas",
                            fontSize = 12.sp, color = Color(0xFF9AA7B4)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Linha do tempo da noite", fontWeight = FontWeight.SemiBold)
                Canvas(Modifier.fillMaxWidth().height(34.dp)) {
                    val y = size.height / 2
                    drawLine(Color(0xFF3A4756), Offset(0f, y), Offset(size.width, y), strokeWidth = 3f)
                    for (a in awakenings) {
                        val x = ((a.start - winStart).toFloat() / (winEnd - winStart)) * size.width
                        drawCircle(AlertRed, radius = 8f, center = Offset(x, y))
                    }
                    val nowX = ((effEnd - winStart).toFloat() / (winEnd - winStart)) * size.width
                    drawLine(Color(0xFF5F6E7E), Offset(nowX, 4f), Offset(nowX, size.height - 4f), strokeWidth = 2f)
                }
                Row(Modifier.fillMaxWidth()) {
                    listOf("19h", "21h", "23h", "01h", "03h", "05h", "07h").forEach {
                        Text(it, Modifier.weight(1f), fontSize = 9.sp, color = Color(0xFF5F6E7E))
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (awakenings.isEmpty()) {
                    Text(
                        "Nenhum despertar registrado nesta noite. Os dados aparecem aqui a partir dos eventos reais da vigia (Soneca/Repouso).",
                        fontSize = 13.sp, color = Color(0xFF9AA7B4)
                    )
                } else {
                    awakenings.forEachIndexed { i, a ->
                        val dur = maxOf(1L, (a.end - a.start) / 60_000L)
                        Text(
                            "${i + 1}. ${fmtClock(a.start)} — despertou (${a.kinds.joinToString(" + ") { kindLabel(it) }}, durou ~${fmtDur(dur)}, ${a.count} ${if (a.count == 1) "sinal" else "sinais"})",
                            Modifier.padding(top = 5.dp), fontSize = 14.sp, color = Color(0xFFC9D4E0)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("Quedas da câmera nesta noite", fontWeight = FontWeight.SemiBold)
                if (outages.isEmpty()) {
                    Text("Nenhuma queda registrada — a câmera respondeu a noite toda.", Modifier.padding(top = 4.dp), fontSize = 13.sp, color = Color(0xFF9AA7B4))
                } else {
                    outages.forEach { (off, on, power) ->
                        val dur = maxOf(1L, (on - off) / 60_000L)
                        Text(
                            "• ${fmtClock(off)} → ${fmtClock(on)} (${fmtDur(dur)})${if (power) " — provável queda de energia" else ""}",
                            Modifier.padding(top = 4.dp), fontSize = 13.sp, color = Color(0xFFE0A63C)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("Últimos 7 dias (despertares por noite)", fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth().height(96.dp), verticalAlignment = Alignment.Bottom) {
                    week.forEach { (start, count) ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$count", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Box(
                                Modifier.width(20.dp).height((8 + 56 * count / maxWeek).dp)
                                    .clip(RoundedCornerShape(4.dp)).background(if (start == winStart) Accent else Color(0xFF2A3646))
                            )
                            Text(SimpleDateFormat("dd/MM", Locale.getDefault()).format(Date(start)), fontSize = 9.sp, color = Color(0xFF5F6E7E))
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { selectedNight -= 24 * 3600_000L }) { Text("← Noite anterior") }
                    if (!isCurrent) OutlinedButton(onClick = { selectedNight += 24 * 3600_000L }) { Text("Próxima →") }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = {
                        val lines = mutableListOf<String>()
                        lines += "— Resumo"
                        lines += "Despertares: ${awakenings.size}"
                        lines += "Maior tempo seguido dormindo: ${fmtDur(longestMin)}"
                        lines += "Cobertura da vigia: $coveragePct%" + if (downtimeMin > 0) " (sem monitoramento: ${fmtDur(downtimeMin)})" else " (sem quedas registradas)"
                        lines += ""
                        lines += "— Despertares"
                        if (awakenings.isEmpty()) lines += "Nenhum despertar registrado."
                        awakenings.forEachIndexed { i, a ->
                            val dur = maxOf(1L, (a.end - a.start) / 60_000L)
                            lines += "${i + 1}. ${fmtClock(a.start)} — ${a.kinds.joinToString(" + ") { kindLabel(it) }}, durou ~${fmtDur(dur)} (${a.count} sinais)"
                        }
                        lines += ""
                        lines += "— Quedas da câmera"
                        if (outages.isEmpty()) lines += "Nenhuma queda registrada."
                        outages.forEach { (off, on, power) ->
                            val dur = maxOf(1L, (on - off) / 60_000L)
                            lines += "${fmtClock(off)} -> ${fmtClock(on)} (${fmtDur(dur)})" + if (power) " — provavel queda de energia" else ""
                        }
                        lines += ""
                        lines += "— Últimos 7 dias"
                        week.forEach { (start, count) ->
                            lines += SimpleDateFormat("dd/MM", Locale.getDefault()).format(Date(start)) + ": $count despertares"
                        }
                        shareNightPdf(context, nomeBebe, nightLabel, lines)
                    }) { Text("Compartilhar relatório (PDF)") }
                }
                Text(
                    "Só entra dado real: eventos detectados pela vigia neste aparelho (últimos 30 dias). Períodos com a câmera sem responder entram como falta de cobertura, não como sono.",
                    Modifier.padding(top = 8.dp), fontSize = 11.sp, color = Color(0xFF5F6E7E)
                )
            }
        }

        Screen.AJUSTES -> {
            Column(Modifier.fillMaxSize().padding(18.dp).verticalScroll(rememberScrollState())) {
                BackTitle("6 · Ajustes e Diagnóstico") { screen = Screen.LIVE }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f).padding(end = 10.dp)) {
                        Text("Checklist do aparelho (fazer na mão)", fontWeight = FontWeight.SemiBold)
                        listOf("Bateria do app: Irrestrita", "Iniciar sozinho ao reiniciar", "Fora da economia de energia", "Permissão de tela cheia no alerta").forEach {
                            Text("• $it", Modifier.padding(top = 6.dp), fontSize = 14.sp, color = Color(0xFFC9D4E0))
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(onClick = { screen = Screen.CAMERA }) { Text("Trocar / reconectar câmera") }
                    }
                    Column(Modifier.weight(1f).padding(start = 10.dp)) {
                        Text("Diagnóstico agora", fontWeight = FontWeight.SemiBold)
                        listOf(
                            "Estado da conexão" to when (connState) { ConnState.OK -> "conectada"; ConnState.CONNECTING -> "conectando"; ConnState.LOST -> "sem conexão"; ConnState.NO_CAMERA -> "não configurada" },
                            "Câmera" to ip.ifBlank { "não configurada" },
                            "Stream ao vivo" to liveStream,
                            "Bateria do A22" to "${batteryPct(context)}%",
                            "Último evento" to lastEvent
                        ).forEach { (a, b) ->
                            Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                                Text(a, Modifier.weight(1f), fontSize = 13.sp, color = Color(0xFF9AA7B4))
                                Text(b, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Bateria e Tomada — A22 + Tomada Kian", fontWeight = FontWeight.SemiBold)
                var batPct by remember { mutableIntStateOf(batteryPct(context)) }
                var lowLim by remember { mutableIntStateOf(prefs.lowLim) }
                var highLim by remember { mutableIntStateOf(prefs.highLim) }
                LaunchedEffect(Unit) { while (true) { batPct = batteryPct(context); delay(5000) } }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (batPct >= 0) "$batPct%" else "--", fontSize = 34.sp, fontWeight = FontWeight.Bold)
                            if (isCharging(context)) {
                                Icon(Icons.Filled.Bolt, contentDescription = "Carregando", tint = GoodGreen, modifier = Modifier.size(24.dp))
                            }
                        }
                        Text(if (isCharging(context)) "Carregando agora" else "Bateria do A22 agora (real)", fontSize = 12.sp, color = Color(0xFF9AA7B4))
                    }
                    Column(Modifier.weight(1f)) { Text("$highLim%", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = GoodGreen); Text("Desligar a tomada neste nível", fontSize = 12.sp, color = Color(0xFF9AA7B4)) }
                    Column(Modifier.weight(1f)) { Text("$lowLim%", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE0A63C)); Text("Religar a tomada neste nível", fontSize = 12.sp, color = Color(0xFF9AA7B4)) }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Ligar aos:")
                    listOf(20, 30, 40).forEach { v -> FilterChip(selected = lowLim == v, onClick = { lowLim = v; prefs.lowLim = v }, label = { Text("$v%") }) }
                    Text("Desligar aos:")
                    listOf(80, 85, 90).forEach { v -> FilterChip(selected = highLim == v, onClick = { highLim = v; prefs.highLim = v }, label = { Text("$v%") }) }
                }
                Spacer(Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF2A2118)) {
                    Text("Os limites ficam salvos neste aparelho. A programação de segurança das 06h segue configurada no app Smart Life da tomada.",
                        Modifier.padding(12.dp), fontSize = 12.sp, color = Color(0xFFE0A63C))
                }
                Spacer(Modifier.height(14.dp))
                Text("Bebê", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    babyName,
                    { babyName = it; prefs.babyName = it },
                    label = { Text("Nome do bebê (aparece no Ao Vivo e no relatório)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(14.dp))
                Text("Aparelho dedicado (A22)", fontWeight = FontWeight.SemiBold)
                var bootOn by remember { mutableStateOf(prefs.bootStart) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Abrir a babá sozinha ao ligar/reiniciar o aparelho", Modifier.weight(1f), fontSize = 14.sp, color = Color(0xFFC9D4E0))
                    Switch(bootOn, { bootOn = it; prefs.bootStart = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Vigiar com o app em segundo plano ou o celular bloqueado (a câmera detecta e o Alerta abre sozinho)", Modifier.weight(1f), fontSize = 14.sp, color = Color(0xFFC9D4E0))
                    Switch(bgOn, { setBgVigia(it) })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = {
                        runCatching { (context as? android.app.Activity)?.startLockTask() }
                            .onSuccess { status = "App fixado nesta tela" }
                            .onFailure { status = "Fixar não foi permitido neste aparelho" }
                    }) { Text("Fixar o app nesta tela") }
                    Text("Para desfixar: botões Voltar + Aplicativos recentes juntos.", fontSize = 12.sp, color = Color(0xFF9AA7B4), modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { screen = Screen.REPOUSO }) { Text("Ir para o repouso") }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = { screen = Screen.LIVE }) { Text("Voltar ao Ao Vivo") }
                }
            }
        }

        Screen.REPOUSO -> {
            var now by remember { mutableStateOf(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())) }
            val uri = remember(ip, user, pass) {
                "rtsp://${android.net.Uri.encode(user)}:${android.net.Uri.encode(pass)}@$ip:554/stream2"
            }
            // Vigia real: quadros do stream leve (movimento no quadro) + eventos da camera (som/movimento)
            DisposableEffect(ip) {
                onDispose { monitor.stop() }
            }
            var downSince by remember { mutableLongStateOf(0L) }
            var downOpen by remember { mutableStateOf(false) }
            var downWarned by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                var hits = 0
                val needHits = 2
                while (true) {
                    now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                    if (ip.isNotBlank()) {
                        val level = monitor.motionLevel(prefs.maskL, prefs.maskT, prefs.maskR, prefs.maskB)
                        // Cobertura da noite: mais de 1 min sem quadro = periodo sem monitoramento
                        val nowMs = System.currentTimeMillis()
                        if (level == null) {
                            if (downSince == 0L) downSince = nowMs
                            else if (nowMs - downSince > 60_000L && !downOpen) {
                                recordHistory("offline")
                                downOpen = true
                            }
                            // Mais de 5 min sem camera durante a vigia: avisa na hora
                            if (downOpen && !downWarned && nowMs - downSince > 5 * 60_000L) {
                                downWarned = true
                                triggerAlert("Câmera fora do ar", record = false)
                            }
                        } else {
                            if (downOpen) {
                                recordHistory("online")
                                downOpen = false
                            }
                            downSince = 0L
                            downWarned = false
                        }
                        if (prefs.motionOn && level != null) {
                            val threshold = 0.10f - prefs.motionSens * 0.0008f
                            if (level > threshold) {
                                hits++
                                if (hits >= needHits) {
                                    hits = 0
                                    triggerAlert("Movimento no berço")
                                }
                            } else {
                                hits = 0
                            }
                        }
                    }
                    delay(800)
                }
            }
            LaunchedEffect(Unit) {
                while (true) {
                    if (ip.isNotBlank() && ptz != null) {
                        val kinds = runCatching { ptz.pullEventKinds() }.getOrNull()
                        if (kinds != null && "sound" in kinds && prefs.soundOn) triggerAlert("Som (choro)")
                        else if (kinds != null && "motion" in kinds && prefs.motionOn) triggerAlert("Movimento no berço")
                    }
                    delay(2500)
                }
            }
            Box(Modifier.fillMaxSize()) {
                if (ip.isNotBlank()) {
                    AndroidView(
                        factory = { ctx ->
                            TextureView(ctx).also { tv -> monitor.start(tv, uri) }
                        },
                        onRelease = { monitor.stop() },
                        modifier = Modifier.size(120.dp)
                    )
                }
                Column(
                    Modifier.fillMaxSize().background(Color.Black),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(now, fontSize = 72.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD7E1EC))
                    Spacer(Modifier.height(8.dp))
                    Surface(shape = RoundedCornerShape(20.dp), color = Accent) {
                        Text("Monitorando — som e movimento ativos", Modifier.padding(horizontal = 14.dp, vertical = 7.dp), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Último evento: $lastEvent", color = Color(0xFF9AA7B4), fontSize = 14.sp)
                    Text("Bateria ${batteryPct(context)}% · vigia local ativa", color = Color(0xFF5F6E7E), fontSize = 13.sp)
                    if (System.currentTimeMillis() < silencedUntil) {
                        Text("Alertas silenciados por alguns minutos", color = Color(0xFFE0A63C), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { screen = Screen.LIVE }) { Text("Tocar para ver o bebê") }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = { setBgVigia(!bgOn) }) {
                        Text(if (bgOn) "Vigia com tela bloqueada: LIGADA (toque p/ desligar)" else "Vigiar também com a tela bloqueada")
                    }
                    if (bgOn) {
                        Text(
                            "Pode bloquear o celular: a câmera vigia e o Alerta abre sozinho por cima do bloqueio.",
                            color = Color(0xFF5F6E7E), fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Screen.ALERTA -> {
            val onTime = prefs.onTimeSec
            LaunchedEffect(motive) {
                delay(onTime * 1000L)
                if (screen == Screen.ALERTA) screen = Screen.REPOUSO
            }
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth().background(AlertRed).padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("ALERTA · $motive detectado", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.weight(1f))
                    Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()), color = Color.White, fontWeight = FontWeight.Bold)
                }
                VideoBox(vlc, ip, user, pass, liveStream, Modifier.fillMaxWidth().weight(1f), showMask = true, alert = true,
                    maskL = prefs.maskL, maskT = prefs.maskT, maskR = prefs.maskR, maskB = prefs.maskB)
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Tile("Ouvir agora", Modifier.weight(1f), primary = true) { listenOn = true; prefs.listenOn = true; screen = Screen.LIVE }
                    Tile("Silenciar 5 min", Modifier.weight(1f)) { silencedUntil = System.currentTimeMillis() + 5 * 60_000L; prefs.silencedUntilPref = silencedUntil; screen = Screen.REPOUSO }
                    Text("Apaga sozinha em ${onTime}s", fontSize = 12.sp, color = Color(0xFF9AA7B4))
                }
            }
        }
    }
}

@Composable
private fun MascaraEditor(
    l: Float, t: Float, r: Float, b: Float,
    onCorner: (Int, Float, Float) -> Unit,
    onMoveAll: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
    pinchEnabled: Boolean = false,
    onPinch: (Float, Float, Float) -> Unit = { _, _, _ -> }
) {
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val handlePx = with(density) { 19.dp.toPx() }
    // Um gesto so para tudo: ponta, quadro inteiro ou pinca (antes eram 3 camadas disputando o toque)
    val cornersNow by rememberUpdatedState(listOf(l to t, r to t, r to b, l to b))
    val onCornerNow by rememberUpdatedState(onCorner)
    val onMoveAllNow by rememberUpdatedState(onMoveAll)
    val onPinchNow by rememberUpdatedState(onPinch)
    Box(
        modifier.onSizeChanged { boxSize = it }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (boxSize.width == 0 || boxSize.height == 0) return@awaitEachGesture
                    val w = boxSize.width.toFloat()
                    val h = boxSize.height.toFloat()
                    val cornersPx = cornersNow.map { Offset(it.first * w, it.second * h) }
                    val hitR = 52.dp.toPx()
                    var target = cornersPx.indexOfFirst { (it - down.position).getDistance() <= hitR }
                    val inside = down.position.x in cornersPx[0].x..cornersPx[1].x &&
                        down.position.y in cornersPx[0].y..cornersPx[3].y
                    var dragging = target >= 0 || inside
                    var pinching = false
                    var lastDist = 0f
                    var lastCx = 0f
                    var lastCy = 0f
                    var lastPos = down.position
                    while (true) {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.isEmpty()) break
                        if (pressed.size >= 2) {
                            val cx = pressed.map { it.position.x }.average().toFloat()
                            val cy = pressed.map { it.position.y }.average().toFloat()
                            val dx = pressed[0].position.x - pressed[1].position.x
                            val dy = pressed[0].position.y - pressed[1].position.y
                            val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                            if (pinching && lastDist > 0f && pinchEnabled) {
                                onPinchNow(dist / lastDist, cx - lastCx, cy - lastCy)
                            }
                            pinching = true
                            lastDist = dist
                            lastCx = cx
                            lastCy = cy
                            lastPos = Offset(cx, cy)
                            pressed.forEach { it.consume() }
                        } else if (pinching) {
                            pressed.forEach { it.consume() }
                        } else if (dragging) {
                            val ch = pressed.first()
                            val delta = ch.position - lastPos
                            lastPos = ch.position
                            if (delta != Offset.Zero) {
                                if (target >= 0) onCornerNow(target, delta.x / w, delta.y / h)
                                else onMoveAllNow(delta.x / w, delta.y / h)
                            }
                            ch.consume()
                        }
                    }
                }
            }
    ) {
        MaskOverlay(Modifier.fillMaxSize(), false, l, t, r, b)
        // 4 pontas (so visual; quem recebe o toque e o gesto unico acima)
        val corners = listOf(l to t, r to t, r to b, l to b)
        corners.forEachIndexed { _, (cx, cy) ->
            Box(
                Modifier
                    .offset {
                        IntOffset(
                            (cx * boxSize.width - handlePx).roundToInt(),
                            (cy * boxSize.height - handlePx).roundToInt()
                        )
                    }
                    .size(38.dp).clip(CircleShape)
                    .background(Accent.copy(alpha = 0.9f))
                    .border(2.dp, Color.White, CircleShape)
            )
        }
    }
}
