package com.fendi.catatankeuangan.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class TxType(val label: String) {
    INCOME("Pemasukan"),
    EXPENSE("Pengeluaran"),
}

/**
 * Satu transaksi. Kategori disimpan sebagai teks (bukan foreign key) supaya
 * transaksi lama tetap utuh walau kategorinya dihapus.
 */
@Entity(tableName = "transactions", indices = [Index("dateEpochDay")])
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TxType,
    val amount: Long,
    val category: String,
    val dateEpochDay: Long,
    val note: String = "",
)
