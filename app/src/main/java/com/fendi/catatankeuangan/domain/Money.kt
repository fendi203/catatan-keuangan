package com.fendi.catatankeuangan.domain

import kotlin.math.abs

/** Format rupiah gaya Indonesia: 150000 -> "Rp 150.000". */
fun formatRupiah(value: Long): String {
    val digits = abs(value).toString()
    val grouped = digits.reversed().chunked(3).joinToString(".").reversed()
    return (if (value < 0) "-" else "") + "Rp " + grouped
}

/** Batas wajar satu transaksi: 1 triliun rupiah. */
const val MAX_NOMINAL = 1_000_000_000_000L

/**
 * Ubah input pengguna ("150.000", "25000") jadi rupiah.
 * Mengembalikan null jika kosong, nol, bukan angka, atau di atas [MAX_NOMINAL].
 */
fun parseNominal(input: String): Long? {
    val cleaned = input.trim().replace(".", "").replace(",", "").replace(" ", "")
    if (cleaned.isEmpty() || cleaned.length > 13 || !cleaned.all { it.isDigit() }) return null
    val v = cleaned.toLong()
    return if (v in 1..MAX_NOMINAL) v else null
}

/** Format angka untuk kolom input saat diketik: "150000" -> "150.000". Maksimal 12 digit (< 1 triliun). */
fun groupDigits(input: String): String {
    val digits = input.filter { it.isDigit() }.trimStart('0').take(12)
    if (digits.isEmpty()) return ""
    return digits.reversed().chunked(3).joinToString(".").reversed()
}
