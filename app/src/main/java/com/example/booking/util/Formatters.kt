package com.example.booking.util

import java.text.NumberFormat
import java.util.Locale

private val localeId = Locale("in", "ID")

/**
 * Format angka menjadi Rupiah tanpa pecahan sesuai SRS 6.3 (contoh: Rp50.000).
 */
fun formatRupiah(nominal: Int): String {
    val formatter = NumberFormat.getCurrencyInstance(localeId)
    formatter.maximumFractionDigits = 0
    return formatter.format(nominal).replace(",00", "")
}

/**
 * Format tanggal YYYY-MM-DD ke bentuk ringkas Indonesia (contoh: 28 Des 2026).
 */
fun formatTanggalIndo(isoDate: String?): String {
    if (isoDate.isNullOrBlank()) return "-"
    val parts = isoDate.take(10).split("-")
    if (parts.size != 3) return isoDate
    val bulan = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )
    val mIndex = parts[1].toIntOrNull()?.minus(1) ?: return isoDate
    val namaBulan = bulan.getOrNull(mIndex) ?: parts[1]
    return "${parts[2].trimStart('0').ifEmpty { "0" }} $namaBulan ${parts[0]}"
}

/**
 * Potong HH:mm:ss menjadi HH:mm WIB.
 */
fun formatJam(time: String?): String {
    if (time.isNullOrBlank()) return "-"
    return time.take(5)
}
