package com.shadowamitendu.simpleattendance.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID
import kotlin.coroutines.resume

data class FaceFocusResult(
    val userScale: Float,
    val panOffsetX: Float,
    val panOffsetY: Float
)

object ImageUtils {

    /**
     * Checks if the device has a system handler for cropping (Google Photos, Samsung Gallery, etc.).
     */
    fun isSystemCropAvailable(context: Context): Boolean {
        return try {
            val intent = android.content.Intent("com.android.camera.action.CROP").apply {
                type = "image/*"
            }
            val list = context.packageManager.queryIntentActivities(intent, 0)
            list.isNotEmpty()
        } catch (e: Throwable) {
            false
        }
    }

    /**
     * Safely opens an InputStream for any URI type (content://, file://, or plain filesystem path).
     */
    fun openStream(context: Context, uri: Uri): InputStream? {
        val scheme = uri.scheme
        if (scheme == null || scheme == "file") {
            val path = uri.path ?: uri.toString()
            val file = File(path)
            if (file.exists()) {
                return try {
                    FileInputStream(file)
                } catch (e: Throwable) {
                    null
                }
            }
        }
        return try {
            context.contentResolver.openInputStream(uri)
        } catch (e: Throwable) {
            // Fallback for file path
            try {
                val path = uri.path
                if (path != null) {
                    val f = File(path)
                    if (f.exists()) FileInputStream(f) else null
                } else null
            } catch (e2: Throwable) {
                null
            }
        }
    }

    /**
     * Loads a Bitmap from a URI (content:// or file://), automatically corrects EXIF rotation,
     * downsamples safely to prevent OutOfMemoryError, and handles any Throwable.
     */
    fun loadBitmapFromUri(context: Context, uri: Uri, maxDimension: Int = 1024): Bitmap? {
        return try {
            // 1. Read EXIF Orientation
            var rotationDegrees = 0
            try {
                openStream(context, uri)?.use { stream ->
                    val exif = ExifInterface(stream)
                    rotationDegrees = when (exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270
                        else -> 0
                    }
                }
            } catch (e: Throwable) {
                e.printStackTrace()
            }

            // 2. Decode bounds for downsampling
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            openStream(context, uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, options)
            }

            if (options.outWidth <= 0 || options.outHeight <= 0) {
                return null
            }

            // Calculate inSampleSize so neither dimension exceeds maxDimension
            var inSampleSize = 1
            val halfHeight = options.outHeight / 2
            val halfWidth = options.outWidth / 2
            while ((halfHeight / inSampleSize) >= maxDimension || (halfWidth / inSampleSize) >= maxDimension) {
                inSampleSize *= 2
            }

            // 3. Decode sampled bitmap safely
            val finalOptions = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decodedBitmap = openStream(context, uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, finalOptions)
            } ?: return null

