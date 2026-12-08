package com.example.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

object QrCodeUtil {

    /**
     * Format payload QR Code Posbindu:
     * POSBINDU:<NIK>:<NAMA>
     */
    fun createPayload(nik: String, nama: String): String {
        return "POSBINDU:$nik:$nama"
    }

    /**
     * Ekstrak NIK dari payload QR Code Posbindu
     * Mendukung format POSBINDU:NIK:NAMA atau NIK langsung (16 digit)
     */
    fun parsePayloadNik(payload: String): String? {
        val trimmed = payload.trim()
        if (trimmed.startsWith("POSBINDU:")) {
            val parts = trimmed.split(":")
            if (parts.size >= 2) {
                return parts[1].trim()
            }
        }
        // Jika scan langsung NIK
        if (trimmed.all { it.isDigit() } && (trimmed.length == 16 || trimmed.length in 10..20)) {
            return trimmed
        }
        return null
    }

    /**
     * Generate Bitmap QR Code menggunakan ZXing
     */
    fun generateQrBitmap(content: String, size: Int = 512): Bitmap? {
        return try {
            val writer = QRCodeWriter()
            val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size)
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
            for (x in 0 until size) {
                for (y in 0 until size) {
                    bitmap.setPixel(
                        x,
                        y,
                        if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE
                    )
                }
            }
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Format tampilan NIK dengan spasi agar mudah dibaca:
     * 3201 0156 0775 0001
     */
    fun formatNikSpaced(nik: String): String {
        return nik.chunked(4).joinToString(" ")
    }
}
