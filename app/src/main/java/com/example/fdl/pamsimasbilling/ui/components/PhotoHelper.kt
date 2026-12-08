package com.example.fdl.pamsimasbilling.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object PhotoHelper {

    private const val AUTHORITY = "com.example.fdl.pamsimasbilling.fileprovider"

    fun generatePhotoFileName(pelangganId: String, periode: String): String {
        val cleanPeriode = periode.replace("-", "")
        return "${pelangganId}_${cleanPeriode}.jpg"
    }

    fun savePhoto(context: Context, bitmap: Bitmap, pelangganId: String, periode: String): String? {
        return try {
            val dir = context.getExternalFilesDir("meter_photos")
            if (dir != null && !dir.exists()) dir.mkdirs()
            val fileName = generatePhotoFileName(pelangganId, periode)
            val file = File(dir, fileName)
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
            outputStream.flush()
            outputStream.close()
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun loadPhotoBitmap(path: String?): Bitmap? {
        if (path.isNullOrEmpty()) return null
        return try {
            BitmapFactory.decodeFile(path)
        } catch (e: Exception) {
            null
        }
    }

    fun deletePhoto(path: String?) {
        if (!path.isNullOrEmpty()) {
            try {
                File(path).delete()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun sharePhoto(context: Context, path: String?, caption: String): Boolean {
        if (path.isNullOrEmpty()) return false
        return try {
            val file = File(path)
            if (!file.exists()) return false
            val uri = FileProvider.getUriForFile(context, AUTHORITY, file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Foto Meter"))
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}