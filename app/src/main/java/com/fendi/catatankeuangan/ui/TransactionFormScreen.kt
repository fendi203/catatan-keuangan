package com.fendi.catatankeuangan.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fendi.catatankeuangan.data.Category
import com.fendi.catatankeuangan.data.Transaction
import com.fendi.catatankeuangan.data.TxType
import com.fendi.catatankeuangan.domain.groupDigits
import com.fendi.catatankeuangan.domain.parseNominal
import com.fendi.catatankeuangan.ui.theme.ExpenseRed
import com.fendi.catatankeuangan.ui.theme.IncomeGreen
import java.time.LocalDate

private const val DAY_MS = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionFormScreen(vm: FinanceViewModel, id: Long, onDone: () -> Unit) {
    val categories by vm.categories.collectAsStateWithLifecycle()

    var loaded by rememberSaveable { mutableStateOf(id == 0L) }
    var type by rememberSaveable { mutableStateOf(TxType.EXPENSE) }
    var amountText by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    var epochDay by rememberSaveable { mutableStateOf(LocalDate.now().toEpochDay()) }
    var note by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    var showDate by rememberSaveable { mutableStateOf(false) }
    var showAddCategory by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var categoryToDelete by remember { mutableStateOf<Category?>(null) }

    LaunchedEffect(id) {
        if (id != 0L) {
            val tx = vm.getTransaction(id)
            if (tx != null && !loaded) {
                type = tx.type
                amountText = groupDigits(tx.amount.toString())
                category = tx.category
                epochDay = tx.dateEpochDay
                note = tx.note
            }
            loaded = true
        }
    }

    val typeCategories = categories.filter { it.type == type }
    val accent = if (type == TxType.INCOME) IncomeGreen else ExpenseRed

    fun save() {
        if (saving) return
        val amount = parseNominal(amountText)
        when {
            amount == null -> error = "Isi nominal dengan angka lebih dari 0"
            category.isBlank() -> error = "Pilih kategori"
            else -> {
                saving = true
                vm.save(
                    Transaction(
                        id = id,
                        type = type,
                        amount = amount,
                        category = category,
                        dateEpochDay = epochDay,
                        note = note.trim(),
                    )
                )
                onDone()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (id == 0L) "Catat Transaksi" else "Ubah Transaksi") },
                navigationIcon = {
                    IconButton(onClick = onDone) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") }
                },
                actions = {
                    if (id != 0L) {
                        IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Default.Delete, "Hapus") }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf(TxType.EXPENSE, TxType.INCOME).forEachIndexed { i, t ->
                    SegmentedButton(
                        selected = type == t,
                        onClick = {
                            if (type != t) {
                                type = t
                                category = ""
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(i, 2),
                    ) { Text(t.label) }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Kursor selalu di akhir agar titik pemisah ribuan tidak mengacak posisi ketik.
            OutlinedTextField(
                value = TextFieldValue(amountText, TextRange(amountText.length)),
                onValueChange = {
                    amountText = groupDigits(it.text)
                    error = null
                },
                label = { Text("Nominal") },
                prefix = { Text("Rp ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = MaterialTheme.typography.headlineSmall.copy(color = accent, fontWeight = FontWeight.SemiBold),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(20.dp))
            Text("Kategori", style = MaterialTheme.typography.labelLarge)
            Text(
                "Tekan lama kategori untuk menghapusnya",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                typeCategories.forEach { c ->
                    CategoryChip(
                        text = c.name,
                        selected = c.name == category,
                        accent = accent,
                        onClick = { category = c.name; error = null },
                        onLongClick = { categoryToDelete = c },
                    )
                }
                // Kategori transaksi lama yang sudah dihapus tetap tampil agar bisa disimpan ulang.
                if (category.isNotBlank() && typeCategories.none { it.name == category }) {
                    CategoryChip(category, selected = true, accent = accent, onClick = {}, onLongClick = {})
                }
                CategoryChip("+ Kategori", selected = false, accent = accent, onClick = { showAddCategory = true }, onLongClick = {})
            }

            Spacer(Modifier.height(20.dp))
            OutlinedButton(onClick = { showDate = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.DateRange, null)
                Spacer(Modifier.padding(4.dp))
                Text(dayHeader(epochDay))
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(200) },
                label = { Text("Catatan (opsional)") },
                modifier = Modifier.fillMaxWidth(),
            )

            if (error != null) {
                Spacer(Modifier.height(12.dp))
                Text(error!!, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(24.dp))
            Button(onClick = { save() }, enabled = loaded && !saving, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Simpan", fontSize = 16.sp)
            }
        }
    }

    if (showDate) {
        val state = rememberDatePickerState(initialSelectedDateMillis = epochDay * DAY_MS)
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { epochDay = Math.floorDiv(it, DAY_MS) }
                    showDate = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("Batal") } },
        ) { DatePicker(state = state) }
    }

    if (showAddCategory) {
        var name by rememberSaveable { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddCategory = false },
            title = { Text("Kategori ${type.label} baru") },
            text = {
                OutlinedTextField(value = name, onValueChange = { name = it.take(30) }, singleLine = true, label = { Text("Nama kategori") })
            },
            confirmButton = {
                TextButton(enabled = name.isNotBlank(), onClick = {
                    vm.addCategory(name, type)
                    category = name.trim()
                    showAddCategory = false
                }) { Text("Tambah") }
            },
            dismissButton = { TextButton(onClick = { showAddCategory = false }) { Text("Batal") } },
        )
    }

    categoryToDelete?.let { c ->
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text("Hapus kategori \"${c.name}\"?") },
            text = { Text("Transaksi lama dengan kategori ini tetap tersimpan.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteCategory(c)
                    if (category == c.name) category = ""
                    categoryToDelete = null
                }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { categoryToDelete = null }) { Text("Batal") } },
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Hapus transaksi ini?") },
            confirmButton = {
                TextButton(onClick = {
                    vm.delete(id)
                    confirmDelete = false
                    onDone()
                }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Batal") } },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CategoryChip(
    text: String,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) accent else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) { Text(text) }
    }
}
