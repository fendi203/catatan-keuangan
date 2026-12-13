package com.fendi.catatankeuangan.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "categories", indices = [Index(value = ["name", "type"], unique = true)])
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: TxType,
)

val DEFAULT_CATEGORIES: List<Category> =
    listOf("Makan", "Transport", "Belanja", "Tagihan", "Hiburan", "Kesehatan", "Lainnya")
        .map { Category(name = it, type = TxType.EXPENSE) } +
    listOf("Gaji", "Usaha", "Hadiah", "Lainnya")
        .map { Category(name = it, type = TxType.INCOME) }
