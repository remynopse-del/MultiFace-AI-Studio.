package com.valspritefy.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Separate, offline Spritefy entry point. It does not change the FaceFusion activity. */
class SpritefyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { SpritefyScreen() } }
    }

    @Composable
    private fun SpritefyScreen() {
        val scope = rememberCoroutineScope()
        var source by remember { mutableStateOf<Bitmap?>(null) }
        var result by remember { mutableStateOf<Bitmap?>(null) }
        var pixelSize by remember { mutableStateOf(5f) }
        var paletteSize by remember { mutableStateOf(24f) }
        var dither by remember { mutableStateOf(false) }
        var busy by remember { mutableStateOf(false) }
        var status by remember { mutableStateOf("Choose a photo to make your first sprite.") }

        val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                busy = true
                status = "Loading photo…"
                scope.launch {
                    try {
                        val decoded = withContext(Dispatchers.IO) { decodeSampledBitmap(uri) }
                        source = decoded
                        result = null
                        status = "Photo ready. Adjust the pixel-art settings and process it."
                    } catch (e: Exception) {
                        status = "Could not open that image: ${e.message ?: "unknown error"}"
                    } finally {
                        busy = false
                    }
                }
            }
        }

        val pngSaver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
            val bitmap = result
            if (uri != null && bitmap != null) {
                scope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            contentResolver.openOutputStream(uri)?.use { stream ->
                                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) { "PNG export failed" }
                            } ?: error("Could not open destination")
                        }
                        status = "PNG saved."
                    } catch (e: Exception) {
                        status = "PNG export failed: ${e.message ?: "unknown error"}"
                    }
                }
            }
        }

        val zipSaver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
            val bitmap = result
            if (uri != null && bitmap != null) {
                scope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            val stream = contentResolver.openOutputStream(uri) ?: error("Could not open destination")
                            com.valspritefy.core.SpritefyProcessor.exportZip(
                                frames = listOf(bitmap),
                                output = stream,
                                columns = 1,
                                options = com.valspritefy.core.SpritefyProcessor.Options(
                                    pixelSize = pixelSize.toInt(),
                                    paletteSize = paletteSize.toInt(),
                                    dither = dither
                                )
                            )
                        }
                        status = "Sprite ZIP exported with PNG frame, sprite sheet and manifest."
                    } catch (e: Exception) {
                        status = "ZIP export failed: ${e.message ?: "unknown error"}"
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Val Spritefy", style = MaterialTheme.typography.headlineMedium)
            Text("Offline photo-to-pixel-sprite converter", style = MaterialTheme.typography.bodyMedium)
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("1. Source photo", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = { imagePicker.launch("image/*") }, enabled = !busy) {
                        Text(if (source == null) "Choose photo" else "Choose another photo")
                    }
                    source?.let {
                        Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = "Original photo",
                            modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }

            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("2. Pixel-art settings", style = MaterialTheme.typography.titleMedium)
                    Text("Pixel size: ${pixelSize.toInt()}")
                    Slider(value = pixelSize, onValueChange = { pixelSize = it }, valueRange = 1f..12f, steps = 10)
                    Text("Palette colours: ${paletteSize.toInt()}")
                    Slider(value = paletteSize, onValueChange = { paletteSize = it }, valueRange = 2f..64f, steps = 61)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Floyd–Steinberg dithering", modifier = Modifier.weight(1f))
                        Switch(checked = dither, onCheckedChange = { dither = it })
                    }
                    Button(
                        onClick = {
                            val input = source ?: return@Button
                            busy = true
                            status = "Processing locally…"
                            scope.launch {
                                try {
                                    val rendered = withContext(Dispatchers.Default) {
                                        com.valspritefy.core.SpritefyProcessor.process(
                                            input,
                                            com.valspritefy.core.SpritefyProcessor.Options(
                                                pixelSize = pixelSize.toInt(),
                                                paletteSize = paletteSize.toInt(),
                                                dither = dither
                                            )
                                        )
                                    }
                                    result = rendered
                                    status = "Done. Review the result, then save a PNG or ZIP."
                                } catch (e: Exception) {
                                    status = "Processing failed: ${e.message ?: "unknown error"}"
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        enabled = source != null && !busy,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (busy) "Working…" else "Create sprite") }
                }
            }

            result?.let {
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("3. Sprite preview", style = MaterialTheme.typography.titleMedium)
                        Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = "Processed pixel sprite",
                            modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                            contentScale = ContentScale.Fit
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { pngSaver.launch("ValSpritefy.png") }, modifier = Modifier.weight(1f)) {
                                Text("Save PNG")
                            }
                            Button(onClick = { zipSaver.launch("ValSpritefy_Sprite.zip") }, modifier = Modifier.weight(1f)) {
                                Text("Export ZIP")
                            }
                        }
                    }
                }
            }

            Text(status, style = MaterialTheme.typography.bodyMedium)
            if (busy) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.CircularProgressIndicator()
                    Spacer(Modifier.width(12.dp))
                    Text("Please keep the app open while this photo is processed.")
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    private fun decodeSampledBitmap(uri: Uri): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            ?: error("Could not read selected photo")
        val maxDimension = 1536
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxDimension &&
            bounds.outHeight / (sample * 2) >= maxDimension
        ) sample *= 2
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: error("Could not decode selected photo")
    }
}
