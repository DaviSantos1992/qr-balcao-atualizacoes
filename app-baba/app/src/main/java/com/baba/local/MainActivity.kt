package com.baba.local

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ControlCamera
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.Mic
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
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

private enum class Screen { LIVE, CAMERA, VIGIA, MASCARA, BATERIA, AJUSTES, REPOUSO, ALERTA }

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
    var demo: Boolean
        get() = p.getBoolean("demo", true)
        set(v) = p.edit().putBoolean("demo", v).apply()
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
    var maskCx: Float
        get() = p.getFloat("maskCx", 0.55f)
        set(v) = p.edit().putFloat("maskCx", v).apply()
    var maskCy: Float
        get() = p.getFloat("maskCy", 0.62f)
        set(v) = p.edit().putFloat("maskCy", v).apply()
    var maskW: Float
        get() = p.getFloat("maskW", 0.38f)
        set(v) = p.edit().putFloat("maskW", v).apply()
    var maskH: Float
        get() = p.getFloat("maskH", 0.36f)
        set(v) = p.edit().putFloat("maskH", v).apply()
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

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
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
private fun DemoNursery(modifier: Modifier = Modifier, showMask: Boolean = false, alert: Boolean = false,
                        maskCx: Float = 0.55f, maskCy: Float = 0.62f, maskW: Float = 0.38f, maskH: Float = 0.36f) {
    Canvas(modifier = modifier.background(Color(0xFF1C2428))) {
        val w = size.width
        val h = size.height
        val line = Color(0xFF9AA7B4)
        drawRect(line, topLeft = Offset(w * 0.05f, h * 0.08f), size = Size(w * 0.16f, h * 0.30f), style = Stroke(3f))
        drawLine(line, Offset(w * 0.13f, h * 0.08f), Offset(w * 0.13f, h * 0.38f), 3f)
        drawCircle(line, center = Offset(w * 0.88f, h * 0.16f), radius = 18f, style = Stroke(3f))
        // berço
        val cx = w * 0.32f
        val cy = h * 0.42f
        val cw = w * 0.52f
        val ch = h * 0.44f
        drawRect(Color(0xFFC3CEDA), topLeft = Offset(cx, cy), size = Size(cw, ch), style = Stroke(5f))
        var bx = cx + 24f
        while (bx < cx + cw - 8f) {
            drawLine(Color(0xFFA6B2C0), Offset(bx, cy + 12f), Offset(bx, cy + ch - 12f), 5f)
            bx += 34f
        }
        drawOval(Color(0xFFD3DCE6), topLeft = Offset(cx + cw * 0.28f, cy + ch * 0.38f), size = Size(cw * 0.30f, ch * 0.20f))
        drawCircle(Color(0xFFDDE6EF), center = Offset(cx + cw * 0.33f, cy + ch * 0.42f), radius = 15f)
        if (showMask) {
            val mw = w * maskW
            val mh = h * maskH
            val mx = w * maskCx - mw / 2
            val my = h * maskCy - mh / 2
            drawRect(if (alert) AlertRed else Color(0xFF39B8C9), topLeft = Offset(mx, my), size = Size(mw, mh), style = Stroke(4f))
        }
    }
}

@Composable
private fun MaskOverlay(modifier: Modifier = Modifier, alert: Boolean = false,
                        maskCx: Float = 0.55f, maskCy: Float = 0.62f, maskW: Float = 0.38f, maskH: Float = 0.36f) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val rectW = w * maskW
        val rectH = h * maskH
        drawRect(
            if (alert) AlertRed else Color(0xFF39B8C9),
            topLeft = Offset(w * maskCx - rectW / 2, h * maskCy - rectH / 2),
            size = Size(rectW, rectH),
            style = Stroke(5f)
        )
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

    fun play(uri: String, onStatus: (String) -> Unit) {
        player.setEventListener { event ->
            when (event.type) {
                MediaPlayer.Event.Playing -> onStatus("Vídeo conectado")
                MediaPlayer.Event.EncounteredError -> onStatus("Erro no vídeo — confira IP, usuário e senha da câmera")
                MediaPlayer.Event.EndReached -> onStatus("Vídeo encerrado pela câmera — reconectando ao reabrir")
            }
        }
        val media = Media(libVlc, android.net.Uri.parse(uri))
        media.addOption(":rtsp-tcp")
        media.addOption(":network-caching=250")
        player.media = media
        media.release()
        player.play()
    }

    fun attach(layout: VLCVideoLayout) {
        runCatching { player.attachViews(layout, null, false, false) }
    }

    fun detachAndStop() {
        runCatching { player.detachViews() }
        runCatching { player.stop() }
    }
}

