package com.example.microsunmanagement.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.microsunmanagement.R
import com.example.microsunmanagement.navigation.Routes
import com.example.microsunmanagement.viewmodel.AppViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

private data class VoiceRouteMatch(
    val label: String,
    val route: String,
    val keys: List<String>
)

private val ANDROID_VOICE_ROUTES = listOf(
    VoiceRouteMatch("Nutrient Care", Routes.NUTRIENT_CARE, listOf("nutrient care", "nutrient", "nutrients", "fertilizer", "dosage", "npk", "urea")),
    VoiceRouteMatch("Disease Scan", Routes.DISEASE_SCAN, listOf("disease scan", "disease", "scan leaf", "leaf scan", "fungus", "panama", "sigatoka")),
    VoiceRouteMatch("Pest Watch", Routes.PEST_WATCH, listOf("pest watch", "pest", "pests", "weevil", "spray", "insect")),
    VoiceRouteMatch("Banana Armor AI", Routes.PEST_WATCH, listOf("banana armor ai", "banana armor", "banana armour", "armor ai", "armor", "banana")),
    VoiceRouteMatch("Planter AI", Routes.REGION, listOf("planter ai", "planter", "planner ai", "plant ai", "plant", "new crop", "crop planner", "region", "dashboard")),
    VoiceRouteMatch("Sky Intel AI", Routes.CLIMATE_RISK, listOf("sky intel ai", "sky intel", "sky", "weather", "climate risk", "climate", "rain", "forecast")),
    VoiceRouteMatch("Rentrox AI", Routes.RENTING, listOf("rentrox ai", "rentrox", "rent rocks", "rent trucks", "rent", "rental", "renting", "machinery", "tractor", "equipment")),
    VoiceRouteMatch("Yexa AI", Routes.ANALYTICS, listOf("yexa ai", "yexa", "eksa", "alexa", "yes sir", "analytics", "expense", "expenses", "profit")),
    VoiceRouteMatch("Marketx AI", Routes.MARKET, listOf("marketx ai", "marketx", "market x", "market", "mandi", "prices", "price")),
    VoiceRouteMatch("B2C Produce Selling", Routes.B2C_SELLING, listOf("b2c produce selling", "b2c selling", "b2c", "b to c", "be to see", "produce selling", "produce", "sell", "selling", "direct")),
    VoiceRouteMatch("User Profile", Routes.PROFILE, listOf("user profile", "profile", "my profile", "account", "settings", "farmer profile")),
    VoiceRouteMatch("Main Hub", Routes.MAIN_HUB, listOf("back to main hub", "main hub", "central hub", "home")),
    VoiceRouteMatch("Logout", Routes.AUTH, listOf("logout", "log out", "sign out"))
)

private fun findVoiceRoute(candidates: List<String>): VoiceRouteMatch? {
    for (raw in candidates) {
        val cleaned = raw.lowercase().trim()
        if (cleaned.isBlank()) continue
        val match = ANDROID_VOICE_ROUTES.firstOrNull { item ->
            item.keys.any { k -> cleaned.contains(k) }
        }
        if (match != null) return match
    }
    return null
}

