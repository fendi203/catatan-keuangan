package com.fendi.catatankeuangan.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.fendi.catatankeuangan.data.Transaction
import com.fendi.catatankeuangan.domain.toCsv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

/** Tulis CSV ke cache lalu buka menu "Bagikan" Android (WhatsApp, Drive, Email, dll). */
suspend fun shareCsv(context: Context, list: List<Transaction>) {
    val file = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val f = File(dir, "catatan-keuangan-${LocalDate.now()}.csv")
        // BOM agar Excel membaca UTF-8 dengan benar.
        f.writeText("﻿" + toCsv(list), Charsets.UTF_8)
        f
    }
    val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "Catatan Keuangan")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Ekspor CSV"))
}
