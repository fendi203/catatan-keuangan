package com.fendi.catatankeuangan.domain

import com.fendi.catatankeuangan.data.Transaction
import java.time.LocalDate

/** Escape satu sel CSV (RFC 4180). */
fun csvEscape(s: String): String =
    if (s.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) "\"" + s.replace("\"", "\"\"") + "\""
    else s

/** Ekspor transaksi ke CSV yang bisa dibuka di Excel/Google Sheets. */
fun toCsv(list: List<Transaction>): String = buildString {
    append("Tanggal,Jenis,Kategori,Nominal,Catatan\n")
    for (t in list) {
        append(LocalDate.ofEpochDay(t.dateEpochDay)).append(',')
        append(t.type.label).append(',')
        append(csvEscape(t.category)).append(',')
        append(t.amount).append(',')
        append(csvEscape(t.note)).append('\n')
    }
}
