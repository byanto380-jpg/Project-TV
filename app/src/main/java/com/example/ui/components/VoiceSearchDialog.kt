package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.model.FootballMatch
import com.example.data.model.PlayStoreCatalogItem
import com.example.data.model.StreamingApp
import com.example.data.model.TvChannel
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.HaramainEmerald
import com.example.ui.theme.HijriGold
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.PrayerActiveGreen
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyAccentDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.util.LauncherSearchUtil
import com.example.util.VoiceShortcutType
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceSearchDialog(
    initialQuery: String,
    apps: List<StreamingApp>,
    channels: List<TvChannel>,
    matches: List<FootballMatch>,
    playStoreCatalog: List<PlayStoreCatalogItem>,
    onApplyVoiceQuery: (String) -> Unit,
    onLaunchApp: (StreamingApp) -> Unit,
    onOpenChannel: (TvChannel) -> Unit,
    onOpenMatch: (FootballMatch) -> Unit,
    onOpenPlayStoreItem: (PlayStoreCatalogItem) -> Unit,
    onTriggerShortcut: (VoiceShortcutType) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val micFocusRequester = remember { FocusRequester() }

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedExplicitly by remember { mutableStateOf(false) }

    var draftQuery by remember { mutableStateOf(initialQuery) }
    var partialText by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var normalizedRms by remember { mutableFloatStateOf(0f) }
    var voiceStatusMessage by remember {
        mutableStateOf("Ketuk tombol mikrofon atau ucapkan nama aplikasi & channel TV")
    }
    var isErrorState by remember { mutableStateOf(false) }

    val recognizerAvailable = remember(context) {
        SpeechRecognizer.isRecognitionAvailable(context)
    }

    val speechRecognizer = remember(context, recognizerAvailable) {
        if (recognizerAvailable) {
            runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        } else {
            null
        }
    }

    fun buildRecognizerIntent(): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "id-ID")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Ucapkan nama aplikasi, channel TV, atau laga...")
        }
    }

    val systemVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotEmpty()) {
                draftQuery = spoken
                partialText = ""
                isErrorState = false
                voiceStatusMessage = "Terekam: \"$spoken\""
                onApplyVoiceQuery(spoken)
            }
        }
    }

    fun startSpeechListening() {
        if (!hasAudioPermission) {
            voiceStatusMessage = "Izin mikrofon diperlukan untuk menangkap suara Anda."
            isErrorState = true
            return
        }
        val recognizer = speechRecognizer
        if (recognizer == null) {
            runCatching {
                systemVoiceLauncher.launch(buildRecognizerIntent())
            }.onFailure {
                isErrorState = true
                voiceStatusMessage = "Layanan pengenal suara tidak tersedia di perangkat ini. Gunakan kotak ketik di bawah."
            }
            return
        }
        runCatching {
            recognizer.cancel()
            recognizer.startListening(buildRecognizerIntent())
            isListening = true
            isErrorState = false
            partialText = ""
            voiceStatusMessage = "Mendengarkan suara Anda..."
        }.onFailure { err ->
            isListening = false
            isErrorState = true
            voiceStatusMessage = err.localizedMessage ?: "Gagal mengaktifkan mikrofon."
        }
    }

    fun stopSpeechListening() {
        runCatching { speechRecognizer?.stopListening() }
        isListening = false
        normalizedRms = 0f
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        permissionDeniedExplicitly = !granted
        if (granted) {
            isErrorState = false
            startSpeechListening()
        } else {
            isErrorState = true
            voiceStatusMessage = "Izin mikrofon ditolak. Anda dapat mengizinkan ulang atau mengetik pencarian."
        }
    }

    DisposableEffect(speechRecognizer) {
        val listener = object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
                isErrorState = false
                voiceStatusMessage = "Silakan bicara sekarang..."
            }

            override fun onBeginningOfSpeech() {
                isListening = true
                voiceStatusMessage = "Mendeteksi suara..."
            }

            override fun onRmsChanged(rmsdB: Float) {
                val mapped = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                normalizedRms = mapped
            }

            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() {
                isListening = false
                normalizedRms = 0f
                voiceStatusMessage = "Memproses ucapan..."
            }

            override fun onError(error: Int) {
                isListening = false
                normalizedRms = 0f
                isErrorState = true
                voiceStatusMessage = mapSpeechErrorMessage(error)
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                normalizedRms = 0f
                val matchesList = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val best = matchesList?.firstOrNull()?.trim().orEmpty()
                if (best.isNotEmpty()) {
                    draftQuery = best
                    partialText = ""
                    isErrorState = false
                    voiceStatusMessage = "Hasil suara: \"$best\""
                    onApplyVoiceQuery(best)
                } else {
                    isErrorState = true
                    voiceStatusMessage = "Suara belum terdengar jelas. Coba ucapkan lagi."
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (partial.isNotEmpty()) {
                    partialText = partial
                    draftQuery = partial
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        }

        speechRecognizer?.setRecognitionListener(listener)

        onDispose {
            runCatching {
                speechRecognizer?.cancel()
                speechRecognizer?.destroy()
            }
        }
    }

    LaunchedEffect(Unit) {
        runCatching { micFocusRequester.requestFocus() }
        if (hasAudioPermission) {
            if (speechRecognizer != null) {
                startSpeechListening()
            }
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val activePreviewQuery = partialText.ifBlank { draftQuery }
    val instantResults = remember(activePreviewQuery, apps, channels, matches, playStoreCatalog) {
        LauncherSearchUtil.search(
            query = activePreviewQuery,
            apps = apps,
            channels = channels,
            matches = matches,
            playStoreCatalog = playStoreCatalog
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(onBack = onDismiss)

        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 820.dp)
                .heightIn(max = 660.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xF80F172A), Color(0xF8060B16))
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .border(1.5.dp, SkyAccent.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                .padding(22.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(SkyAccent.copy(alpha = 0.18f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = SkyAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Pencarian Suara Smart TV",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Ucapkan nama aplikasi, siaran TV, Haramain, atau laga bola",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }

                TvFocusableCard(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    containerColor = CardSurfaceElevated,
                    modifier = Modifier.testTag("btn_close_voice_dialog")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup",
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Tutup",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            }

            // Voice capture stage
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSurface.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                    .border(
                        width = 1.dp,
                        color = if (isListening) SkyAccent.copy(alpha = 0.65f) else Color(0x28FFFFFF),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                VoiceMicOrbButton(
                    isListening = isListening,
                    hasPermission = hasAudioPermission,
                    rmsLevel = normalizedRms,
                    focusRequester = micFocusRequester,
                    onClick = {
                        when {
                            !hasAudioPermission -> permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            isListening -> stopSpeechListening()
                            else -> startSpeechListening()
                        }
                    }
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .background(
                                    color = when {
                                        isListening -> LiveCoral
                                        hasAudioPermission -> PrayerActiveGreen
                                        else -> HijriGold
                                    },
                                    shape = CircleShape
                                )
                        )
                        Text(
                            text = when {
                                isListening -> "MIKROFON AKTIF"
                                !hasAudioPermission -> "IZIN MIKROFON DIBUTUHKAN"
                                isErrorState -> "SIAP DICOBA ULANG"
                                else -> "SIAP MENDENGARKAN"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isListening) LiveCoral else SkyAccent
                        )
                    }

                    Text(
                        text = if (partialText.isNotBlank()) "\"$partialText\"" else voiceStatusMessage,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (partialText.isNotBlank()) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isErrorState && partialText.isBlank()) HijriGold else TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("voice_status_text")
                    )

                    AudioWaveformBars(isListening = isListening, rmsLevel = normalizedRms)

                    if (!hasAudioPermission && permissionDeniedExplicitly) {
                        TvFocusableCard(
                            onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                            containerColor = SkyAccent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("btn_grant_mic_permission")
                        ) {
                            Text(
                                text = "Izinkan Akses Mikrofon",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = SkyAccentDark,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Editable Voice / Text Search Field
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = draftQuery,
                    onValueChange = { draftQuery = it },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = SkyAccent
                        )
                    },
                    placeholder = {
                        Text(
                            text = "Contoh: \"Buka YouTube\", \"TVRI\", \"Masjidil Haram\"…",
                            color = TextMuted
                        )
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            onApplyVoiceQuery(draftQuery)
                            onDismiss()
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = SkyAccent,
                        unfocusedBorderColor = Color(0x44FFFFFF),
                        focusedContainerColor = CardSurface,
                        unfocusedContainerColor = CardSurface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_voice_search")
                )

                TvFocusableCard(
                    onClick = {
                        onApplyVoiceQuery(draftQuery)
                        onDismiss()
                    },
                    containerColor = SkyAccent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("btn_apply_voice_search")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Terapkan Pencarian",
                            tint = SkyAccentDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Cari",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = SkyAccentDark
                        )
                    }
                }
            }

            // Instant Preview Matches while speaking/typing
            if (activePreviewQuery.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (instantResults.isEmpty) {
                            "Tidak ada item lokal yang cocok untuk \"${instantResults.normalizedQuery}\""
                        } else {
                            "HASIL CEPAT (${instantResults.totalCount} DITEMUKAN)"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (instantResults.isEmpty) HijriGold else SkyAccent
                    )

                    if (!instantResults.isEmpty) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            instantResults.shortcutActions.take(2).forEach { shortcut ->
                                QuickVoiceMatchChip(
                                    label = shortcut.title,
                                    tag = "AKSI",
                                    accent = SkyAccent,
                                    icon = Icons.Rounded.Search,
                                    onClick = {
                                        onDismiss()
                                        onTriggerShortcut(shortcut)
                                    }
                                )
                            }
                            instantResults.apps.take(4).forEach { app ->
                                QuickVoiceMatchChip(
                                    label = app.name,
                                    tag = "APP",
                                    accent = HaramainEmerald,
                                    icon = Icons.Rounded.Apps,
                                    onClick = {
                                        onApplyVoiceQuery(draftQuery)
                                        onDismiss()
                                        onLaunchApp(app)
                                    }
                                )
                            }
                            instantResults.channels.take(4).forEach { channel ->
                                QuickVoiceMatchChip(
                                    label = channel.name,
                                    tag = "TV",
                                    accent = SkyAccent,
                                    icon = Icons.Rounded.LiveTv,
                                    onClick = {
                                        onApplyVoiceQuery(draftQuery)
                                        onDismiss()
                                        onOpenChannel(channel)
                                    }
                                )
                            }
                            instantResults.matches.take(3).forEach { match ->
                                QuickVoiceMatchChip(
                                    label = match.teams,
                                    tag = if (match.isLive) "LIVE" else "BOLA",
                                    accent = LiveCoral,
                                    icon = Icons.Rounded.SportsSoccer,
                                    onClick = {
                                        onApplyVoiceQuery(draftQuery)
                                        onDismiss()
                                        onOpenMatch(match)
                                    }
                                )
                            }
                            instantResults.playStoreItems.take(3).forEach { storeItem ->
                                QuickVoiceMatchChip(
                                    label = storeItem.name,
                                    tag = "STORE",
                                    accent = HijriGold,
                                    icon = Icons.Rounded.Shop,
                                    onClick = {
                                        onApplyVoiceQuery(draftQuery)
                                        onDismiss()
                                        onOpenPlayStoreItem(storeItem)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Quick voice command suggestions
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CONTOH PERINTAH SUARA CEPAT",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextMuted
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val examples = listOf(
                        "Buka YouTube",
                        "Putar TVRI",
                        "Masjidil Haram",
                        "Netflix",
                        "Sepak Bola",
                        "Play Store"
                    )
                    examples.forEach { sample ->
                        TvFocusableCard(
                            onClick = {
                                draftQuery = sample
                                onApplyVoiceQuery(sample)
                                onDismiss()
                            },
                            containerColor = CardSurfaceElevated,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "\"$sample\"",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceMicOrbButton(
    isListening: Boolean,
    hasPermission: Boolean,
    rmsLevel: Float,
    focusRequester: FocusRequester,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "micPulse")
    val idlePulse by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val animatedRms by animateFloatAsState(
        targetValue = if (isListening) 1f + (rmsLevel * 0.24f) else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "rmsScale"
    )

    val ringScale = if (isListening) maxOf(idlePulse, animatedRms) else 1f

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(92.dp)
    ) {
        if (isListening) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .scale(ringScale)
                    .background(
                        color = LiveCoral.copy(alpha = 0.22f),
                        shape = CircleShape
                    )
                    .border(1.5.dp, LiveCoral.copy(alpha = 0.6f), CircleShape)
            )
        }

        TvFocusableCard(
            onClick = onClick,
            shape = CircleShape,
            containerColor = when {
                isListening -> LiveCoral
                hasPermission -> SkyAccent
                else -> HijriGold
            },
            modifier = Modifier
                .size(68.dp)
                .focusRequester(focusRequester)
                .testTag("btn_voice_mic_toggle")
        ) {
            Box(
                modifier = Modifier.size(68.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        isListening -> Icons.Rounded.Stop
                        hasPermission -> Icons.Rounded.Mic
                        else -> Icons.Rounded.MicOff
                    },
                    contentDescription = if (isListening) "Hentikan Rekam Suara" else "Mulai Rekam Suara",
                    tint = if (isListening) Color.White else SkyAccentDark,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
private fun AudioWaveformBars(
    isListening: Boolean,
    rmsLevel: Float
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveAnim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wavePhase"
    )

    Row(
        modifier = Modifier.height(22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        val weights = listOf(0.45f, 0.8f, 1.0f, 0.7f, 0.95f, 0.6f, 0.4f)
        weights.forEachIndexed { idx, base ->
            val targetFactor = if (isListening) {
                val waveOffset = abs(((phase + idx * 0.17f) % 1f) - 0.5f) * 2f
                (0.25f + (rmsLevel * 0.65f + waveOffset * 0.35f) * base).coerceIn(0.2f, 1f)
            } else {
                0.22f
            }
            val barHeight by animateFloatAsState(
                targetValue = 20f * targetFactor,
                animationSpec = tween(110),
                label = "bar_$idx"
            )
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(barHeight.dp)
                    .background(
                        color = if (isListening) SkyAccent else TextMuted.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(999.dp)
                    )
            )
        }
    }
}

@Composable
private fun QuickVoiceMatchChip(
    label: String,
    tag: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    TvFocusableCard(
        onClick = onClick,
        containerColor = CardSurfaceElevated,
        unfocusedBorderColor = accent.copy(alpha = 0.4f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun mapSpeechErrorMessage(error: Int): String {
    return when (error) {
        SpeechRecognizer.ERROR_AUDIO -> "Gagal merekam audio dari mikrofon."
        SpeechRecognizer.ERROR_CLIENT -> "Sesi mikrofon dihentikan."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Izin mikrofon belum diberikan."
        SpeechRecognizer.ERROR_NETWORK,
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Koneksi pengenalan suara bermasalah. Coba lagi atau ketik manual."
        SpeechRecognizer.ERROR_NO_MATCH -> "Ucapan tidak dikenali. Coba ucapkan lebih jelas."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Layanan suara sedang sibuk. Ketuk mikrofon lagi."
        SpeechRecognizer.ERROR_SERVER -> "Server pengenal suara gagal merespons."
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Tidak ada suara terdeteksi. Ketuk mikrofon untuk mencoba lagi."
        else -> "Pengenalan suara terhenti (kode $error). Ketuk mikrofon atau ketik pencarian."
    }
}