@Composable
fun MainHubScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var isListening by remember { mutableStateOf(false) }
    var pillText by remember { mutableStateOf("🎙️ Tap to Speak") }
    var rmsLevel by remember { mutableFloatStateOf(0.15f) }
    var wavePhase by remember { mutableFloatStateOf(0f) }
    var orbRotation by remember { mutableFloatStateOf(0f) }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    // Continuous smooth animation loop for orb rotation + organic voice waves
    LaunchedEffect(isListening) {
        while (true) {
            wavePhase += if (isListening) 0.14f else 0.045f
            orbRotation = (orbRotation + if (isListening) 0.45f else 0.16f) % 360f
            if (!isListening) {
                rmsLevel += (0.12f - rmsLevel) * 0.15f
            }
            delay(16L)
        }
    }

    // Auto-reset temporary status text back to Tap to Speak
    LaunchedEffect(pillText, isListening) {
        if (!isListening && pillText != "🎙️ Tap to Speak") {
            delay(2400L)
            if (!isListening) pillText = "🎙️ Tap to Speak"
        }
    }

    fun startSpeechCapture() {
        if (speechRecognizer == null) {
            isListening = true
            pillText = "🌊 Voice UI Active (No Mic Service)"
            return
        }

        isListening = true
        pillText = "🎧 Listening… (Tap to Stop)"
        rmsLevel = 0.35f

        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                pillText = "🎧 Listening… (Tap to Stop)"
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {
                val normalized = ((rmsdB + 2f) / 10f).coerceIn(0.12f, 1.0f)
                rmsLevel = rmsLevel * 0.55f + normalized * 0.45f
            }
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                isListening = false
                pillText = when (error) {
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "🎙️ Allow Mic & Retry"
                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "🔇 No speech — Tap Again"
                    else -> "🎙️ Tap Again to Speak"
                }
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                val matched = findVoiceRoute(matches)
                if (matched != null) {
                    if (matched.route == Routes.MAIN_HUB) {
                        pillText = "🏠 Already on Main Hub"
                    } else {
                        pillText = "✅ Opening ${matched.label}…"
                        scope.launch {
                            delay(450L)
                            onNavigate(matched.route)
                        }
                    }
                } else {
                    val heard = matches.firstOrNull()?.take(16).orEmpty()
                    pillText = if (heard.isNotBlank()) "❓ Try \"$heard\" again" else "🔇 Not heard — Tap Again"
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                if (!partial.isNullOrBlank()) {
                    pillText = "🎙️ \"$partial...\""
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 4)
        }
        try {
            speechRecognizer.startListening(intent)
        } catch (_: Exception) {
            isListening = false
            pillText = "🎙️ Voice unavailable here"
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startSpeechCapture()
        } else {
            pillText = "🎙️ Allow Mic Permission"
        }
    }

    fun toggleVoiceHub() {
        if (isListening) {
            isListening = false
            try { speechRecognizer?.stopListening() } catch (_: Exception) {}
            pillText = "🎙️ Tap to Speak"
            return
        }
        val hasAudioPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasAudioPermission) {
            startSpeechCapture()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "voiceHubPulse")
    val sonarProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sonar"
    )
    val micDotAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "micBlink"
    )

    com.example.microsunmanagement.ui.components.AppNavigationDrawer(
        drawerState = drawerState,
        currentRoute = Routes.MAIN_HUB,
        onNavigate = onNavigate
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Full-screen Banana Plantation Farm background image
            Image(
                painter = painterResource(id = R.drawable.bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar Controls: Hamburger Menu Button (Left) + Logout Button (Right)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { scope.launch { drawerState.open() } },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.45f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Open Drawer Menu",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFDC2626).copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                        modifier = Modifier.clickable { onNavigate(Routes.AUTH) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = "Logout",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Logout",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                // Top-Center Hero Title directly below top bar
                Column(
                    modifier = Modifier.padding(top = 6.dp, start = 12.dp, end = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Farmer Central Hub",
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        letterSpacing = 0.4.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Select a module from the menu to manage your crop",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Centered Voice Hub Orb + Standalone Mic Pill Below
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(320.dp)
                    ) {
                        // Outer Reactive Wave Canvas + Orbit Ring + Sonar Ripples
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val orbRadius = (size.minDimension * 0.78f) / 2f
                            val energy = if (isListening) {
                                max(rmsLevel, 0.35f + 0.18f * sin(wavePhase * 2f))
                            } else {
                                0.12f
                            }

                            // Sonar pulse rings when listening
                            if (isListening) {
                                listOf(0f, 0.33f, 0.66f).forEach { phaseOffset ->
                                    val p = (sonarProgress + phaseOffset) % 1f
                                    drawCircle(
                                        color = Color(0xFF34D399).copy(alpha = (1f - p) * 0.65f),
                                        radius = orbRadius + p * (size.minDimension * 0.14f),
                                        center = center,
                                        style = Stroke(width = 2.dp.toPx())
                                    )
                                }
                            }

                            // Dashed rotating orbital border
                            val orbitRadius = orbRadius + 10.dp.toPx()
                            drawCircle(
                                color = if (isListening) Color(0xFF38BDF8).copy(alpha = 0.85f) else Color(0xFF4ADE80).copy(alpha = 0.45f),
                                radius = orbitRadius,
                                center = center,
                                style = Stroke(
                                    width = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), phase = wavePhase * 18f)
                                )
                            )

                            // Layered harmonic waveforms around perimeter
                            val waveSpecs = if (isListening) {
                                listOf(
                                    Triple(18.dp.toPx() * energy + 4.dp.toPx(), 5, Color(0xFF38BDF8).copy(alpha = 0.85f)),
                                    Triple(13.dp.toPx() * energy + 3.dp.toPx(), 7, Color(0xFF4ADE80).copy(alpha = 0.88f)),
                                    Triple(9.dp.toPx() * energy + 2.dp.toPx(), 11, Color(0xFFFACC15).copy(alpha = 0.70f))
                                )
                            } else {
                                listOf(
                                    Triple(4.dp.toPx(), 4, Color(0xFF4ADE80).copy(alpha = 0.42f)),
                                    Triple(2.5.dp.toPx(), 6, Color(0xFF38BDF8).copy(alpha = 0.28f))
                                )
                            }

                            waveSpecs.forEachIndexed { idx, (amp, freq, color) ->
                                val speed = if (idx % 2 == 0) 1.4f else -1.8f
                                val path = Path()
                                val steps = 120
                                for (i in 0..steps) {
                                    val angle = (i.toFloat() / steps) * (2f * PI.toFloat())
                                    val ripple = sin(angle * freq + wavePhase * speed + idx) * 0.65f +
                                        cos(angle * (freq + 3) - wavePhase * (speed * 1.3f)) * 0.35f
                                    val r = orbRadius + 4.dp.toPx() + ripple * amp
                                    val x = center.x + cos(angle) * r
                                    val y = center.y + sin(angle) * r
                                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                path.close()
                                drawPath(
                                    path = path,
                                    color = color,
                                    style = Stroke(width = if (isListening) 2.5.dp.toPx() else 1.5.dp.toPx())
                                )
                            }

                            // 48 radial equalizer ticks when listening
                            if (isListening) {
                                val bars = 48
                                for (b in 0 until bars) {
                                    val angle = (b.toFloat() / bars) * (2f * PI.toFloat()) + wavePhase * 0.2f
                                    val sample = 0.4f + 0.55f * ((sin(wavePhase * 3f + b * 0.7f) + 1f) * 0.5f)
                                    val barLen = 5.dp.toPx() + sample * (14.dp.toPx() * energy + 6.dp.toPx())
                                    val r1 = orbRadius + 10.dp.toPx()
                                    val r2 = r1 + barLen
                                    drawLine(
                                        color = if (b % 2 == 0) Color(0xFF4ADE80).copy(alpha = 0.9f) else Color(0xFF38BDF8).copy(alpha = 0.9f),
                                        start = Offset(center.x + cos(angle) * r1, center.y + sin(angle) * r1),
                                        end = Offset(center.x + cos(angle) * r2, center.y + sin(angle) * r2),
                                        strokeWidth = 2.4.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }

                        // Circular Cropped & Rotating 3D Hub Diorama Image
                        Box(
                            modifier = Modifier
                                .fillMaxSize(0.78f)
                                .clip(CircleShape)
                                .border(
                                    width = if (isListening) 3.dp else 2.5.dp,
                                    color = if (isListening) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.65f),
                                    shape = CircleShape
                                )
                                .clickable { toggleVoiceHub() }
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.voice_hub_orb),
                                contentDescription = "MICROSUN Voice Command Hub",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = 1.13f
                                        scaleY = 1.13f
                                        rotationZ = orbRotation
                                    }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Standalone Voice Trigger Pill cleanly BELOW the Orb & Waves
                    val pillBg = if (isListening) {
                        Brush.horizontalGradient(listOf(Color(0xFF0284C7), Color(0xFF16A34A)))
                    } else {
                        Brush.horizontalGradient(listOf(Color(0xE60A1C10), Color(0xE60A1C10)))
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(
                            width = 1.5.dp,
                            color = if (isListening) Color(0xFF7DD3FC) else Color.White.copy(alpha = 0.6f)
                        ),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(pillBg, CircleShape)
                            .clickable { toggleVoiceHub() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isListening) Color(0xFFF87171).copy(alpha = micDotAlpha)
                                        else Color(0xFF4ADE80)
                                    )
                            )
                            Text(
                                text = pillText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
