package com.outstanding.essencesuperalarm.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.outstanding.essencesuperalarm.ui.missions.ObjectScanMatcher
import com.outstanding.essencesuperalarm.ui.theme.NothingBlack
import com.outstanding.essencesuperalarm.ui.theme.NothingBorder
import com.outstanding.essencesuperalarm.ui.theme.NothingCardBg
import com.outstanding.essencesuperalarm.ui.theme.NothingDarkSurface
import com.outstanding.essencesuperalarm.ui.theme.NothingRedAccent
import com.outstanding.essencesuperalarm.ui.theme.NothingTextSecondary
import com.outstanding.essencesuperalarm.ui.theme.NothingTextWhite
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

private val PreviewSuccessGreen = Color(0xFF4CAF50)

@Composable
fun ObjectScanPreviewScreen(
    targetObject: String,
    onBackToObjectScan: () -> Unit
) {
    BackHandler(onBack = onBackToObjectScan)

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val targetItem = remember(targetObject) {
        ObjectScanMatcher.findScanObjectItem(targetObject)
    }

    var scanSuccess by remember { mutableStateOf(false) }
    var matchedLabel by remember { mutableStateOf("") }
    var matchedConfidence by remember { mutableFloatStateOf(0f) }
    var liveDetectionText by remember { mutableStateOf("Point camera at ${targetObject.lowercase()}...") }

    val isDetectedFlag = remember { AtomicBoolean(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NothingBlack
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBackToObjectScan) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Object Scan",
                        tint = NothingTextWhite
                    )
                }

                Text(
                    text = "Preview Test",
                    color = NothingTextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (scanSuccess) PreviewSuccessGreen.copy(alpha = 0.18f)
                            else NothingRedAccent.copy(alpha = 0.18f)
                        )
                        .border(
                            width = 1.dp,
                            color = if (scanSuccess) PreviewSuccessGreen else NothingRedAccent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (scanSuccess) "VERIFIED" else "TEST MODE",
                        color = if (scanSuccess) PreviewSuccessGreen else NothingRedAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Target Object Prompt Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = NothingDarkSurface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(NothingCardBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = targetItem?.emoji ?: "📷",
                            fontSize = 28.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Scan your ${targetItem?.name ?: targetObject}",
                            color = NothingTextWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = targetItem?.iconDescription?.let {
                                "Point the camera at a $it to verify object tracking before saving."
                            } ?: "Point the camera at the selected object to verify tracking before saving.",
                            color = NothingTextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!hasCameraPermission) {
                // Camera permission fallback card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = CardDefaults.cardColors(containerColor = NothingCardBg),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = NothingRedAccent,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Camera Permission Required",
                            color = NothingTextWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Allow camera access so the app can test scanning and tracking your chosen object.",
                            color = NothingTextSecondary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            colors = ButtonDefaults.buttonColors(containerColor = NothingRedAccent),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "Grant Camera Permission",
                                color = NothingTextWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onBackToObjectScan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Back to Object Scan",
                        color = NothingTextWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                // Live Camera Preview + ML Kit Object Tracker
                val labeler = remember { ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS) }
                val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
                var boundCameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
                var boundCamera by remember { mutableStateOf<Camera?>(null) }
                var hasFlash by remember { mutableStateOf(false) }
                var isTorchOn by remember { mutableStateOf(false) }

                LaunchedEffect(scanSuccess) {
                    if (scanSuccess && isTorchOn) {
                        isTorchOn = false
                        boundCamera?.cameraControl?.enableTorch(false)
                    }
                }

                DisposableEffect(Unit) {
                    onDispose {
                        boundCamera?.cameraControl?.enableTorch(false)
                        boundCameraProvider?.unbindAll()
                        labeler.close()
                        cameraExecutor.shutdown()
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(NothingCardBg)
                        .border(
                            width = 2.dp,
                            color = if (scanSuccess) PreviewSuccessGreen else NothingRedAccent,
                            shape = RoundedCornerShape(20.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx)
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                            cameraProviderFuture.addListener({
                                try {
                                    val cameraProvider = cameraProviderFuture.get()
                                    boundCameraProvider = cameraProvider

                                    val preview = Preview.Builder().build().also {
                                        it.setSurfaceProvider(previewView.surfaceProvider)
                                    }

                                    val imageAnalysis = ImageAnalysis.Builder()
                                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                        .build()

                                    imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                                        @androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
                                        val mediaImage = imageProxy.image
                                        if (mediaImage != null && !isDetectedFlag.get()) {
                                            val inputImage = InputImage.fromMediaImage(
                                                mediaImage,
                                                imageProxy.imageInfo.rotationDegrees
                                            )
                                            labeler.process(inputImage)
                                                .addOnSuccessListener { labels ->
                                                    if (isDetectedFlag.get()) return@addOnSuccessListener

                                                    val matched = labels.firstOrNull { label ->
                                                        ObjectScanMatcher.isTargetMatched(targetObject, label.text) &&
                                                            label.confidence >= 0.5f
                                                    }

                                                    if (matched != null) {
                                                        if (isDetectedFlag.compareAndSet(false, true)) {
                                                            matchedLabel = matched.text
                                                            matchedConfidence = matched.confidence
                                                            scanSuccess = true
                                                        }
                                                    } else {
                                                        liveDetectionText = if (labels.isEmpty()) {
                                                            "No clear object detected yet..."
                                                        } else {
                                                            val topLabels = labels.take(2).joinToString(", ") {
                                                                "${it.text} (${(it.confidence * 100).toInt()}%)"
                                                            }
                                                            "Seeing: $topLabels"
                                                        }
                                                    }
                                                }
                                                .addOnCompleteListener {
                                                    imageProxy.close()
                                                }
                                        } else {
                                            imageProxy.close()
                                        }
                                    }

                                    cameraProvider.unbindAll()
                                    val camera = cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                        imageAnalysis
                                    )
                                    boundCamera = camera
                                    hasFlash = camera.cameraInfo.hasFlashUnit()
                                    if (hasFlash && isTorchOn) {
                                        camera.cameraControl.enableTorch(true)
                                    }
                                } catch (e: Exception) {
                                    liveDetectionText = "Camera unavailable: ${e.localizedMessage ?: "Error"}"
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Flashlight Toggle Overlay (for dark environments)
                    if (!scanSuccess) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (isTorchOn) NothingRedAccent
                                    else Color.Black.copy(alpha = 0.7f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isTorchOn) NothingTextWhite.copy(alpha = 0.8f)
                                    else NothingBorder,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable(enabled = hasFlash) {
                                    val nextState = !isTorchOn
                                    isTorchOn = nextState
                                    boundCamera?.cameraControl?.enableTorch(nextState)
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isTorchOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                                contentDescription = if (isTorchOn) "Turn flashlight off" else "Turn flashlight on",
                                tint = if (hasFlash) NothingTextWhite else NothingTextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    !hasFlash -> "NO FLASH"
                                    isTorchOn -> "FLASH ON"
                                    else -> "FLASH"
                                },
                                color = if (hasFlash) NothingTextWhite else NothingTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Bottom Live Status Overlay inside camera frame
                    if (!scanSuccess) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.78f))
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = NothingRedAccent,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Scanning for ${targetItem?.name ?: targetObject}...",
                                        color = NothingTextWhite,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = liveDetectionText,
                                        color = NothingTextSecondary,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    } else {
                        // Success Overlay on Camera Frame
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.65f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Scan Success",
                                    tint = PreviewSuccessGreen,
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "${targetItem?.name ?: targetObject} Tracked Successfully!",
                                    color = NothingTextWhite,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Detected \"$matchedLabel\" (${(matchedConfidence * 100).toInt()}% confidence).\nObject tracking is working properly.",
                                    color = NothingTextSecondary,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (scanSuccess) {
                    // Success action buttons
                    Button(
                        onClick = onBackToObjectScan,
                        colors = ButtonDefaults.buttonColors(containerColor = PreviewSuccessGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "Back to Object Scan",
                            color = NothingBlack,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            isDetectedFlag.set(false)
                            scanSuccess = false
                            matchedLabel = ""
                            matchedConfidence = 0f
                            liveDetectionText = "Point camera at ${targetObject.lowercase()}..."
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NothingBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = NothingTextWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Test Again",
                            color = NothingTextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    Text(
                        text = "Live on-device tracking test active. Hold your object steady in front of the camera.",
                        color = NothingTextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
