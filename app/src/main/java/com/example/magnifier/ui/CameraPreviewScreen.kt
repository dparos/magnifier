package com.example.magnifier.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.camera.core.CameraSelector
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat

@Composable
fun CameraPreviewScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (!hasCameraPermission) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Camera permission required",
                color = MaterialTheme.colorScheme.onError,
                style = MaterialTheme.typography.titleMedium
            )
        }
        return
    }

    val cameraController = remember {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
        }
    }

    var maxZoomRatio by remember { mutableFloatStateOf(20f) }

    Column(modifier = modifier.fillMaxSize()) {
        var zoomRatio by remember { mutableFloatStateOf(1f) }

        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    setController(cameraController)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        LaunchedEffect(cameraController, lifecycleOwner) {
            cameraController.zoomState.observe(lifecycleOwner) { zoomState ->
                zoomRatio = zoomState.zoomRatio
                maxZoomRatio = zoomState.maxZoomRatio
            }
        }

        Slider(
            value = zoomRatio,
            onValueChange = { newZoom ->
                zoomRatio = newZoom
                cameraController.setZoomRatio(newZoom)
            },
            valueRange = 1f..maxZoomRatio,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        LaunchedEffect(cameraController) {
            cameraController.bindToLifecycle(lifecycleOwner)
        }
    }
}
