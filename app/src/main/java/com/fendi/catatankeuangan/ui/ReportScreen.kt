package com.fendi.catatankeuangan.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fendi.catatankeuangan.data.TxType
import com.fendi.catatankeuangan.domain.formatRupiah
import com.fendi.catatankeuangan.domain.summarize
import com.fendi.catatankeuangan.ui.theme.ChartColors
import com.fendi.catatankeuangan.ui.theme.ExpenseRed
import com.fendi.catatankeuangan.ui.theme.IncomeGreen
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(vm: FinanceViewModel, onBack: () -> Unit) {
    val month by vm.reportMonth.collectAsStateWithLifecycle()
    val txs by vm.reportTransactions.collectAsStateWithLifecycle()
    var type by rememberSaveable { mutableStateOf(TxType.EXPENSE) }

    val summary = remember(txs) { summarize(txs) }
    val rows = if (type == TxType.EXPENSE) summary.expenseByCategory else summary.incomeByCategory
    val rowsTotal = rows.sumOf { it.second }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Laporan") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { vm.shiftReportMonth(-1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Bulan sebelumnya")
                    }
                    Text(
                        monthLabel(month), modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    IconButton(onClick = { vm.shiftReportMonth(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Bulan berikutnya")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Stat("Pemasukan", summary.income, IncomeGreen)
                    Stat("Pengeluaran", summary.expense, ExpenseRed)
                    Stat("Selisih", summary.balance, MaterialTheme.colorScheme.onSurface)
                }
                Spacer(Modifier.height(16.dp))
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    listOf(TxType.EXPENSE, TxType.INCOME).forEachIndexed { i, t ->
                        SegmentedButton(
                            selected = type == t, onClick = { type = t },
                            shape = SegmentedButtonDefaults.itemShape(i, 2),
                        ) { Text(t.label) }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            if (rows.isEmpty()) {
                item {
                    Text(
                        "Belum ada transaksi ${type.label.lowercase()} di bulan ini.",
                        modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                item {
                    Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                        DonutChart(
                            slices = rows.mapIndexed { i, r -> r.second to colorAt(i) },
                            modifier = Modifier.size(200.dp),
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Total", style = MaterialTheme.typography.labelMedium)
                            Text(formatRupiah(rowsTotal), fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
                itemsIndexed(rows) { i, (name, value) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(12.dp).background(colorAt(i), CircleShape))
                        Text(name, Modifier.weight(1f).padding(horizontal = 12.dp))
                        Text(
                            percent(value, rowsTotal), color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 12.dp),
                        )
                        Text(formatRupiah(value), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

private fun colorAt(i: Int) = ChartColors[i % ChartColors.size]

private fun percent(part: Long, total: Long): String =
    if (total == 0L) "0%" else String.format(Locale.US, "%.0f%%", part * 100.0 / total)

@Composable
private fun Stat(label: String, value: Long, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(formatRupiah(value), color = color, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
    }
}
