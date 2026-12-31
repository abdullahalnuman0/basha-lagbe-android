package dev.abdullah.messseat.features.shared.settings.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun OthersSection(modifier: Modifier = Modifier) {
    var showNidVerification by remember { mutableStateOf(false) }
    val context = LocalContext.current

    fun showToast() = Toast.makeText(context, "Coming soon!", Toast.LENGTH_SHORT).show()

    Column(modifier) {
        SectionLabel("Others")
        Spacer(Modifier.height(4.dp))
        SectionCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
            ActionRow(
                title = "NID",
                subtitle = "Verify your identity",
                icon = Icons.Default.Person,
                onClick = { showNidVerification = true }
            )

            ActionRow(
                title = "Help",
                icon = Icons.Default.Person,
                onClick = ::showToast
            )

            ActionRow(
                title = "Invite Friends",
                icon = Icons.Default.PersonAdd,
                onClick = ::showToast
            )

            ActionRow(
                title = "Privacy Policy",
                icon = Icons.Default.PrivacyTip,
                onClick = ::showToast
            )
        }
    }

    if (showNidVerification) {
        Dialog(
            onDismissRequest = { showNidVerification = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                NidVerificationFlow(
                    onVerify = { frontImage, backImage ->

                        Toast.makeText(
                            context, "The verification process has begun. wait for update!",
                            Toast.LENGTH_LONG
                        ).show()

                        showNidVerification = false
                    },
                    onClose = { showNidVerification = false }
                )
            }
        }
    }
}

enum class NidSide { FRONT, BACK }