@Composable
private fun VideoBox(vlc: VlcHolder, ip: String, user: String, pass: String, stream: String, demo: Boolean,
                     modifier: Modifier = Modifier, showMask: Boolean = false, alert: Boolean = false,
                     maskCx: Float = 0.55f, maskCy: Float = 0.62f, maskW: Float = 0.38f, maskH: Float = 0.36f,
                     onStatus: (String) -> Unit = {}) {
    if (demo || ip.isBlank()) {
        DemoNursery(modifier, showMask, alert, maskCx, maskCy, maskW, maskH)
        return
    }
    LaunchedEffect(ip, user, pass, stream) {
        onStatus("Conectando em rtsp://$ip:554/$stream …")
        val uri = "rtsp://${android.net.Uri.encode(user)}:${android.net.Uri.encode(pass)}@$ip:554/$stream"
        vlc.play(uri, onStatus)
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
            MaskOverlay(Modifier.fillMaxSize(), alert, maskCx, maskCy, maskW, maskH)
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
        modifier = modifier.height(58.dp),
        shape = RoundedCornerShape(14.dp),
        colors = if (primary) ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White)
        else ButtonDefaults.buttonColors(containerColor = Color(0xFF2A3646), contentColor = Color.White)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp))
            Text(label, fontSize = 9.sp)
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

private fun batteryPct(context: Context): Int {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    return if (level >= 0 && scale > 0) level * 100 / scale else -1
}


