package com.sciencekiduniya.smartfingercontrol

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors

private val Navy = Color(0xFF0B1020)
private val Panel = Color(0xFF151E35)
private val Cyan = Color(0xFF43D9FF)
private val Purple = Color(0xFF9A7BFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Dashboard() }
    }
}

@Composable
fun Dashboard() {
    val context = LocalContext.current
    var cameraGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var tracking by remember { mutableStateOf(false) }
    var lastGesture by remember { mutableStateOf("Ready") }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        cameraGranted = it
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Navy, surface = Panel, primary = Cyan, secondary = Purple
    )) {
        Column(
            Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF111A32), Navy))).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("SMART FINGER", color = Color.White, fontSize = 23.sp)
                    Text("CONTROL AI  •  VERSION 1.0", color = Cyan, fontSize = 11.sp)
                }
                Surface(color = Color(0xFF163B43), shape = RoundedCornerShape(30.dp)) {
                    Text("● ON-DEVICE AI", color = Cyan, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), fontSize = 10.sp)
                }
            }

            Surface(color = Panel, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth().weight(1f)) {
                Box {
                    if (cameraGranted) {
                        CameraPreview(
                            enabled = tracking,
                            onGesture = { lastGesture = it }
                        )
                    } else {
                        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.CameraAlt, null, tint = Cyan, modifier = Modifier.size(48.dp))
                            Text("Camera permission required", color = Color.White)
                            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) { Text("Allow Camera") }
                        }
                    }
                    Surface(
                        color = Color(0xCC0B1020), shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                    ) {
                        Text(if (tracking) "● LIVE TRACKING" else "○ CAMERA PREVIEW", color = if (tracking) Cyan else Color.LightGray,
                            modifier = Modifier.padding(10.dp), fontSize = 11.sp)
                    }
                }
            }

            Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("AI STATUS", color = Cyan, fontSize = 11.sp)
                    Text(lastGesture, color = Color.White, fontSize = 18.sp)
                    Text("Show one hand clearly in front of the camera.", color = Color.LightGray, fontSize = 12.sp)
                }
            }

            Button(
                onClick = {
                    if (!cameraGranted) permissionLauncher.launch(Manifest.permission.CAMERA)
                    else {
                        tracking = !tracking
                        if (tracking) lastGesture = "Tracking enabled" else lastGesture = "Paused"
                    }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (tracking) Color(0xFFB34D62) else Color(0xFF087F9E)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(if (tracking) Icons.Default.Pause else Icons.Default.PlayArrow, null)
                Spacer(Modifier.width(8.dp))
                Text(if (tracking) "STOP GESTURE CONTROL" else "START GESTURE CONTROL")
            }

            OutlinedButton(
                onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Tune, null, tint = Cyan)
                Spacer(Modifier.width(8.dp))
                Text("Enable Accessibility Service", color = Color.White)
            }

            Text("Privacy: camera frames are processed on this phone. Use gestures only when safe.",
                color = Color.Gray, fontSize = 10.sp)
        }
    }
}

@Composable
private fun CameraPreview(enabled: Boolean, onGesture: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER } }

    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

    DisposableEffect(enabled) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val executor = Executors.newSingleThreadExecutor()
        val listener = Runnable {
            try {
                val provider = providerFuture.get()
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                if (enabled) {
                    val detector = HandGestureDetector(context) { gesture ->
                        onGesture(gesture)
                        GestureAccessibilityService.instance?.runCommand(gesture)
                    }
                    analysis.setAnalyzer(executor) { image ->
                        detector.analyze(image)
                    }
                } else {
                    analysis.setAnalyzer(executor) { it.close() }
                }
                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner, CameraSelector.DEFAULT_FRONT_CAMERA, preview, analysis
                )
            } catch (_: Exception) { }
        }
        providerFuture.addListener(listener, ContextCompat.getMainExecutor(context))
        onDispose {
            try { providerFuture.get().unbindAll() } catch (_: Exception) { }
            executor.shutdown()
        }
    }
}
