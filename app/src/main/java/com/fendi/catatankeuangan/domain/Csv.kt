package com.fendi.catatankeuangan.domain

import com.fendi.catatankeuangan.data.Transaction
import java.time.LocalDate

/** Pemisah kolom: titik koma, sesuai Excel dengan pengaturan wilayah Indonesia. */
const val CSV_SEP = ';'

/** Escape satu sel CSV (RFC 4180, dengan pemisah [CSV_SEP]). */
fun csvEscape(s: String): String =
    if (s.any { it == CSV_SEP || it == '"' || it == '\n' || it == '\r' }) "\"" + s.replace("\"", "\"\"") + "\""
    else s

/** Ekspor transaksi ke CSV yang bisa dibuka di Excel/Google Sheets. */
fun toCsv(list: List<Transaction>): String = buildString {
    append(listOf("Tanggal", "Jenis", "Kategori", "Nominal", "Catatan").joinToString(CSV_SEP.toString())).append('\n')
    for (t in list) {
        append(LocalDate.ofEpochDay(t.dateEpochDay)).append(CSV_SEP)
        append(t.type.label).append(CSV_SEP)
        append(csvEscape(t.category)).append(CSV_SEP)
        append(t.amount).append(CSV_SEP)
        append(csvEscape(t.note)).append('\n')
    }
}
