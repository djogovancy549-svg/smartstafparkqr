package com.example.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val indonesiaLocale = Locale("id", "ID")
    private val currencyFormat = NumberFormat.getNumberInstance(indonesiaLocale)
    private val timeFormat = SimpleDateFormat("HH:mm:ss", indonesiaLocale)
    private val dateTimeFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", indonesiaLocale)

    fun rupiah(amount: Long?): String {
        val value = amount ?: 0L
        return "Rp ${currencyFormat.format(value)}"
    }

    fun coordinates(lat: Double?, lng: Double?): String {
        if (lat == null || lng == null) return "Menunggu GPS..."
        return String.format(Locale.US, "%.6f, %.6f", lat, lng)
    }

    fun time(millis: Long): String = timeFormat.format(Date(millis))

    fun dateTime(millis: Long): String = dateTimeFormat.format(Date(millis))
}

object QrBitmapGenerator {
    fun generate(content: String, sizePx: Int = 360): Bitmap? {
        if (content.isBlank()) return null
        return try {
            val hints = mapOf(
                EncodeHintType.MARGIN to 1,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            val bitMatrix = QRCodeWriter().encode(
                content,
                BarcodeFormat.QR_CODE,
                sizePx,
                sizePx,
                hints
            )
            val width = bitMatrix.width
            val height = bitMatrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (bitMatrix[x, y]) Color.parseColor("#0F172A") else Color.WHITE
                }
            }
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }
        } catch (_: Exception) {
            null
        }
    }
}