@Composable
private fun DragJoystick(ptz: OnvifPtz?, onStatus: (String) -> Unit, modifier: Modifier = Modifier) {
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
    var demo by remember { mutableStateOf(prefs.demo || prefs.ip.isBlank()) }
    var liveStream by remember { mutableStateOf(prefs.liveStream) }
    var status by remember { mutableStateOf(if (demo) "Modo demonstração: testando as telas sem câmera" else "Pronto") }
    var menuOpen by remember { mutableStateOf(false) }
    var chromeVisible by remember { mutableStateOf(true) }
    var brightness by remember { mutableFloatStateOf(0.7f) }
    var brightOpen by remember { mutableStateOf(false) }
    var fillMode by remember { mutableStateOf(false) }
    LaunchedEffect(brightness) {
        (context as? android.app.Activity)?.let { act ->
            val attrs = act.window.attributes
            attrs.screenBrightness = brightness
            act.window.attributes = attrs
        }
    }
    var ptzOpen by remember { mutableStateOf(false) }
    var motive by remember { mutableStateOf("Som (choro)") }
    var lastEvent by remember { mutableStateOf("nenhum evento ainda") }
    val scope = rememberCoroutineScope()
    val vlc = remember { VlcHolder(context.applicationContext) }

    val ptz = remember(ip, user, pass, demo) {
        if (!demo && ip.isNotBlank()) OnvifPtz(ip, user, pass) else null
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

    fun simulate(kind: String) {
        motive = kind
        lastEvent = "$kind · ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())}"
        screen = Screen.ALERTA
    }

    when (screen) {
        Screen.LIVE -> {
            Box(Modifier.fillMaxSize()) {
                VideoBox(vlc, ip, user, pass, liveStream, demo,
                    if (fillMode) Modifier.fillMaxSize().graphicsLayer { scaleX = 1.28f; scaleY = 1.28f }
                    else Modifier.fillMaxSize(),
                    onStatus = { status = it })
                // Toque no vídeo: com menu aberto, fecha o menu; sem menu, mostra/esconde as bordas
                Box(
                    Modifier.fillMaxSize().pointerInput(Unit) {
                        detectTapGestures(onTap = {
                            if (menuOpen) menuOpen = false else chromeVisible = !chromeVisible
                        })
                    }
                )
                if (chromeVisible) {
                Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(Modifier.align(Alignment.CenterStart), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(if (demo) Color(0xFFE0A63C) else GoodGreen))
                        Spacer(Modifier.width(6.dp))
                        Text(if (demo) "DEMONSTRAÇÃO" else "MC210 · Berço", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Surface(
                        modifier = Modifier.align(Alignment.Center),
                        shape = RoundedCornerShape(16.dp), color = Color.Black.copy(alpha = 0.45f)
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(9.dp).clip(CircleShape).background(AlertRed))
                            Spacer(Modifier.width(6.dp))
                            Text("Ao vivo", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Text("${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())} · ${batteryPct(context)}%", Modifier.align(Alignment.CenterEnd), fontSize = 12.sp, color = Color(0xFFD7E1EC))
                }
                Button(
                    onClick = { menuOpen = !menuOpen },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp).size(54.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Accent)
                ) { Text("☰", fontSize = 26.sp) }
                }

                if (chromeVisible && !menuOpen) {
                    DragJoystick(ptz, { status = it }, Modifier.align(Alignment.BottomStart).padding(16.dp))
                }

                if (menuOpen) {
                    Column(
                        Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                            .background(Color(0xF0141B23)).padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { menuOpen = false }) { Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar") }
                            Text("Opções", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            Text("toque no vídeo para fechar", fontSize = 11.sp, color = Color(0xFF9AA7B4))
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconTile(Icons.Filled.Mic, "Falar", Modifier.weight(1f), primary = true) { status = "Falar: áudio de 2 vias entra na próxima etapa de teste" }
                            IconTile(Icons.Filled.Brightness6, "Brilho", Modifier.weight(1f)) { brightOpen = !brightOpen }
                            IconTile(Icons.Filled.Snooze, "Soneca", Modifier.weight(1f)) { menuOpen = false; screen = Screen.REPOUSO }
                            IconTile(Icons.Filled.Visibility, "Vigia", Modifier.weight(1f)) { menuOpen = false; screen = Screen.VIGIA }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconTile(Icons.Filled.BatteryFull, "Bateria", Modifier.weight(1f)) { menuOpen = false; screen = Screen.BATERIA }
                            IconTile(Icons.Filled.Settings, "Ajustes", Modifier.weight(1f)) { menuOpen = false; screen = Screen.AJUSTES }
                            IconTile(Icons.Filled.FitScreen, "Tela", Modifier.weight(1f)) { fillMode = !fillMode; status = if (fillMode) "Tela: preencher (corta um pouco em cima/embaixo)" else "Tela: ajustar (imagem inteira, com faixas)" }
                            IconTile(Icons.Filled.Close, "Fechar", Modifier.weight(1f)) { menuOpen = false }
                        }
                        if (brightOpen) {
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Brightness6, contentDescription = "Brilho", modifier = Modifier.size(20.dp))
                                Slider(brightness, { brightness = it }, valueRange = 0.05f..1f, modifier = Modifier.weight(1f))
                                Text("${(brightness * 100).roundToInt()}%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (status.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(status, fontSize = 12.sp, color = Color(0xFF9AA7B4))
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
                    Text("Demonstração sem câmera")
                    Switch(checked = demo, onCheckedChange = { demo = it })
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
                        prefs.ip = ip; prefs.user = user; prefs.pass = pass; prefs.demo = demo; prefs.liveStream = liveStream
                        status = "Câmera salva"
                        screen = Screen.LIVE
                    }) { Text("Salvar e ir ao Ao Vivo") }
                    OutlinedButton(onClick = { screen = Screen.LIVE }) { Text("Cancelar") }
                }
                Text("Só salve depois que o teste responder. O app não guarda IP como verdade absoluta: em viagem, use Procurar de novo.", Modifier.padding(top = 10.dp), fontSize = 12.sp, color = Color(0xFF9AA7B4))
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
                        OutlinedButton(onClick = { screen = Screen.MASCARA }) { Text("Ajustar máscara do berço") }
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
                Text("Nesta versão de teste os limiares ficam salvos; a detecção automática entra ligada ao stream na próxima etapa.", Modifier.padding(top = 10.dp), fontSize = 12.sp, color = Color(0xFFE0A63C))
            }
        }

        Screen.MASCARA -> {
            var cx by remember { mutableFloatStateOf(prefs.maskCx) }
            var cy by remember { mutableFloatStateOf(prefs.maskCy) }
            var mw by remember { mutableFloatStateOf(prefs.maskW) }
            var mh by remember { mutableFloatStateOf(prefs.maskH) }
            Column(Modifier.fillMaxSize().padding(14.dp)) {
                BackTitle("4 · Máscara do Berço — arraste o retângulo") { screen = Screen.VIGIA }
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().weight(1f)) {
                    VideoBox(vlc, ip, user, pass, "stream2", demo, Modifier.fillMaxSize())
                    BoxWithMask(cx, cy, mw, mh) { dx, dy -> cx = (cx + dx).coerceIn(0.15f, 0.9f); cy = (cy + dy).coerceIn(0.2f, 0.85f) }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Tamanho:", fontWeight = FontWeight.SemiBold)
                    FilterChip(selected = mw == 0.26f, onClick = { mw = 0.26f; mh = 0.26f }, label = { Text("Menor") })
                    FilterChip(selected = mw == 0.38f, onClick = { mw = 0.38f; mh = 0.36f }, label = { Text("Berço") })
                    FilterChip(selected = mw == 0.52f, onClick = { mw = 0.52f; mh = 0.48f }, label = { Text("Maior") })
                    Spacer(Modifier.weight(1f))
                    Button(onClick = { prefs.maskCx = cx; prefs.maskCy = cy; prefs.maskW = mw; prefs.maskH = mh; screen = Screen.VIGIA }) { Text("Salvar máscara") }
                }
            }
        }

        Screen.BATERIA -> {
            var pct by remember { mutableIntStateOf(batteryPct(context)) }
            var low by remember { mutableIntStateOf(prefs.lowLim) }
            var high by remember { mutableIntStateOf(prefs.highLim) }
            LaunchedEffect(Unit) { while (true) { pct = batteryPct(context); delay(5000) } }
            Column(Modifier.fillMaxSize().padding(18.dp).verticalScroll(rememberScrollState())) {
                BackTitle("5 · Bateria e Tomada — A22 + Tomada Kian") { screen = Screen.LIVE }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) { Text(if (pct >= 0) "$pct%" else "--", fontSize = 44.sp, fontWeight = FontWeight.Bold); Text("Bateria do A22 agora (real)", fontSize = 13.sp, color = Color(0xFF9AA7B4)) }
                    Column(Modifier.weight(1f)) { Text("$high%", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = GoodGreen); Text("Desligar a tomada neste nível", fontSize = 13.sp, color = Color(0xFF9AA7B4)) }
                    Column(Modifier.weight(1f)) { Text("$low%", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE0A63C)); Text("Religar a tomada neste nível", fontSize = 13.sp, color = Color(0xFF9AA7B4)) }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Ligar aos:")
                    listOf(20, 30, 40).forEach { v -> FilterChip(selected = low == v, onClick = { low = v; prefs.lowLim = v }, label = { Text("$v%") }) }
                    Text("Desligar aos:")
                    listOf(80, 85, 90).forEach { v -> FilterChip(selected = high == v, onClick = { high = v; prefs.highLim = v }, label = { Text("$v%") }) }
                }
                Spacer(Modifier.height(12.dp))
                Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF2A2118)) {
                    Text("Tomada Kian: nesta versão de teste os limites ficam salvos, mas o comando automático da tomada (Tuya local) entra na próxima etapa. Até lá, a programação das 06h segue no Smart Life.",
                        Modifier.padding(12.dp), fontSize = 13.sp, color = Color(0xFFE0A63C))
                }
                Spacer(Modifier.height(12.dp))
                Button(onClick = { screen = Screen.LIVE }) { Text("Voltar ao Ao Vivo") }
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
                            "Modo" to if (demo) "demonstração (sem câmera)" else "câmera real",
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
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { simulate("Som (choro)") }) { Text("Simular choro (teste)") }
                    Button(onClick = { simulate("Movimento no berço") }) { Text("Simular movimento (teste)") }
                    OutlinedButton(onClick = { screen = Screen.REPOUSO }) { Text("Testar repouso") }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = { screen = Screen.LIVE }) { Text("Voltar ao Ao Vivo") }
                }
            }
        }

        Screen.REPOUSO -> {
            var now by remember { mutableStateOf(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())) }
            LaunchedEffect(Unit) { while (true) { now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()); delay(1000) } }
            Column(Modifier.fillMaxSize().background(Color.Black), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(now, fontSize = 72.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD7E1EC))
                Spacer(Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(20.dp), color = Accent) {
                    Text("Monitorando — som e movimento ativos", Modifier.padding(horizontal = 14.dp, vertical = 7.dp), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(10.dp))
                Text("Último evento: $lastEvent", color = Color(0xFF9AA7B4), fontSize = 14.sp)
                Text("Bateria ${batteryPct(context)}% · ${if (demo) "demonstração" else "MC210 conectada"}", color = Color(0xFF5F6E7E), fontSize = 13.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { screen = Screen.LIVE }) { Text("Tocar para ver o bebê") }
                    OutlinedButton(onClick = { simulate("Som (choro)") }) { Text("Simular evento") }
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
                VideoBox(vlc, ip, user, pass, liveStream, demo, Modifier.fillMaxWidth().weight(1f), showMask = true, alert = true,
                    maskCx = prefs.maskCx, maskCy = prefs.maskCy, maskW = prefs.maskW, maskH = prefs.maskH)
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Tile("Ouvir agora", Modifier.weight(1f), primary = true) { screen = Screen.LIVE }
                    Tile("Falar com o bebê", Modifier.weight(1f)) { status = "Falar: próxima etapa de teste" }
                    Tile("Silenciar 5 min", Modifier.weight(1f)) { screen = Screen.REPOUSO }
                    Text("Apaga sozinha em ${onTime}s", fontSize = 12.sp, color = Color(0xFF9AA7B4))
                }
            }
        }
    }
}

@Composable
private fun BoxWithMask(cx: Float, cy: Float, mw: Float, mh: Float, onDrag: (Float, Float) -> Unit) {
    // Arrastar em qualquer ponto move o centro da máscara (v0.1; cantos ajustáveis numa próxima versão)
    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            detectDragGestures { _, drag ->
                onDrag(drag.x / size.width, drag.y / size.height)
            }
        }
    ) {
        MaskOverlay(Modifier.fillMaxSize(), false, cx, cy, mw, mh)
    }
}