            // 4. Correct EXIF rotation
            if (rotationDegrees != 0) {
                val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
                val rotated = Bitmap.createBitmap(
                    decodedBitmap,
                    0,
                    0,
                    decodedBitmap.width,
                    decodedBitmap.height,
                    matrix,
                    true
                )
                if (rotated != decodedBitmap && !decodedBitmap.isRecycled) {
                    decodedBitmap.recycle()
                }
                rotated
            } else {
                decodedBitmap
            }
        } catch (e: Throwable) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Automatically detects human faces in [bitmap] using Google ML Kit and calculates
     * the optimal zoom level and pan offset to frame the headshot within [cropSizePx].
     */
    suspend fun detectFaceFocus(
        bitmap: Bitmap,
        cropSizePx: Float,
        userRotation: Int = 0
    ): FaceFocusResult? = withContext(Dispatchers.Default) {
        if (bitmap.isRecycled) return@withContext null

        try {
            val options = FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
                .setMinFaceSize(0.12f)
                .build()
            val detector = FaceDetection.getClient(options)
            val inputImage = InputImage.fromBitmap(bitmap, userRotation)

            kotlin.coroutines.suspendCoroutine { cont ->
                detector.process(inputImage)
                    .addOnSuccessListener { faces ->
                        try {
                            if (faces.isNotEmpty()) {
                                // Pick the most prominent / largest face
                                val face = faces.maxByOrNull { it.boundingBox.width() * it.boundingBox.height() } ?: faces[0]
                                val bounds = face.boundingBox

                                val isQuarterTurn = (userRotation % 180 != 0)
                                val effW = if (isQuarterTurn) bitmap.height.toFloat() else bitmap.width.toFloat()
                                val effH = if (isQuarterTurn) bitmap.width.toFloat() else bitmap.height.toFloat()

                                val faceCenterX = bounds.centerX().toFloat()
                                val faceCenterY = bounds.centerY().toFloat() + (bounds.height() * 0.1f)
                                val faceDim = maxOf(bounds.width().toFloat(), bounds.height().toFloat()).coerceAtLeast(40f)

                                val baseScale = maxOf(cropSizePx / effW, cropSizePx / effH)

                                // Head/face should fill ~52% of the crop circle
                                val desiredTotalScale = (cropSizePx * 0.52f) / faceDim
                                val targetUserScale = (desiredTotalScale / baseScale).coerceIn(1.1f, 3.2f)
                                val totalScale = baseScale * targetUserScale

                                val maxPanX = (effW * totalScale - cropSizePx) / 2f
                                val maxPanY = (effH * totalScale - cropSizePx) / 2f

                                val panX = ((effW / 2f) - faceCenterX) * totalScale
                                val panY = ((effH / 2f) - faceCenterY) * totalScale

                                val clampedPanX = panX.coerceIn(-maxPanX, maxPanX)
                                val clampedPanY = panY.coerceIn(-maxPanY, maxPanY)

                                cont.resume(
                                    FaceFocusResult(
                                        userScale = targetUserScale,
                                        panOffsetX = clampedPanX,
                                        panOffsetY = clampedPanY
                                    )
                                )
                            } else {
                                cont.resume(null)
                            }
                        } catch (e: Throwable) {
                            e.printStackTrace()
                            cont.resume(null)
                        }
                    }
                    .addOnFailureListener { e ->
                        e.printStackTrace()
                        cont.resume(null)
                    }
            }
        } catch (e: Throwable) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Crops the specified square region from [sourceBitmap], applies optional extra rotation,
     * scales to [outputSize] x [outputSize] (default 512px), and saves as JPEG in app storage.
     */
    fun cropAndSaveBitmap(
        context: Context,
        sourceBitmap: Bitmap,
        cropX: Int,
        cropY: Int,
        cropWidth: Int,
        cropHeight: Int,
        userRotationDegrees: Int = 0,
        outputSize: Int = 512
    ): String? {
        return try {
            val safeX = cropX.coerceIn(0, (sourceBitmap.width - 1).coerceAtLeast(0))
            val safeY = cropY.coerceIn(0, (sourceBitmap.height - 1).coerceAtLeast(0))
            val safeW = cropWidth.coerceIn(1, sourceBitmap.width - safeX)
            val safeH = cropHeight.coerceIn(1, sourceBitmap.height - safeY)

            val matrix = Matrix()
            if (userRotationDegrees % 360 != 0) {
                matrix.postRotate(userRotationDegrees.toFloat())
            }

            // 1. Crop sub-bitmap
            val croppedBitmap = Bitmap.createBitmap(
                sourceBitmap,
                safeX,
                safeY,
                safeW,
                safeH,
                matrix,
                true
            )

            // 2. Scale to standard profile resolution
            val finalBitmap = if (croppedBitmap.width != outputSize || croppedBitmap.height != outputSize) {
                val scaled = Bitmap.createScaledBitmap(croppedBitmap, outputSize, outputSize, true)
                if (scaled != croppedBitmap && !croppedBitmap.isRecycled) {
                    croppedBitmap.recycle()
                }
                scaled
            } else {
                croppedBitmap
            }

            // 3. Save to internal storage
            val fileName = "profile_${UUID.randomUUID()}.jpg"
            val file = File(context.filesDir, fileName)
            FileOutputStream(file).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
                out.flush()
            }
            if (!finalBitmap.isRecycled) {
                finalBitmap.recycle()
            }

            file.absolutePath
        } catch (e: Throwable) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Resizes, fixes EXIF rotation, and saves an image from a content URI to internal storage.
     * Returns the absolute file path, or null on failure.
     */
    fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
        val bitmap = loadBitmapFromUri(context, uri, maxDimension = 512) ?: return null
        return try {
            val fileName = "profile_${UUID.randomUUID()}.jpg"
            val file = File(context.filesDir, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
                out.flush()
            }
            if (!bitmap.isRecycled) {
                bitmap.recycle()
            }
            file.absolutePath
        } catch (e: Throwable) {
            e.printStackTrace()
            null
        }
    }
}
