package com.babyfood.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.IOException
import java.io.InputStream

class ImageLoader(private val context: Context) {

    fun loadImageFromAssets(path: String): ImageBitmap? {
        return try {
            val inputStream: InputStream = context.assets.open(path)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            bitmap.asImageBitmap()
        } catch (e: IOException) {
            null
        }
    }

    fun loadBitmapFromAssets(path: String): Bitmap? {
        return try {
            val inputStream: InputStream = context.assets.open(path)
            BitmapFactory.decodeStream(inputStream)
        } catch (e: IOException) {
            null
        }
    }

    fun imageExists(path: String): Boolean {
        return try {
            context.assets.open(path).use { true }
        } catch (e: IOException) {
            false
        }
    }
}
