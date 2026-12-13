package com.fendi.catatankeuangan.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fendi.catatankeuangan.data.AppDatabase
import com.fendi.catatankeuangan.data.Category
import com.fendi.catatankeuangan.data.Transaction
import com.fendi.catatankeuangan.data.TxType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class FinanceViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).dao()

    val allTransactions: StateFlow<List<Transaction>> =
        dao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val categories: StateFlow<List<Category>> =
        dao.observeCategories().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val reportMonth = MutableStateFlow(YearMonth.now())

    val reportTransactions: StateFlow<List<Transaction>> = reportMonth
        .flatMapLatest { ym -> dao.observeRange(ym.atDay(1).toEpochDay(), ym.atEndOfMonth().toEpochDay()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun resetReportMonth() {
        reportMonth.value = YearMonth.now()
    }

    fun shiftReportMonth(months: Long) {
        reportMonth.value = reportMonth.value.plusMonths(months)
    }

    suspend fun getTransaction(id: Long): Transaction? = dao.getById(id)

    suspend fun allForExport(): List<Transaction> = dao.getAll()

    fun save(tx: Transaction) = viewModelScope.launch { dao.upsert(tx) }

    fun delete(id: Long) = viewModelScope.launch { dao.deleteById(id) }

    fun addCategory(name: String, type: TxType) = viewModelScope.launch {
        val clean = name.trim()
        if (clean.isNotEmpty()) dao.insertCategories(listOf(Category(name = clean, type = type)))
    }

    fun deleteCategory(category: Category) = viewModelScope.launch { dao.deleteCategory(category) }
}
