package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.ui.components.TvFocusableCard
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.HaramainEmerald
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyAccentDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.util.StreamKind
import com.example.util.UrlValidator

@Composable
fun MediaPlayerScreen(
    title: String,
    subtitle: String,
    url: String,
    isHaramain: Boolean,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val streamKind = remember(url) { UrlValidator.classifyStream(url) }
    val externalUrl = remember(url) { UrlValidator.normalizeExternalPlayUrl(url) }

    var reloadTrigger by remember { mutableIntStateOf(0) }
    var playWhenReady by remember(url, reloadTrigger) { mutableStateOf(true) }
    var isBuffering by remember(streamKind, url, reloadTrigger) {
        mutableStateOf(streamKind == StreamKind.HLS_OR_MEDIA)
    }
    var playerError by remember(url, reloadTrigger) { mutableStateOf<String?>(null) }

    val closeFocusRequester = remember { FocusRequester() }
    LaunchedEffect(streamKind) {
        if (streamKind == StreamKind.HLS_OR_MEDIA) {
            runCatching { closeFocusRequester.requestFocus() }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepSpaceBg)
    ) {
        when (streamKind) {
            StreamKind.HLS_OR_MEDIA -> {
                ExoVideoSurface(
                    streamUrl = url,
                    reloadTrigger = reloadTrigger,
                    playWhenReady = playWhenReady,
                    onBufferingChange = { isBuffering = it },
                    onError = { playerError = it },
                    onPlayWhenReadyChange = { playWhenReady = it }
                )
            }

            StreamKind.YOUTUBE_EMBED,
            StreamKind.WEB_PORTAL -> {
                TvExternalPortalPlayer(
                    title = title,
                    subtitle = subtitle,
                    externalUrl = externalUrl,
                    streamKind = streamKind,
                    isHaramain = isHaramain,
                    onClose = onClose
                )
            }
        }

        // Top overlay header with D-pad accessible controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xDD000000), Color.Transparent)
                    )
                )
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (isHaramain) HaramainEmerald else TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (streamKind == StreamKind.HLS_OR_MEDIA) {
                    TvFocusableCard(
                        onClick = { playWhenReady = !playWhenReady },
                        containerColor = CardSurface,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.testTag("btn_play_pause")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (playWhenReady) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playWhenReady) "Jeda" else "Putar",
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (playWhenReady) "Jeda" else "Putar",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                    }

                    TvFocusableCard(
                        onClick = {
                            playerError = null
                            isBuffering = true
                            reloadTrigger++
                        },
                        containerColor = CardSurface,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.testTag("btn_reload_player")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Muat Ulang",
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Muat Ulang",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                    }
                }

                TvFocusableCard(
                    onClick = onClose,
                    containerColor = CardSurface,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .focusRequester(closeFocusRequester)
                        .testTag("btn_close_player")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.close_player),
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.close_player),
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        if (streamKind == StreamKind.HLS_OR_MEDIA && isBuffering && playerError == null) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = SkyAccent)
                Text(
                    text = "Memuat siaran...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
            }
        }

        if (playerError != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(DeepSpaceBg.copy(alpha = 0.92f), RoundedCornerShape(16.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Siaran tidak dapat diputar langsung",
                    style = MaterialTheme.typography.titleLarge,
                    color = ErrorRed
                )
                Text(
                    text = playerError.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvFocusableCard(
                        onClick = {
                            playerError = null
                            isBuffering = true
                            reloadTrigger++
                        },
                        containerColor = SkyAccent,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Coba Lagi",
                            style = MaterialTheme.typography.labelLarge,
                            color = SkyAccentDark,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                    TvFocusableCard(
                        onClick = { launchExternalUrl(context, externalUrl) },
                        containerColor = CardSurface,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Buka di Browser",
                                tint = TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Buka di Browser",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TvExternalPortalPlayer(
    title: String,
    subtitle: String,
    externalUrl: String,
    streamKind: StreamKind,
    isHaramain: Boolean,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val launchFocusRequester = remember { FocusRequester() }

    val matchedApp = remember(externalUrl) {
        detectMatchingTvApp(context.packageManager, externalUrl)
    }

    LaunchedEffect(Unit) {
        runCatching { launchFocusRequester.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        if (isHaramain) Color(0xFF064E3B) else Color(0xFF1E293B),
                        DeepSpaceBg
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .background(CardSurfaceElevated.copy(alpha = 0.94f), RoundedCornerShape(22.dp))
                .border(
                    width = 1.dp,
                    color = if (isHaramain) HaramainEmerald.copy(alpha = 0.5f) else Color(0x33FFFFFF),
                    shape = RoundedCornerShape(22.dp)
                )
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(
                        color = (if (isHaramain) HaramainEmerald else SkyAccent).copy(alpha = 0.18f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (isHaramain) HaramainEmerald else SkyAccent,
                        shape = RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LiveTv,
                    contentDescription = title,
                    tint = if (isHaramain) HaramainEmerald else SkyAccent,
                    modifier = Modifier.size(32.dp)
                )
            }

            Text(
                text = if (streamKind == StreamKind.YOUTUBE_EMBED) "SIARAN YOUTUBE LIVE" else "PORTAL STREAMING TV",
                style = MaterialTheme.typography.labelMedium,
                color = if (isHaramain) HaramainEmerald else SkyAccent
            )

            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted
            )

            Text(
                text = externalUrl,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                color = SkyAccent,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x22000000), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )

            Text(
                text = "Saluran web/YouTube dibuka melalui aplikasi TV terpasang atau browser eksternal agar bebas gangguan renderer. Stream langsung (.m3u8/.mp4) diputar penuh di pemutar internal.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TvFocusableCard(
                    onClick = {
                        launchExternalUrl(
                            context = context,
                            url = externalUrl,
                            preferredPackage = matchedApp?.first
                        )
                    },
                    containerColor = if (isHaramain) HaramainEmerald else SkyAccent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .focusRequester(launchFocusRequester)
                        .testTag("btn_open_external_stream")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Putar Siaran",
                            tint = if (isHaramain) Color.White else SkyAccentDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (matchedApp != null) "Buka di ${matchedApp.second}" else "Buka di Browser TV",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isHaramain) Color.White else SkyAccentDark
                        )
                    }
                }

                TvFocusableCard(
                    onClick = {
                        clipboard.setText(AnnotatedString(externalUrl))
                        Toast.makeText(context, "URL siaran disalin", Toast.LENGTH_SHORT).show()
                    },
                    containerColor = CardSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("btn_copy_stream_url")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Salin URL",
                            tint = TextPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "Salin URL",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }

                TvFocusableCard(
                    onClick = onClose,
                    containerColor = CardSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("btn_portal_back")
                ) {
                    Text(
                        text = "Kembali",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

private fun detectMatchingTvApp(pm: PackageManager, url: String): Pair<String, String>? {
    val lower = url.lowercase()
    val candidates = when {
        lower.contains("youtube.com") || lower.contains("youtu.be") -> listOf(
            "com.google.android.youtube.tv" to "YouTube TV",
            "com.google.android.youtube" to "YouTube"
        )
        lower.contains("vidio.com") -> listOf(
            "com.vidio.android.tv" to "Vidio TV",
            "com.vidio.android" to "Vidio"
        )
        lower.contains("rctiplus.com") -> listOf(
            "com.fta.rctitv" to "RCTI+"
        )
        lower.contains("netflix.com") -> listOf(
            "com.netflix.ninja" to "Netflix TV",
            "com.netflix.mediaclient" to "Netflix"
        )
        else -> emptyList()
    }
    return candidates.firstOrNull { (pkg, _) ->
        val checkIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).setPackage(pkg)
        runCatching { checkIntent.resolveActivity(pm) != null }.getOrDefault(false)
    }
}

private fun launchExternalUrl(
    context: android.content.Context,
    url: String,
    preferredPackage: String? = null
) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (preferredPackage != null) {
                setPackage(preferredPackage)
            }
        }
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        if (preferredPackage != null) {
            launchExternalUrl(context, url, preferredPackage = null)
        } else {
            Toast.makeText(
                context,
                "Browser atau aplikasi pemutar tidak tersedia di perangkat ini",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun ExoVideoSurface(
    streamUrl: String,
    reloadTrigger: Int,
    playWhenReady: Boolean,
    onBufferingChange: (Boolean) -> Unit,
    onError: (String?) -> Unit,
    onPlayWhenReadyChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val exoPlayer = remember(streamUrl, reloadTrigger) {
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(15_000)
            .setUserAgent("ProjectivyTV/1.0 (Android; Media3)")

        val isHls = streamUrl.contains(".m3u8", ignoreCase = true)
        val mediaSourceFactory = if (isHls) {
            HlsMediaSource.Factory(httpDataSourceFactory)
                .setAllowChunklessPreparation(false)
                .setTimestampAdjusterInitializationTimeoutMs(30_000L)
        } else {
            DefaultMediaSourceFactory(httpDataSourceFactory)
        }

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                15_000, // minBufferMs
                50_000, // maxBufferMs
                2_500,  // bufferForPlaybackMs
                5_000   // bufferForPlaybackAfterRebufferMs
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val renderersFactory = DefaultRenderersFactory(context)
            .setEnableDecoderFallback(true)

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        val mediaItemBuilder = MediaItem.Builder()
            .setUri(streamUrl)
        if (isHls) {
            mediaItemBuilder
                .setMimeType(MimeTypes.APPLICATION_M3U8)
                .setLiveConfiguration(
                    MediaItem.LiveConfiguration.Builder()
                        .setTargetOffsetMs(8_000L)
                        .setMinPlaybackSpeed(1.0f)
                        .setMaxPlaybackSpeed(1.0f)
                        .build()
                )
        }

        ExoPlayer.Builder(context, renderersFactory)
            .setMediaSourceFactory(mediaSourceFactory)
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, true)
            .build()
            .apply {
                setMediaItem(mediaItemBuilder.build())
                this.playWhenReady = true
                prepare()
            }
    }

    LaunchedEffect(exoPlayer, playWhenReady) {
        if (exoPlayer.playWhenReady != playWhenReady) {
            if (playWhenReady && exoPlayer.isCurrentMediaItemLive) {
                // Re-align live HLS playback to the live edge on resume so stale segments
                // do not trigger audio timestamp discontinuities.
                exoPlayer.seekToDefaultPosition()
            }
            exoPlayer.playWhenReady = playWhenReady
        }
    }

    DisposableEffect(exoPlayer) {
        var recoveryAttempts = 0
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                onBufferingChange(playbackState == Player.STATE_BUFFERING)
                if (playbackState == Player.STATE_READY) {
                    recoveryAttempts = 0
                    onError(null)
                }
            }

            override fun onPlayWhenReadyChanged(newPlayWhenReady: Boolean, reason: Int) {
                onPlayWhenReadyChange(newPlayWhenReady)
            }

            override fun onPlayerError(error: PlaybackException) {
                if (isRecoverableLiveOrAudioError(error) && recoveryAttempts < 2) {
                    recoveryAttempts++
                    onBufferingChange(true)
                    onError(null)
                    if (exoPlayer.isCurrentMediaItemLive) {
                        exoPlayer.seekToDefaultPosition()
                    }
                    exoPlayer.prepare()
                    exoPlayer.playWhenReady = true
                } else {
                    onBufferingChange(false)
                    onError(error.localizedMessage ?: "Gagal terhubung ke stream HLS")
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            (LayoutInflater.from(ctx).inflate(R.layout.tv_player_view, null, false) as PlayerView).apply {
                player = exoPlayer
                keepScreenOn = true
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        update = { playerView ->
            playerView.player = exoPlayer
        },
        modifier = Modifier.fillMaxSize()
    )
}

@OptIn(UnstableApi::class)
private fun isRecoverableLiveOrAudioError(error: PlaybackException): Boolean {
    if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW ||
        error.errorCode == PlaybackException.ERROR_CODE_AUDIO_TRACK_WRITE_FAILED ||
        error.errorCode == PlaybackException.ERROR_CODE_AUDIO_TRACK_INIT_FAILED ||
        error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ||
        error.errorCode == PlaybackException.ERROR_CODE_IO_UNSPECIFIED
    ) {
        return true
    }
    var cause: Throwable? = error.cause
    while (cause != null) {
        if (cause is AudioSink.UnexpectedDiscontinuityException ||
            cause is AudioSink.WriteException ||
            cause is AudioSink.InitializationException
        ) {
            return true
        }
        cause = cause.cause
    }
    return false
}
