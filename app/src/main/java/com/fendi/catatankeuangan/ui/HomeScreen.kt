package com.fendi.catatankeuangan.ui

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fendi.catatankeuangan.data.Transaction
import com.fendi.catatankeuangan.data.TxType
import com.fendi.catatankeuangan.domain.formatRupiah
import com.fendi.catatankeuangan.domain.summarize
import com.fendi.catatankeuangan.export.shareCsv
import com.fendi.catatankeuangan.ui.theme.ExpenseRed
import com.fendi.catatankeuangan.ui.theme.IncomeGreen
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: FinanceViewModel, onAdd: () -> Unit, onEdit: (Long) -> Unit, onReport: () -> Unit) {
    val all by vm.allTransactions.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Diperbarui setiap aplikasi dibuka lagi, agar "Bulan ini" & "Hari ini" tidak basi lewat tengah malam.
    var today by remember { mutableStateOf(LocalDate.now()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { today = LocalDate.now() }

    val total = remember(all) { summarize(all) }
    val thisMonth = remember(all, today) {
        val ym = YearMonth.from(today)
        val start = ym.atDay(1).toEpochDay()
        val end = ym.atEndOfMonth().toEpochDay()
        summarize(all.filter { it.dateEpochDay in start..end })
    }
    val grouped = remember(all) { all.groupBy { it.dateEpochDay } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catatan Keuangan") },
                actions = {
                    IconButton(onClick = onReport) { Icon(Icons.Default.DateRange, "Laporan") }
                    IconButton(onClick = {
                        scope.launch {
                            val list = vm.allForExport()
                            if (list.isEmpty()) {
                                Toast.makeText(context, "Belum ada transaksi untuk diekspor", Toast.LENGTH_SHORT).show()
                            } else {
                                try {
                                    shareCsv(context, list)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Gagal mengekspor: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }) { Icon(Icons.Default.Share, "Ekspor CSV") }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Catat") },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        ) {
            item {
                BalanceCard(
                    balance = total.balance,
                    monthIncome = thisMonth.income,
                    monthExpense = thisMonth.expense,
                )
                Spacer(Modifier.height(16.dp))
            }
            if (all.isEmpty()) {
                item {
                    Text(
                        "Belum ada transaksi.\nTekan tombol \"Catat\" untuk mulai mencatat.",
                        modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            grouped.forEach { (day, txs) ->
                item(key = "h$day") {
                    val dayNet = txs.sumOf { if (it.type == TxType.INCOME) it.amount else -it.amount }
                    Row(
                        Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(dayHeader(day, today), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(formatRupiah(dayNet), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(txs, key = { it.id }) { tx ->
                    TransactionRow(tx, onClick = { onEdit(tx.id) })
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                }
            }
        }
    }
}

@Composable
private fun BalanceCard(balance: Long, monthIncome: Long, monthExpense: Long) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text("Saldo", style = MaterialTheme.typography.labelLarge)
            Text(formatRupiah(balance), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Text("Bulan ini", style = MaterialTheme.typography.labelMedium)
            Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("Pemasukan", style = MaterialTheme.typography.labelSmall)
                    Text(formatRupiah(monthIncome), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                Column(Modifier.weight(1f)) {
                    Text("Pengeluaran", style = MaterialTheme.typography.labelSmall)
                    Text(formatRupiah(monthExpense), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(tx: Transaction, onClick: () -> Unit) {
    val isIncome = tx.type == TxType.INCOME
    val color = if (isIncome) IncomeGreen else ExpenseRed
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(shape = CircleShape, color = color.copy(alpha = 0.15f), modifier = Modifier.size(40.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(tx.category.take(1).uppercase(), color = color, fontWeight = FontWeight.Bold)
            }
        }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(tx.category, style = MaterialTheme.typography.bodyLarge)
            if (tx.note.isNotBlank()) {
                Text(
                    tx.note, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            (if (isIncome) "+" else "-") + formatRupiah(tx.amount),
            color = color, fontWeight = FontWeight.SemiBold,
        )
    }
}
