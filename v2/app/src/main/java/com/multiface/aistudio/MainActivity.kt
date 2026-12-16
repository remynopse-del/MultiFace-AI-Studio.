package com.multiface.aistudio

import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private const val MAX_VIDEO_DURATION_MS = 10L * 60L * 1000L

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MultiFaceStudioScreen() }
    }
}

@Composable
private fun MultiFaceStudioScreen() {
    val context = LocalContext.current
    var sourcePhotos by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var targetVideo by remember { mutableStateOf<Uri?>(null) }
    var videoDurationMs by remember { mutableStateOf<Long?>(null) }
    var status by remember { mutableStateOf("Choose a source portrait and a video to begin.") }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            uris.forEach { uri ->
                try { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: SecurityException) { }
            }
            sourcePhotos = (sourcePhotos + uris).distinct()
            status = sourcePhotos.size.toString() + " source portrait(s) selected. Choose the target video."
        }
    }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        try { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: SecurityException) { }
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
            if (duration == null || duration <= 0L) {
                targetVideo = null
                videoDurationMs = null
                status = "Couldn't read this video's duration. Choose another video."
            } else if (duration > MAX_VIDEO_DURATION_MS) {
                targetVideo = null
                videoDurationMs = null
                status = "This video is longer than the 10-minute limit."
            } else {
                targetVideo = uri
                videoDurationMs = duration
                status = "Video accepted. Face detection and assignment engine is the next milestone."
            }
        } catch (error: Exception) {
            targetVideo = null
            videoDurationMs = null
            status = "Unable to inspect video: ${error.localizedMessage ?: "unsupported format"}"
        } finally {
            try { retriever.release() } catch (_: Exception) { }
        }
    }

    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text("MultiFace AI Studio", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(8.dp))
                Text("Single-face and multi-face video replacement", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(20.dp))
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("1. Replacement portrait(s)", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { photoPicker.launch(arrayOf("image/*")) }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (sourcePhotos.isEmpty()) "Choose source photo(s)" else "Add / choose source photos")
                        }
                        Text(if (sourcePhotos.isEmpty()) "No portraits selected" else sourcePhotos.size.toString() + " portrait(s) selected")
                        Spacer(Modifier.height(20.dp))
                        Text("2. Target video", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { videoPicker.launch(arrayOf("video/*")) }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (targetVideo == null) "Choose video (up to 10 minutes)" else "Change target video")
                        }
                        Text(videoDurationMs?.let { "Duration: ${it / 60000} min ${(it % 60000) / 1000} sec" } ?: "No video selected")
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(status, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { status = "Processing is not enabled yet. Detection, identity assignment and video processing must pass CI and device tests first." },
                    enabled = sourcePhotos.isNotEmpty() && targetVideo != null,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Continue to face assignment") }
                Spacer(Modifier.height(16.dp))
                Text("Galaxy A32 target · ARM64 CPU fallback · local media selection")
            }
        }
    }
}
