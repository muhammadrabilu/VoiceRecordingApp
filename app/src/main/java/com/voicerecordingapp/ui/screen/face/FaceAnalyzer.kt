package com.voicerecordingapp.ui.screen.face

import android.graphics.Rect
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions

class FaceAnalyzer(
    private val oval: FaceOval,
    private val onFaceStatus: (Boolean, Int) -> Unit,
) : ImageAnalysis.Analyzer {

    val faceDetectorOptions =
        FaceDetectorOptions.Builder().setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE).build()


    val faceDetector = FaceDetection.getClient(faceDetectorOptions)

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(
                mediaImage, imageProxy.imageInfo.rotationDegrees
            )

            faceDetector.process(image).addOnSuccessListener { faces ->
                val validFace = faces.any { face ->
                    isFaceInsideOval(face.boundingBox, oval)
                }
                onFaceStatus(validFace, faces.size)
            }.addOnCompleteListener {
                imageProxy.close()
            }
        } else {
            imageProxy.close()
        }
    }

    private fun isFaceInsideOval(
        faceBounds: Rect, oval: FaceOval
    ): Boolean {
        val faceCenterX = faceBounds.exactCenterX()
        val faceCenterY = faceBounds.exactCenterY()

        val dx = (faceCenterX - oval.centerX) / oval.radiusX
        val dy = (faceCenterY - oval.centerY) / oval.radiusY

        return dx * dx + dy * dy <= 1
    }
}
