package com.baba.local

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.MulticastSocket
import java.net.URL
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

/**
 * Controle PTZ da Mercusys MC210 via ONVIF (porta 2020), sem nuvem.
 * Fluxo: GetServices -> GetProfiles -> ContinuousMove / Stop, com
 * autenticacao WS-Security por resumo de senha (PasswordDigest).
 */
class OnvifPtz(
    private val host: String,
    private val user: String,
    private val password: String,
) {
    private var ptzUrl: String? = null
    private var mediaUrl: String? = null
    private var profileToken: String? = null

    private fun securityHeader(): String {
        val nonceBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val nonce = Base64.encodeToString(nonceBytes, Base64.NO_WRAP)
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("UTC")
        val created = fmt.format(Date())
        val md = MessageDigest.getInstance("SHA-1")
        md.update(nonceBytes)
        md.update(created.toByteArray(Charsets.UTF_8))
        md.update(password.toByteArray(Charsets.UTF_8))
        val digest = Base64.encodeToString(md.digest(), Base64.NO_WRAP)
        return """<wsse:Security xmlns:wsse="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd"><wsse:UsernameToken><wsse:Username>$user</wsse:Username><wsse:Password Type="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-username-token-profile-1.0#PasswordDigest">$digest</wsse:Password><wsse:Nonce EncodingType="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-soap-message-security-1.0#Base64Binary">$nonce</wsse:Nonce><wsu:Created xmlns:wsu="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd">$created</wsu:Created></wsse:UsernameToken></wsse:Security>"""
    }

    private suspend fun soap(url: String, body: String): String = withContext(Dispatchers.IO) {
        val envelope = """<?xml version="1.0" encoding="utf-8"?><s:Envelope xmlns:s="http://www.w3.org/2003/05/soap-envelope" xmlns:tt="http://www.onvif.org/ver10/schema" xmlns:tds="http://www.onvif.org/ver10/device/wsdl" xmlns:trt="http://www.onvif.org/ver10/media/wsdl" xmlns:tptz="http://www.onvif.org/ver20/ptz/wsdl"><s:Header>${securityHeader()}</s:Header><s:Body>$body</s:Body></s:Envelope>"""
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Content-Type", "application/soap+xml; charset=utf-8")
        conn.connectTimeout = 4000
        conn.readTimeout = 4000
        conn.doOutput = true
        OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(envelope) }
        val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
        val text = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
        if (conn.responseCode !in 200..299) throw IllegalStateException("ONVIF HTTP ${conn.responseCode}: ${text.take(200)}")
        text
    }

    private suspend fun ensureSession() {
        if (ptzUrl != null && profileToken != null) return
        val deviceUrl = "http://$host:2020/onvif/device_service"
        val services = soap(deviceUrl, "<tds:GetServices><tds:IncludeCapability>false</tds:IncludeCapability></tds:GetServices>")
        val xaddrs = Regex("<[^>]*XAddr>([^<]+)</[^>]*XAddr>").findAll(services).map { it.groupValues[1].trim() }.toList()
        ptzUrl = xaddrs.firstOrNull { it.contains("ptz", ignoreCase = true) } ?: "http://$host:2020/onvif/ptz_service"
        mediaUrl = xaddrs.firstOrNull { it.contains("media", ignoreCase = true) } ?: "http://$host:2020/onvif/media_service"
        val profiles = soap(mediaUrl!!, "<trt:GetProfiles/>")
        profileToken = Regex("""<trt:Profiles[^>]*token="([^"]+)"""").find(profiles)?.groupValues?.get(1)
            ?: Regex("""Profiles[^>]*token="([^"]+)"""").find(profiles)?.groupValues?.get(1)
            ?: throw IllegalStateException("Perfil ONVIF não encontrado")
    }

    suspend fun move(x: Float, y: Float) {
        ensureSession()
        val body = """<tptz:ContinuousMove><tptz:ProfileToken>$profileToken</tptz:ProfileToken><tptz:Velocity><tt:PanTilt x="$x" y="$y"/></tptz:Velocity></tptz:ContinuousMove>"""
        soap(ptzUrl!!, body)
    }

    suspend fun stop() {
        runCatching {
            ensureSession()
            val body = """<tptz:Stop><tptz:ProfileToken>$profileToken</tptz:ProfileToken><tptz:PanTilt>true</tptz:PanTilt><tptz:Zoom>false</tptz:Zoom></tptz:Stop>"""
            soap(ptzUrl!!, body)
        }
    }

    suspend fun testConnection(): String = withContext(Dispatchers.IO) {
        ensureSession()
        "Câmera respondeu no ONVIF (perfil $profileToken)"
    }

    companion object {
        /** Descoberta ONVIF (WS-Discovery) na rede local. Devolve o IP da primeira câmera que responder. */
        suspend fun discover(timeoutMs: Int = 3500): String? = withContext(Dispatchers.IO) {
            val messageId = "urn:uuid:${UUID.randomUUID()}"
            val probe = """<?xml version="1.0" encoding="utf-8"?><e:Envelope xmlns:e="http://www.w3.org/2003/05/soap-envelope" xmlns:w="http://schemas.xmlsoap.org/ws/2004/08/addressing" xmlns:d="http://schemas.xmlsoap.org/ws/2005/04/discovery" xmlns:dn="http://www.onvif.org/ver10/network/wsdl"><e:Header><w:MessageID>$messageId</w:MessageID><w:To>urn:schemas-xmlsoap-org:ws:2005:04:discovery</w:To><w:Action>http://schemas.xmlsoap.org/ws/2005/04/discovery/Probe</w:Action></e:Header><e:Body><d:Probe><d:Types>dn:NetworkVideoTransmitter</d:Types></d:Probe></e:Body></e:Envelope>"""
            var socket: MulticastSocket? = null
            try {
                socket = MulticastSocket()
                socket.soTimeout = timeoutMs
                val group = InetAddress.getByName("239.255.255.250")
                val data = probe.toByteArray(Charsets.UTF_8)
                socket.send(DatagramPacket(data, data.size, InetSocketAddress(group, 3702)))
                val buf = ByteArray(8192)
                val packet = DatagramPacket(buf, buf.size)
                socket.receive(packet)
                val text = String(packet.data, 0, packet.length, Charsets.UTF_8)
                val ip = Regex("""https?://(\d+\.\d+\.\d+\.\d+)""").find(text)?.groupValues?.get(1)
                ip ?: packet.address?.hostAddress
            } catch (e: Exception) {
                null
            } finally {
                socket?.close()
            }
        }

        suspend fun tcpReachable(host: String, port: Int, timeoutMs: Int = 2500): Boolean = withContext(Dispatchers.IO) {
            try {
                java.net.Socket().use { it.connect(InetSocketAddress(host, port), timeoutMs) }
                true
            } catch (e: Exception) {
                false
            }
        }
    }
}
