package com.sepmist.app.data.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class LocalImageStorage(private val context: Context) {

    private val imagesDir: File
        get() = File(context.filesDir, "product_images").apply {
            if (!exists()) mkdirs()
        }

    private val categoryDir: File
        get() = File(context.filesDir, "category_images").apply {
            if (!exists()) mkdirs()
        }

    private val damageDir: File
        get() = File(context.filesDir, "damage_images").apply {
            if (!exists()) mkdirs()
        }

    suspend fun saveImageFromUri(uri: Uri, subFolder: String = "product_images"): String? = withContext(Dispatchers.IO) {
        try {
            val targetDir = when (subFolder) {
                "category_images" -> categoryDir
                "damage_images" -> damageDir
                else -> imagesDir
            }

            val uniqueName = "img_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.jpg"
            val targetFile = File(targetDir, uniqueName)

            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                // Decode bounds first to check dimensions
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                // Stream can only be read once so read bytes first or decode sample
                val bytes = inputStream.readBytes()
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)

                // Calculate inSampleSize for max dimension ~1600px
                val maxDim = 1600
                var sampleSize = 1
                var width = options.outWidth
                var height = options.outHeight

                while (width > maxDim || height > maxDim) {
                    width /= 2
                    height /= 2
                    sampleSize *= 2
                }

                val decodeOptions = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }

                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOptions) ?: return@withContext null

                // Check EXIF orientation
                val rotatedBitmap = try {
                    val exif = ExifInterface(bytes.inputStream())
                    val orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
                    rotateBitmap(bitmap, orientation)
                } catch (e: Exception) {
                    bitmap
                }

                // Compress and write to internal storage
                FileOutputStream(targetFile).use { out ->
                    rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
                    out.flush()
                }

                if (rotatedBitmap != bitmap) {
                    rotatedBitmap.recycle()
                }
                bitmap.recycle()
            }

            // Return relative path from filesDir
            return@withContext "$subFolder/$uniqueName"
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun rotateBitmap(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    fun getFileFromRelativePath(relativePath: String?): File? {
        if (relativePath.isNullOrBlank()) return null
        val file = File(context.filesDir, relativePath)
        return if (file.exists()) file else null
    }

    fun deleteImage(relativePath: String?): Boolean {
        if (relativePath.isNullOrBlank()) return false
        val file = File(context.filesDir, relativePath)
        return if (file.exists()) {
            file.delete()
        } else {
            false
        }
    }

    fun getAllStoredImageFiles(): List<File> {
        val list = mutableListOf<File>()
        imagesDir.listFiles()?.let { list.addAll(it) }
        categoryDir.listFiles()?.let { list.addAll(it) }
        damageDir.listFiles()?.let { list.addAll(it) }
        return list
    }
}
