package com.voicerecordingapp.ui.screen.face

import android.graphics.Rect
import android.view.View
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.serialization.Serializable
import java.util.concurrent.Executors

@Serializable
object FaceDetectionDestination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaceDetectionScreen(onBackClick: () -> Unit) {
    var faceCount by remember { mutableStateOf(0) }

    var faceInside by remember { mutableStateOf(false) }


    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .safeContentPadding()
    ) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()

        val oval = remember {
            FaceOval(
                centerX = width / 2f,
                centerY = height / 2.2f,
                radiusX = width * 0.35f,
                radiusY = height * 0.25f
            )
        }

        FaceDetectionCamera(
            oval = oval, onFaceInside = { inside, face ->
                faceInside = inside
                faceCount = face
            })



        FaceOvalOverlay(
            modifier = Modifier.fillMaxSize(),
            ovalColor = if (faceCount <= 0) Color.White else Color.Green,
            oval = oval
        )
        if (!faceInside) {

            Surface(
                color = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
            ) {
                Text(
                    text = if (faceCount <= 0) "No Face Detected. \n Position your face within the oval" else "A Face detected",
                    color = if (faceCount <= 0) Color.Red else Color.Green,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }

        }

    }


}

@Composable
private fun FaceDetectionCamera(
    oval: FaceOval, onFaceInside: (Boolean, Int) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        modifier = Modifier.fillMaxSize(), factory = {
            PreviewView(it).apply {
                setLayerType(View.LAYER_TYPE_HARDWARE, null)
            }
        }) { previewView ->
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }

            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()

            analysis.setAnalyzer(
                Executors.newSingleThreadExecutor(), FaceAnalyzer(oval, onFaceInside)
            )

            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner, CameraSelector.DEFAULT_FRONT_CAMERA, preview, analysis
            )
        }, ContextCompat.getMainExecutor(context))
    }
}


@Composable
private fun FaceOvalOverlay(
    modifier: Modifier = Modifier, ovalColor: Color, oval: FaceOval
) {

    Canvas(modifier = modifier) {
        // Dark overlay
        drawRect(
            color = Color.Black.copy(alpha = 0.6f)
        )

        // Cut out oval
        drawOval(
            color = Color.Transparent, topLeft = Offset(
                oval.centerX - oval.radiusX, oval.centerY - oval.radiusY
            ), size = Size(oval.radiusX * 2, oval.radiusY * 2), blendMode = BlendMode.Clear
        )

        // Oval border
        drawOval(
            color = ovalColor, style = Stroke(width = 4.dp.toPx()), topLeft = Offset(
                oval.centerX - oval.radiusX, oval.centerY - oval.radiusY
            ), size = Size(oval.radiusX * 2, oval.radiusY * 2)
        )
    }
}

