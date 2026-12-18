package com.privatelink.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.Bitmap
import android.net.Uri
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import java.security.SecureRandom

private val Background = Color(0xFF080A0F)
private val Surface = Color(0xFF141923)
private val Accent = Color(0xFF58D6A5)

class MainActivity : ComponentActivity() {
    private var scannedPayload by mutableStateOf<String?>(null)
    private val qrScanner = registerForActivityResult(ScanContract()) { result ->
        if (result.contents != null) scannedPayload = result.contents
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        setContent {
            PrivateLinkApp(
                scannedPayload = scannedPayload,
                onScan = {
                    val options = ScanOptions().apply {
                        setPrompt("Scanne le QR code Private Link de l'appelant")
                        setBeepEnabled(false)
                        setOrientationLocked(false)
                        setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                    }
                    qrScanner.launch(options)
                },
                onDismissScan = { scannedPayload = null }
            )
        }
    }
}

@Composable
private fun PrivateLinkApp(
    scannedPayload: String?,
    onScan: () -> Unit,
    onDismissScan: () -> Unit
) {
    var inviteToken by remember { mutableStateOf<String?>(null) }
    var mode by remember { mutableStateOf("Vidéo") }
    var inviteType by remember { mutableStateOf("Individuel") }
    val parsedInvite = remember(scannedPayload) { parseInvite(scannedPayload) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Background, surface = Surface, primary = Accent,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = Background) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(22.dp))
                Icon(Icons.Default.Security, contentDescription = null, tint = Accent, modifier = Modifier.size(42.dp))
                Spacer(Modifier.height(10.dp))
                Text("PRIVATE LINK", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
                Text("Communication privée", color = Color.LightGray, fontSize = 13.sp)
                Spacer(Modifier.height(28.dp))

                Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                        Text("Créer un appel", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("Prépare une invitation à transmettre par QR code.", color = Color.LightGray, fontSize = 13.sp)
                        Spacer(Modifier.height(16.dp))
                        Text("Type d'appel", color = Color.LightGray, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = mode == "Audio", onClick = { mode = "Audio" }, label = { Text("Audio") }, leadingIcon = { Icon(Icons.Default.Call, null) })
                            FilterChip(selected = mode == "Vidéo", onClick = { mode = "Vidéo" }, label = { Text("Vidéo") })
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Participants", color = Color.LightGray, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = inviteType == "Individuel", onClick = { inviteType = "Individuel" }, label = { Text("Individuel") })
                            FilterChip(selected = inviteType == "Groupe", onClick = { inviteType = "Groupe" }, label = { Text("Groupe") }, leadingIcon = { Icon(Icons.Default.Group, null) })
                        }
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { inviteToken = newInviteToken() }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
                            Text("Créer le QR d'invitation")
                        }
                    }
                }

                inviteToken?.let { token ->
                    Spacer(Modifier.height(18.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, tint = Accent, modifier = Modifier.size(28.dp))
                            Text("Invitation créée", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(Modifier.height(12.dp))
                            val payload = remember(token, mode, inviteType) { makeInvitePayload(token, mode, inviteType) }
                            val bitmap = remember(payload) { makeQr(payload) }
                            if (bitmap != null) Image(bitmap.asImageBitmap(), contentDescription = "QR code d'invitation", modifier = Modifier.size(220.dp).background(Color.White, RoundedCornerShape(8.dp)).padding(8.dp))
                            Spacer(Modifier.height(10.dp))
                            Text("Code : $token", color = Accent, fontSize = 12.sp)
                            Text("Invitation de type $mode • $inviteType", color = Color.LightGray, fontSize = 12.sp)
                            Text("Cette étape crée l'identifiant du salon. La connexion audio/vidéo P2P sera ajoutée dans le moteur WebRTC.", color = Color(0xFFFFD27D), fontSize = 11.sp)
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                OutlinedButton(onClick = onScan, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Rejoindre en scannant un QR")
                }

                if (scannedPayload != null) {
                    Spacer(Modifier.height(14.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Link, contentDescription = null, tint = Accent, modifier = Modifier.size(26.dp))
                            Text("Résultat du scan", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            if (parsedInvite != null) {
                                Spacer(Modifier.height(8.dp))
                                Text("Invitation Private Link reconnue", color = Accent)
                                Text("Salon : ${parsedInvite.token}", color = Color.LightGray, fontSize = 12.sp)
                                Text("Mode : ${parsedInvite.mode} • ${parsedInvite.type}", color = Color.LightGray, fontSize = 12.sp)
                                Text("Le QR est reconnu. La négociation P2P et le démarrage de l'appel ne sont pas encore activés.", color = Color(0xFFFFD27D), fontSize = 11.sp)
                            } else {
                                Text("Ce QR code n'est pas une invitation Private Link valide.", color = Color(0xFFFF8A80), fontSize = 12.sp)
                            }
                            Spacer(Modifier.height(12.dp))
                            TextButton(onClick = onDismissScan) { Text("Fermer") }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                Text("Jusqu'à 100 participants : objectif de conception, non disponible dans cette version.", color = Color.LightGray, fontSize = 11.sp)
                Spacer(Modifier.height(6.dp))
                Text("Sans compte • QR code • Protection écran", color = Color.Gray, fontSize = 11.sp)
            }
        }
    }
}

private data class InviteData(val token: String, val mode: String, val type: String)

private fun makeInvitePayload(token: String, mode: String, type: String): String =
    "privatelink://invite/$token?mode=${Uri.encode(mode)}&type=${Uri.encode(type)}&v=1"

private fun parseInvite(raw: String?): InviteData? {
    if (raw.isNullOrBlank()) return null
    return try {
        val uri = Uri.parse(raw)
        if (uri.scheme != "privatelink" || uri.host != "invite") return null
        val token = uri.pathSegments.firstOrNull() ?: return null
        if (!token.matches(Regex("[a-f0-9]{24}"))) return null
        val mode = uri.getQueryParameter("mode") ?: "Vidéo"
        val type = uri.getQueryParameter("type") ?: "Individuel"
        if (uri.getQueryParameter("v") != "1") return null
        if (mode !in setOf("Audio", "Vidéo") || type !in setOf("Individuel", "Groupe")) return null
        InviteData(token, mode, type)
    } catch (_: Exception) { null }
}

private fun newInviteToken(): String {
    val bytes = ByteArray(12)
    SecureRandom().nextBytes(bytes)
    return bytes.joinToString("") { "%02x".format(it) }
}

private fun makeQr(value: String): Bitmap? = try {
    val matrix = QRCodeWriter().encode(value, BarcodeFormat.QR_CODE, 512, 512)
    Bitmap.createBitmap(512, 512, Bitmap.Config.RGB_565).also { bitmap ->
        for (x in 0 until 512) for (y in 0 until 512) {
            bitmap.setPixel(x, y, if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
        }
    }
} catch (_: Exception) { null }
