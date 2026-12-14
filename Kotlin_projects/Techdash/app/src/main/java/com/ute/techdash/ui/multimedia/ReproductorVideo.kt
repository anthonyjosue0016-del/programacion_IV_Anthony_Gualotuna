package com.ute.techdash.ui.multimedia

import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.ui.PlayerView
import com.ute.techdash.R

@OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun ReproductorVideo(
    uri:      Uri,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var reintentos by remember(uri) { mutableIntStateOf(0) }
    var estadoError by remember(uri, reintentos) { mutableStateOf<String?>(null) }

    val renderersFactory = remember(context) {
        DefaultRenderersFactory(context)
            .setEnableDecoderFallback(true)
            .setMediaCodecSelector { mime, seguro, tunel ->
                val codecs = MediaCodecSelector.DEFAULT.getDecoderInfos(mime, seguro, tunel)
                // Goldfish puede iniciar correctamente y fallar al recibir los datos AVC.
                // Mantenerlo como última opción si el emulador ofrece otro decodificador.
                if (mime == MimeTypes.VIDEO_H264) {
                    codecs.sortedBy { it.name == "c2.goldfish.h264.decoder" }
                } else codecs
            }
    }

    val reproductor = remember(context, lifecycle, uri, reintentos) {
        val atributosAudio = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .setUsage(C.USAGE_MEDIA)
            .build()

        ExoPlayer.Builder(context, renderersFactory)
            .setAudioAttributes(atributosAudio, true)
            .setHandleAudioBecomingNoisy(true)
            .build()
    }

    DisposableEffect(reproductor) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                Log.e("ReproductorVideo", error.errorCodeName, error)
                estadoError = when (error.errorCode) {
                    PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND -> "Archivo no encontrado"
                    PlaybackException.ERROR_CODE_IO_NO_PERMISSION -> "Sin permiso para leer el archivo"
                    PlaybackException.ERROR_CODE_DECODER_INIT_FAILED -> "No se pudo iniciar el decodificador"
                    PlaybackException.ERROR_CODE_DECODING_FAILED -> "No se pudo decodificar el video"
                    else -> "Error al cargar el video: ${error.localizedMessage ?: "Formato no compatible"}"
                }
            }
        }
        var reanudar = true
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    reanudar = reproductor.playWhenReady
                    reproductor.pause()
                }
                Lifecycle.Event.ON_RESUME -> if (reanudar) reproductor.play()
                else -> {}
            }
        }
        reproductor.addListener(listener)
        reproductor.setMediaItem(MediaItem.fromUri(uri))
        reproductor.prepare()
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            reproductor.removeListener(listener)
            reproductor.release()
        }
    }

    Box(modifier = modifier.background(Color.Black)) {
        if (estadoError != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.ErrorOutline,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = estadoError!!,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = { reintentos++ }) {
                    Icon(Icons.Default.Refresh, null)
                    Spacer(Modifier.width(4.dp))
                    Text("Reintentar")
                }
            }
        } else {
            // PlayerView inflada con app:surface_type="texture_view" para compatibilidad en Compose y Emulador
            AndroidView(
                factory = { ctx ->
                    LayoutInflater.from(ctx).inflate(R.layout.item_player_view, null) as PlayerView
                },
                update = { it.player = reproductor },
                onRelease = { it.player = null },
                modifier = Modifier.fillMaxSize()
            )

            // Controles personalizados
            key(reproductor) { ControlesVideo(reproductor = reproductor) }
        }
    }
}

@Composable
fun ControlesVideo(reproductor: Player) {
    var reproduciendo by remember { mutableStateOf(reproductor.isPlaying) }
    var posicion      by remember { mutableLongStateOf(0L) }
    var duracion      by remember { mutableLongStateOf(0L) }
    var buffering     by remember { mutableStateOf(false) }

    // Listener de eventos del reproductor
    DisposableEffect(reproductor) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                buffering = state == Player.STATE_BUFFERING
                if (state == Player.STATE_READY || state == Player.STATE_ENDED) {
                    if (reproductor.duration != C.TIME_UNSET && reproductor.duration > 0) {
                        duracion = reproductor.duration
                    }
                }
            }
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                reproduciendo = isPlaying
            }
        }
        reproductor.addListener(listener)
        onDispose { reproductor.removeListener(listener) }
    }

    // Actualizar progreso periódicamente
    LaunchedEffect(reproductor) {
        while (true) {
            reproduciendo = reproductor.isPlaying
            buffering     = reproductor.playbackState == Player.STATE_BUFFERING
            if (reproductor.duration != C.TIME_UNSET && reproductor.duration > 0) {
                duracion = reproductor.duration
            }
            posicion = reproductor.currentPosition
            kotlinx.coroutines.delay(500)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        if (buffering) {
            CircularProgressIndicator(
                color    = Color.White,
                modifier = Modifier.align(Alignment.Center).size(48.dp)
            )
        }

        Box(
            modifier         = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(12.dp)
            ) {
                // Barra de progreso
                LinearProgressIndicator(
                    progress = {
                        if (duracion > 0) (posicion.toFloat() / duracion).coerceIn(0f, 1f)
                        else 0f
                    },
                    modifier = Modifier.fillMaxWidth(),
                    color    = Color.White
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    // Tiempo actual / duración
                    val total = if (duracion > 0) formatearTiempo(duracion) else "--:--"
                    Text(
                        "${formatearTiempo(posicion)} / $total",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium
                    )

                    // Controles
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Retroceder 10s
                        IconButton(onClick = {
                            reproductor.seekTo((reproductor.currentPosition - 10_000).coerceAtLeast(0))
                        }) {
                            Icon(Icons.Default.Replay10, null, tint = Color.White)
                        }

                        // Play / Pause
                        IconButton(onClick = {
                            if (reproductor.isPlaying) reproductor.pause()
                            else reproductor.play()
                        }) {
                            Icon(
                                if (reproduciendo) Icons.Default.Pause else Icons.Default.PlayArrow,
                                null,
                                tint     = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        // Avanzar 10s
                        IconButton(onClick = {
                            val destino = reproductor.currentPosition + 10_000
                            reproductor.seekTo(if (duracion > 0) destino.coerceAtMost(duracion) else destino)
                        }) {
                            Icon(Icons.Default.Forward10, null, tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

fun formatearTiempo(ms: Long): String {
    if (ms <= 0) return "0:00"
    val seg  = (ms / 1000) % 60
    val min  = (ms / 1000) / 60
    val hora = min / 60
    return if (hora > 0) "%d:%02d:%02d".format(hora, min % 60, seg)
    else                 "%d:%02d".format(min, seg)
}
