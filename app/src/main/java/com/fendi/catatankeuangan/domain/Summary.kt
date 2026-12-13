package com.fendi.catatankeuangan.domain

import com.fendi.catatankeuangan.data.Transaction
import com.fendi.catatankeuangan.data.TxType

data class Summary(
    val income: Long,
    val expense: Long,
    val incomeByCategory: List<Pair<String, Long>>,
    val expenseByCategory: List<Pair<String, Long>>,
) {
    val balance: Long get() = income - expense
}

/** Total pemasukan/pengeluaran dan rincian per kategori (terbesar dulu). */
fun summarize(list: List<Transaction>): Summary {
    fun byCat(type: TxType) = list.asSequence()
        .filter { it.type == type }
        .groupBy({ it.category }, { it.amount })
        .map { (k, v) -> k to v.sum() }
        .sortedByDescending { it.second }

    val inc = byCat(TxType.INCOME)
    val exp = byCat(TxType.EXPENSE)
    return Summary(inc.sumOf { it.second }, exp.sumOf { it.second }, inc, exp)
}
