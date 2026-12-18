package com.outstanding.essencesuperalarm.ui.missions

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.PhonelinkRing
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.outstanding.essencesuperalarm.data.model.MissionConfig
import com.outstanding.essencesuperalarm.data.model.MissionType
import com.outstanding.essencesuperalarm.ui.theme.NothingBlack
import com.outstanding.essencesuperalarm.ui.theme.NothingBorder
import com.outstanding.essencesuperalarm.ui.theme.NothingCardBg
import com.outstanding.essencesuperalarm.ui.theme.NothingDarkSurface
import com.outstanding.essencesuperalarm.ui.theme.NothingRedAccent
import com.outstanding.essencesuperalarm.ui.theme.NothingTextSecondary
import com.outstanding.essencesuperalarm.ui.theme.NothingTextWhite
import kotlin.math.sqrt
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MissionExecutionScreen(
    missionConfig: MissionConfig,
    onCompleted: () -> Unit,
    onCancelled: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NothingBlack
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header with back / close action
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onCancelled) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Cancel Mission",
                        tint = NothingTextWhite
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = missionConfig.type.title.uppercase(),
                    color = NothingTextWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (missionConfig.type) {
                MissionType.NONE -> {
                    onCompleted()
                }
                MissionType.MATH -> {
                    MathMissionView(
                        targetCount = missionConfig.targetCount,
                        difficulty = missionConfig.difficulty,
                        onCompleted = onCompleted
                    )
                }
                MissionType.TYPING -> {
                    TypingMissionView(
                        onCompleted = onCompleted
                    )
                }
                MissionType.MEMORY -> {
                    MemoryMissionView(
                        onCompleted = onCompleted
                    )
                }
                MissionType.SHAKE -> {
                    ShakeMissionView(
                        targetShakes = missionConfig.targetCount * 5, // e.g. 15 or 20 shakes
                        onCompleted = onCompleted
                    )
                }
                MissionType.OBJECT_SCAN -> {
                    ObjectScanMissionView(
                        targetObject = missionConfig.targetObject,
                        savePhotoToGallery = missionConfig.saveScannedPhotoToGallery,
                        onCompleted = onCompleted
                    )
                }
                MissionType.TRIVIA -> {
                    TriviaMissionView(
                        targetCount = missionConfig.targetCount,
                        onCompleted = onCompleted
                    )
                }
                MissionType.STEP -> {
                    StepMissionView(
                        targetSteps = missionConfig.targetCount * 5,
                        onCompleted = onCompleted
                    )
                }
                MissionType.PUSH_UP -> {
                    PushUpMissionView(
                        targetReps = missionConfig.targetCount,
                        onCompleted = onCompleted
                    )
                }
                MissionType.QR_SCAN -> {
                    ObjectScanMissionView(
                        targetObject = "QR Code / Barcode",
                        onCompleted = onCompleted
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 1. Math Mission View
// -------------------------------------------------------------
@Composable
fun MathMissionView(
    targetCount: Int,
    difficulty: String,
    onCompleted: () -> Unit
) {
    var solvedCount by remember { mutableIntStateOf(0) }
    var num1 by remember { mutableIntStateOf(0) }
    var num2 by remember { mutableIntStateOf(0) }
    var operator by remember { mutableStateOf("+") }
    var userAnswer by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    fun generateProblem() {
        userAnswer = ""
        errorMessage = ""
        val rand = Random(System.currentTimeMillis())
        when (difficulty) {
            "Easy" -> {
                num1 = rand.nextInt(10, 50)
                num2 = rand.nextInt(10, 50)
                operator = "+"
            }
            "Hard" -> {
                num1 = rand.nextInt(20, 99)
                num2 = rand.nextInt(5, 20)
                operator = if (rand.nextBoolean()) "*" else "+"
            }
            else -> { // Medium
                num1 = rand.nextInt(15, 60)
                num2 = rand.nextInt(10, 40)
                operator = if (rand.nextBoolean()) "+" else "-"
                if (operator == "-" && num1 < num2) {
                    val temp = num1; num1 = num2; num2 = temp
                }
            }
        }
    }

    LaunchedEffect(solvedCount) {
        if (solvedCount >= targetCount) {
            onCompleted()
        } else {
            generateProblem()
        }
    }

    val expectedAnswer = when (operator) {
        "+" -> num1 + num2
        "-" -> num1 - num2
        "*" -> num1 * num2
        else -> num1 + num2
    }

    fun submitAnswer() {
        val ans = userAnswer.toIntOrNull()
        if (ans == expectedAnswer) {
            solvedCount++
        } else {
            errorMessage = "Incorrect! Try again."
            userAnswer = ""
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LinearProgressIndicator(
            progress = { solvedCount.toFloat() / targetCount.coerceAtLeast(1) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = NothingRedAccent,
            trackColor = NothingCardBg
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Problem ${solvedCount + 1} of $targetCount",
            color = NothingTextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            colors = CardDefaults.cardColors(containerColor = NothingDarkSurface),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, NothingCardBg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$num1 $operator $num2 = ?",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = NothingTextWhite
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = userAnswer,
                    onValueChange = { userAnswer = it },
                    label = { Text("Your Answer") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submitAnswer() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NothingRedAccent,
                        unfocusedBorderColor = NothingCardBg,
                        focusedTextColor = NothingTextWhite,
                        unfocusedTextColor = NothingTextWhite
                    ),
                    modifier = Modifier.fillMaxWidth(0.7f)
                )

                if (errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage,
                        color = NothingRedAccent,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { submitAnswer() },
                    colors = ButtonDefaults.buttonColors(containerColor = NothingRedAccent),
                    modifier = Modifier.fillMaxWidth(0.7f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = "SUBMIT", color = NothingTextWhite, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 2. Typing Mission View
// -------------------------------------------------------------
@Composable
fun TypingMissionView(onCompleted: () -> Unit) {
    val quotes = remember {
        listOf(
            "I am fully awake and ready to achieve my goals today.",
            "Rise up and attack the day with enthusiasm.",
            "Great things never came from comfort zones."
        )
    }
    val targetPhrase = remember { quotes.random() }
    var userInput by remember { mutableStateOf("") }
    val isMatch = userInput.trim() == targetPhrase

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Type the sentence below to dismiss alarm:",
            color = NothingTextSecondary,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NothingDarkSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = targetPhrase,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = NothingTextWhite,
                    lineHeight = 24.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = userInput,
            onValueChange = {
                userInput = it
                if (it.trim() == targetPhrase) {
                    onCompleted()
                }
            },
            placeholder = { Text("Type phrase here...") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isMatch) Color.Green else NothingRedAccent,
                unfocusedBorderColor = NothingCardBg,
                focusedTextColor = NothingTextWhite,
                unfocusedTextColor = NothingTextWhite
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (isMatch) onCompleted()
            },
            enabled = isMatch,
            colors = ButtonDefaults.buttonColors(containerColor = NothingRedAccent),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("COMPLETE TASK", fontWeight = FontWeight.Bold)
        }
    }
}

// -------------------------------------------------------------
// 3. Memory Mission View
// -------------------------------------------------------------
@Composable
fun MemoryMissionView(onCompleted: () -> Unit) {
    val emojis = remember { listOf("☕", "🐱", "🚀", "☕", "🐱", "🚀").shuffled() }
    val cardFlipped = remember { mutableStateListOf(false, false, false, false, false, false) }
    val cardMatched = remember { mutableStateListOf(false, false, false, false, false, false) }
    var selectedIndex1 by remember { mutableStateOf<Int?>(null) }
    var selectedIndex2 by remember { mutableStateOf<Int?>(null) }

    fun onCardClick(index: Int) {
        if (cardFlipped[index] || cardMatched[index] || selectedIndex2 != null) return

        cardFlipped[index] = true
        if (selectedIndex1 == null) {
            selectedIndex1 = index
        } else {
            selectedIndex2 = index
            val idx1 = selectedIndex1!!
            if (emojis[idx1] == emojis[index]) {
                cardMatched[idx1] = true
                cardMatched[index] = true
                selectedIndex1 = null
                selectedIndex2 = null
                if (cardMatched.all { it }) {
                    onCompleted()
                }
            } else {
                // Not matched -> flip back after delay
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    cardFlipped[idx1] = false
                    cardFlipped[index] = false
                    selectedIndex1 = null
                    selectedIndex2 = null
                }, 800)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Match all card pairs to wake up!",
            color = NothingTextSecondary,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(20.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(emojis) { index, emoji ->
                val isVisible = cardFlipped[index] || cardMatched[index]
                Box(
                    modifier = Modifier
                        .height(100.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isVisible) NothingCardBg else NothingRedAccent)
                        .clickable { onCardClick(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isVisible) emoji else "❓",
                        fontSize = 32.sp
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 4. Shake Mission View
// -------------------------------------------------------------
@Composable
fun ShakeMissionView(
    targetShakes: Int,
    onCompleted: () -> Unit
) {
    val context = LocalContext.current
    var shakeCount by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var lastShakeTime = 0L

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val gForce = sqrt((x * x + y * y + z * z).toDouble()) / SensorManager.GRAVITY_EARTH

                if (gForce > 2.2) {
                    val now = System.currentTimeMillis()
                    if (now - lastShakeTime > 300) {
                        lastShakeTime = now
                        shakeCount++
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (accelerometer != null) {
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    LaunchedEffect(shakeCount) {
        if (shakeCount >= targetShakes) {
            onCompleted()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Shake phone to fill progress!",
            color = NothingTextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .background(NothingCardBg)
                .clickable { shakeCount++ }, // Fallback tap-shake support
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PhonelinkRing,
                contentDescription = "Shake Phone",
                tint = NothingRedAccent,
                modifier = Modifier.size(60.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "$shakeCount / $targetShakes",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = NothingTextWhite
        )

        Spacer(modifier = Modifier.height(16.dp))

        LinearProgressIndicator(
            progress = { (shakeCount.toFloat() / targetShakes).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = NothingRedAccent,
            trackColor = NothingCardBg
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Tap circle if sensor isn't shaking",
            color = NothingTextSecondary,
            fontSize = 12.sp
        )
    }
}

// -------------------------------------------------------------
// 5. Object Scan Mission View (Google ML Kit AI Auto-Detection)
// -------------------------------------------------------------
@Composable
fun ObjectScanMissionView(
    targetObject: String,
    savePhotoToGallery: Boolean = false,
    onCompleted: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    var isAutoDetecting by remember { mutableStateOf(true) }
    var detectedStatusText by remember { mutableStateOf("AI Auto-detecting $targetObject...") }
    var scanSuccess by remember { mutableStateOf(false) }
    var isSavePhotoEnabled by remember(savePhotoToGallery) { mutableStateOf(savePhotoToGallery) }
    val currentSavePhotoEnabled by rememberUpdatedState(isSavePhotoEnabled)
    val currentOnCompleted by rememberUpdatedState(onCompleted)

    val labeler = remember { ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS) }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    var boundCameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var hasFlash by remember { mutableStateOf(false) }
    var isTorchOn by remember { mutableStateOf(false) }
    val completionStarted = remember { AtomicBoolean(false) }
    val matchStreakCounter = remember { AtomicInteger(0) }

    fun turnOffTorchIfOn() {
        if (isTorchOn) {
            isTorchOn = false
            boundCamera?.cameraControl?.enableTorch(false)
        }
    }

    fun bypassMission() {
        if (!completionStarted.compareAndSet(false, true)) return
        scanSuccess = true
        isAutoDetecting = false
        detectedStatusText = "Bypassed! Closing Alarm..."
        turnOffTorchIfOn()
        coroutineScope.launch {
            delay(300L)
            currentOnCompleted()
        }
    }

    fun completeMissionWithOptionalPhoto(statusBeforeComplete: String) {
        if (!completionStarted.compareAndSet(false, true)) return
        scanSuccess = true
        isAutoDetecting = false
        detectedStatusText = statusBeforeComplete

        val capture = imageCapture
        if (currentSavePhotoEnabled && capture != null) {
            detectedStatusText = "Saving $targetObject photo to Gallery..."
            GalleryPhotoSaver.captureAndSaveToGallery(
                context = context,
                imageCapture = capture,
                targetObject = targetObject,
                onSaved = {
                    turnOffTorchIfOn()
                    detectedStatusText = "Saved to Gallery! Closing Alarm..."
                    coroutineScope.launch {
                        delay(350L)
                        currentOnCompleted()
                    }
                },
                onError = {
                    turnOffTorchIfOn()
                    detectedStatusText = "Scan Complete! Closing Alarm..."
                    coroutineScope.launch {
                        delay(300L)
                        currentOnCompleted()
                    }
                }
            )
        } else {
            turnOffTorchIfOn()
            coroutineScope.launch {
                delay(500L)
                currentOnCompleted()
            }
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

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Point camera at target object:",
            color = NothingTextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = targetObject.uppercase(),
            color = NothingRedAccent,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Camera Preview Box with ML Kit Analyzer & Optional ImageCapture
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(NothingCardBg)
                .border(2.dp, if (scanSuccess) Color.Green else NothingRedAccent, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        try {
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }

                            val captureUseCase = ImageCapture.Builder()
                                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                .build()
                            imageCapture = captureUseCase

                            val imageAnalysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()

                            imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                                @androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
                                val mediaImage = imageProxy.image
                                if (mediaImage != null && !completionStarted.get()) {
                                    val image = InputImage.fromMediaImage(
                                        mediaImage,
                                        imageProxy.imageInfo.rotationDegrees
                                    )
                                    labeler.process(image)
                                        .addOnSuccessListener { labels ->
                                            if (completionStarted.get()) return@addOnSuccessListener
                                            val matched = ObjectScanMatcher.findBestMatch(targetObject, labels)
                                            if (matched != null) {
                                                val streak = matchStreakCounter.incrementAndGet()
                                                detectedStatusText =
                                                    "Confirming ${matched.text} (${(matched.confidence * 100).toInt()}%) [$streak/${ObjectScanMatcher.REQUIRED_CONSECUTIVE_FRAMES}]"
                                                if (streak >= ObjectScanMatcher.REQUIRED_CONSECUTIVE_FRAMES) {
                                                    completeMissionWithOptionalPhoto(
                                                        "✨ Real-Time AI: ${matched.text} (${(matched.confidence * 100).toInt()}%)"
                                                    )
                                                }
                                            } else {
                                                matchStreakCounter.set(0)
                                                detectedStatusText = if (labels.isEmpty()) {
                                                    "AI scanning for $targetObject..."
                                                } else {
                                                    val top = labels.first()
                                                    "Seeing ${top.text} (${(top.confidence * 100).toInt()}%) • Need $targetObject"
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

                            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                            cameraProvider.unbindAll()
                            boundCameraProvider = cameraProvider
                            val camera = cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                captureUseCase,
                                imageAnalysis
                            )
                            boundCamera = camera
                            hasFlash = camera.cameraInfo.hasFlashUnit()
                            if (hasFlash && isTorchOn) {
                                camera.cameraControl.enableTorch(true)
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )

            // Top Controls Overlay: Save-to-Gallery Toggle (Left) & Flashlight Toggle (Right)
            if (!scanSuccess) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Save Photo to Gallery On/Off Toggle
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isSavePhotoEnabled) Color(0xFF4CAF50).copy(alpha = 0.88f)
                                else Color.Black.copy(alpha = 0.7f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSavePhotoEnabled) NothingTextWhite.copy(alpha = 0.8f)
                                else NothingBorder,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { isSavePhotoEnabled = !isSavePhotoEnabled }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = "Toggle save photo to gallery",
                            tint = if (isSavePhotoEnabled) NothingBlack else NothingTextWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSavePhotoEnabled) "SAVE ON" else "SAVE OFF",
                            color = if (isSavePhotoEnabled) NothingBlack else NothingTextWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Flashlight Toggle (for dark environments)
                    Row(
                        modifier = Modifier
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
            }

            // Auto-detect status banner overlay
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.75f))
                    .padding(vertical = 10.dp, horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isAutoDetecting && !scanSuccess) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = NothingRedAccent,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Text(
                        text = detectedStatusText,
                        color = if (scanSuccess) Color.Green else NothingTextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isSavePhotoEnabled) {
                "Point camera directly at $targetObject. Auto-saves photo on match."
            } else {
                "Point camera directly at $targetObject until AI verifies the object."
            },
            color = NothingTextSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Emergency Bypass Button (only when user cannot scan the object)
        Button(
            onClick = { bypassMission() },
            enabled = !scanSuccess,
            colors = ButtonDefaults.buttonColors(containerColor = NothingDarkSurface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, NothingBorder, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = NothingTextSecondary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "EMERGENCY BYPASS ($targetObject NOT AVAILABLE)".uppercase(),
                color = NothingTextSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}

// -------------------------------------------------------------
// 6. Trivia Mission View
// -------------------------------------------------------------
@Composable
fun TriviaMissionView(
    targetCount: Int,
    onCompleted: () -> Unit
) {
    val questions = remember {
        listOf(
            Triple("What is the capital of France?", listOf("Paris", "London", "Berlin", "Rome"), 0),
            Triple("Which planet is known as the Red Planet?", listOf("Venus", "Mars", "Jupiter", "Saturn"), 1),
            Triple("How many days are in a leap year?", listOf("365", "364", "366", "367"), 2)
        )
    }

    var currentQIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var feedbackMsg by remember { mutableStateOf("") }

    val currentQ = questions[currentQIndex % questions.size]

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Answer Trivia (${currentQIndex + 1}/$targetCount)",
            color = NothingTextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NothingDarkSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = currentQ.first,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = NothingTextWhite
                )

                Spacer(modifier = Modifier.height(16.dp))

                currentQ.second.forEachIndexed { optIdx, optText ->
                    Button(
                        onClick = {
                            selectedOption = optIdx
                            if (optIdx == currentQ.third) {
                                feedbackMsg = "Correct!"
                                if (currentQIndex + 1 >= targetCount) {
                                    onCompleted()
                                } else {
                                    currentQIndex++
                                    selectedOption = null
                                }
                            } else {
                                feedbackMsg = "Wrong answer! Try again."
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedOption == optIdx) NothingRedAccent else NothingCardBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(optText, color = NothingTextWhite)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 7. Step Mission View
// -------------------------------------------------------------
@Composable
fun StepMissionView(
    targetSteps: Int,
    onCompleted: () -> Unit
) {
    var currentSteps by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Walk or tap to complete steps:",
            color = NothingTextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        Box(
            modifier = Modifier
                .size(150.dp)
                .clip(CircleShape)
                .background(NothingCardBg)
                .clickable {
                    currentSteps++
                    if (currentSteps >= targetSteps) onCompleted()
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$currentSteps",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = NothingTextWhite
                )
                Text(
                    text = "/ $targetSteps Steps",
                    fontSize = 14.sp,
                    color = NothingTextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        LinearProgressIndicator(
            progress = { (currentSteps.toFloat() / targetSteps).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = NothingRedAccent,
            trackColor = NothingCardBg
        )
    }
}

// -------------------------------------------------------------
// 8. Push-Up Mission View
// -------------------------------------------------------------
@Composable
fun PushUpMissionView(
    targetReps: Int,
    onCompleted: () -> Unit
) {
    var count by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Place phone on floor & do push-ups (tap phone):",
            color = NothingTextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {
                count++
                if (count >= targetReps) onCompleted()
            },
            colors = ButtonDefaults.buttonColors(containerColor = NothingRedAccent),
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape),
            shape = CircleShape
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$count",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = NothingTextWhite
                )
                Text(text = "PUSH-UPS", fontSize = 12.sp, color = NothingTextWhite)
            }
        }
    }
}