@Composable
fun NidVerificationFlow(
    onVerify: (File, File) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    var side by remember { mutableStateOf(NidSide.FRONT) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var previewFile by remember { mutableStateOf<File?>(null) }
    var frontFile by remember { mutableStateOf<File?>(null) }
    var backFile by remember { mutableStateOf<File?>(null) }
    var finalReview by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }
    var cameraReady by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    fun capturePhoto() {
        val capture = imageCapture
        if (capture == null || isCapturing) return

        isCapturing = true
        errorMessage = null

        val outputFile = File(
            context.cacheDir,
            "nid_${side.name.lowercase()}_${System.currentTimeMillis()}.jpg"
        )
        val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()

        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    isCapturing = false
                    imageCapture = null
                    cameraReady = false
                    if (outputFile.exists() && outputFile.length() > 0L) {
                        previewFile = outputFile
                    } else {
                        errorMessage = "ছবিটি সেভ হয়নি। আবার ছবি তুলুন।"
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    isCapturing = false
                    errorMessage = exception.message ?: "ছবি তোলা যায়নি। আবার চেষ্টা করুন।"
                    Log.e("NID_CAMERA", "Photo capture failed", exception)
                    runCatching { outputFile.delete() }
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "NID Verification",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge
            )
            TextButton(onClick = {
                listOfNotNull(previewFile, frontFile, backFile)
                    .distinctBy { it.absolutePath }
                    .forEach { file -> runCatching { file.delete() } }
                onClose()
            }) { Text("Close") }
        }

        Spacer(Modifier.height(12.dp))

        when {
            !hasPermission -> {
                Spacer(Modifier.weight(1f))
                Text("Camera permission is required to capture your NID.")
                Spacer(Modifier.height(12.dp))
                Button(onClick = {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }) {
                    Text("Allow Camera")
                }
                Spacer(Modifier.weight(1f))
            }

            finalReview -> {
                Text("Review Your NID Photos", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Make sure both sides are clear and all details are readable.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Front Side", style = MaterialTheme.typography.titleSmall)
                    frontFile?.let { file ->
                        NidPhotoPreview(
                            file = file,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                        )
                    }

                    Text("Back Side", style = MaterialTheme.typography.titleSmall)
                    backFile?.let { file ->
                        NidPhotoPreview(
                            file = file,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            frontFile?.let { runCatching { it.delete() } }
                            backFile?.let { runCatching { it.delete() } }
                            frontFile = null
                            backFile = null
                            side = NidSide.FRONT
                            finalReview = false
                            imageCapture = null
                            cameraReady = false
                        }
                    ) { Text("Retake Front") }

                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            backFile?.let { runCatching { it.delete() } }
                            backFile = null
                            side = NidSide.BACK
                            finalReview = false
                            imageCapture = null
                            cameraReady = false
                        }
                    ) { Text("Retake Back") }
                }

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = frontFile?.exists() == true &&
                            frontFile?.length()?.let { it > 0L } == true &&
                            backFile?.exists() == true &&
                            backFile?.length()?.let { it > 0L } == true,
                    onClick = {
                        val front = frontFile
                        val back = backFile
                        if (front != null && back != null) onVerify(front, back)
                    }
                ) { Text("Verify") }
            }

            previewFile != null -> {
                val currentFile = previewFile!!
                Text(
                    if (side == NidSide.FRONT) "Review Front Side" else "Review Back Side",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "এই ছবিটি ঠিকভাবে উঠেছে কি না দেখুন। লেখা পরিষ্কার না হলে Retake চাপুন।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))

                // The captured JPEG is loaded from disk and shown large before continuing.
                NidPhotoPreview(
                    file = currentFile,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        onClick = {
                            runCatching { currentFile.delete() }
                            previewFile = null
                            imageCapture = null
                            cameraReady = false
                        }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Retake")
                    }

                    Button(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        onClick = {
                            if (side == NidSide.FRONT) {
                                frontFile?.let { if (it != currentFile) runCatching { it.delete() } }
                                frontFile = currentFile
                                side = NidSide.BACK
                                previewFile = null
                                imageCapture = null
                                cameraReady = false
                            } else {
                                backFile?.let { if (it != currentFile) runCatching { it.delete() } }
                                backFile = currentFile
                                previewFile = null
                                finalReview = true
                                imageCapture = null
                                cameraReady = false
                            }
                        }
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Use Photo")
                    }
                }
            }

            else -> {
                Text(
                    if (side == NidSide.FRONT) "Capture NID Front Side" else "Capture NID Back Side",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "কার্ডটি ফ্রেমের মধ্যে রাখুন। ছবি তোলার আগে লাইভ ক্যামেরা দেখতে পাবেন।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))

                // Live camera preview gets the remaining screen height.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    CameraPreview(
                        onImageCaptureReady = {
                            imageCapture = it
                            cameraReady = true
                            errorMessage = null
                        },
                        onCameraError = { message ->
                            cameraReady = false
                            imageCapture = null
                            errorMessage = message
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // NID landscape framing guide. This is a guide, not auto-cropping.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.90f)
                            .aspectRatio(1.586f)
                            .border(
                                width = 2.dp,
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp)
                            )
                    )
                }

                errorMessage?.let { message ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = cameraReady && imageCapture != null && !isCapturing,
                    onClick = { capturePhoto() }
                ) {
                    if (isCapturing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(21.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Capturing...")
                    } else {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (cameraReady) "Capture Photo" else "Opening Camera...")
                    }
                }
            }
        }
    }
}

