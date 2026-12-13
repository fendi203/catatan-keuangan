package com.fendi.catatankeuangan.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Transaction::class, Category::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): FinanceDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "keuangan.db")
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        // Isi kategori bawaan sekali saat database pertama dibuat.
                        DEFAULT_CATEGORIES.forEach {
                            db.execSQL(
                                "INSERT OR IGNORE INTO categories (name, type) VALUES (?, ?)",
                                arrayOf(it.name, it.type.name),
                            )
                        }
                    }
                })
                .build()
                .also { instance = it }
        }
    }
}