@Composable
fun CameraPreview(
    onImageCaptureReady: (ImageCapture) -> Unit,
    onCameraError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val previewView = remember {
        PreviewView(context).apply {
            // COMPATIBLE uses TextureView; this is more reliable inside Compose dialogs/clipped layouts.
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    val currentReadyCallback by rememberUpdatedState(onImageCaptureReady)
    val currentErrorCallback by rememberUpdatedState(onCameraError)

    DisposableEffect(lifecycleOwner, previewView) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val mainExecutor = ContextCompat.getMainExecutor(context)

        var provider: ProcessCameraProvider? = null
        var previewUseCase: Preview? = null
        var captureUseCase: ImageCapture? = null
        var disposed = false

        cameraProviderFuture.addListener({
            if (!disposed) {
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    provider = cameraProvider

                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    val capture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()

                    previewUseCase = preview
                    captureUseCase = capture

                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        capture
                    )

                    currentReadyCallback(capture)
                } catch (exception: Exception) {
                    Log.e("NID_CAMERA", "Camera initialization failed", exception)
                    currentErrorCallback(
                        exception.localizedMessage
                            ?: "ক্যামেরা চালু করা যায়নি। Camera permission ও device camera চেক করুন।"
                    )
                }
            }
        }, mainExecutor)

        onDispose {
            disposed = true
            val boundProvider = provider
            val preview = previewUseCase
            val capture = captureUseCase
            if (boundProvider != null) {
                runCatching {
                    if (preview != null && capture != null) {
                        boundProvider.unbind(preview, capture)
                    }
                }.onFailure {
                    Log.w("NID_CAMERA", "Could not unbind NID camera use cases", it)
                }
            }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier,
        update = { view ->
            // Keep the preview surface attached to the current view instance.
            if (view.display != null) view.scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    )
}

private sealed class NidPhotoLoadState {
    object Loading : NidPhotoLoadState()
    data class Success(val bitmap: Bitmap) : NidPhotoLoadState()
    object Error : NidPhotoLoadState()
}

@Composable
fun NidPhotoPreview(
    file: File,
    modifier: Modifier = Modifier
) {
    val loadState by produceState<NidPhotoLoadState>(
        initialValue = NidPhotoLoadState.Loading,
        key1 = file.absolutePath
    ) {
        value = withContext(Dispatchers.IO) {
            try {
                if (!file.exists() || file.length() <= 0L) {
                    NidPhotoLoadState.Error
                } else {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(file.absolutePath, bounds)

                    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                        NidPhotoLoadState.Error
                    } else {
                        var sampleSize = 1
                        while (
                            bounds.outWidth / sampleSize > 1600 ||
                            bounds.outHeight / sampleSize > 1600
                        ) {
                            sampleSize *= 2
                        }

                        val decoded = BitmapFactory.decodeFile(
                            file.absolutePath,
                            BitmapFactory.Options().apply { inSampleSize = sampleSize }
                        )

                        if (decoded == null) {
                            NidPhotoLoadState.Error
                        } else {
                            // CameraX may store device orientation in EXIF; apply it for preview.
                            val orientation = ExifInterface(file.absolutePath).getAttributeInt(
                                ExifInterface.TAG_ORIENTATION,
                                ExifInterface.ORIENTATION_NORMAL
                            )
                            val matrix = Matrix()
                            when (orientation) {
                                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(
                                    -1f,
                                    1f
                                )

                                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
                                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
                                ExifInterface.ORIENTATION_TRANSPOSE -> {
                                    matrix.setRotate(90f)
                                    matrix.postScale(-1f, 1f)
                                }

                                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
                                ExifInterface.ORIENTATION_TRANSVERSE -> {
                                    matrix.setRotate(-90f)
                                    matrix.postScale(-1f, 1f)
                                }

                                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(270f)
                            }
                            val oriented = if (!matrix.isIdentity()) {
                                Bitmap.createBitmap(
                                    decoded, 0, 0, decoded.width, decoded.height, matrix, true
                                )
                            } else {
                                decoded
                            }
                            if (oriented !== decoded) decoded.recycle()
                            NidPhotoLoadState.Success(oriented)
                        }
                    }
                }
            } catch (exception: Exception) {
                Log.e(
                    "NID_PREVIEW",
                    "Could not decode captured image: ${file.absolutePath}",
                    exception
                )
                NidPhotoLoadState.Error
            }
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        when (val state = loadState) {
            NidPhotoLoadState.Loading -> CircularProgressIndicator()
            is NidPhotoLoadState.Success -> {
                Image(
                    bitmap = state.bitmap.asImageBitmap(),
                    contentDescription = "Captured NID photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }

            NidPhotoLoadState.Error -> {
                Text(
                    text = "ছবিটি দেখানো যাচ্ছে না। Retake চাপ দিয়ে আবার ছবি তুলুন।",
                    modifier = Modifier.padding(20.dp),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}