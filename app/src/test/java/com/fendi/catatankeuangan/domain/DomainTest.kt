package com.fendi.catatankeuangan.domain

import com.fendi.catatankeuangan.data.Transaction
import com.fendi.catatankeuangan.data.TxType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class DomainTest {

    private fun tx(type: TxType, amount: Long, cat: String, note: String = "", day: LocalDate = LocalDate.of(2026, 12, 1)) =
        Transaction(type = type, amount = amount, category = cat, dateEpochDay = day.toEpochDay(), note = note)

    @Test fun formatRupiah_basic() = assertEquals("Rp 150.000", formatRupiah(150_000))
    @Test fun formatRupiah_zero() = assertEquals("Rp 0", formatRupiah(0))
    @Test fun formatRupiah_billion() = assertEquals("Rp 1.500.000.000", formatRupiah(1_500_000_000))
    @Test fun formatRupiah_negative() = assertEquals("-Rp 5.000", formatRupiah(-5_000))

    @Test fun parseNominal_withDots() = assertEquals(150_000L, parseNominal("150.000"))
    @Test fun parseNominal_plain() = assertEquals(25_000L, parseNominal(" 25000 "))
    @Test fun parseNominal_empty() = assertNull(parseNominal(""))
    @Test fun parseNominal_zero() = assertNull(parseNominal("0"))
    @Test fun parseNominal_letters() = assertNull(parseNominal("abc"))
    @Test fun parseNominal_tooLarge() = assertNull(parseNominal("99999999999999999999"))

    @Test fun summarize_empty() {
        val s = summarize(emptyList())
        assertEquals(0L, s.income)
        assertEquals(0L, s.expense)
        assertEquals(0L, s.balance)
        assertEquals(emptyList<Pair<String, Long>>(), s.expenseByCategory)
    }

    @Test fun summarize_totalsAndCategoriesSortedDesc() {
        val s = summarize(
            listOf(
                tx(TxType.INCOME, 5_000_000, "Gaji"),
                tx(TxType.EXPENSE, 50_000, "Makan"),
                tx(TxType.EXPENSE, 200_000, "Transport"),
                tx(TxType.EXPENSE, 30_000, "Makan"),
            )
        )
        assertEquals(5_000_000L, s.income)
        assertEquals(280_000L, s.expense)
        assertEquals(4_720_000L, s.balance)
        assertEquals(listOf("Transport" to 200_000L, "Makan" to 80_000L), s.expenseByCategory)
        assertEquals(listOf("Gaji" to 5_000_000L), s.incomeByCategory)
    }

    @Test fun csvEscape_plain() = assertEquals("Makan", csvEscape("Makan"))
    @Test fun csvEscape_semicolonAndQuote() = assertEquals("\"a;\"\"b\"\"\"", csvEscape("a;\"b\""))
    @Test fun csvEscape_commaIsPlain() = assertEquals("nasi, ayam", csvEscape("nasi, ayam"))

    @Test fun groupDigits_formats() = assertEquals("1.500.000", groupDigits("1500000"))
    @Test fun groupDigits_capsBelowMax() = assertEquals("999.999.999.999", groupDigits("99999999999999"))
    @Test fun csvEscape_newline() = assertEquals("\"baris1\nbaris2\"", csvEscape("baris1\nbaris2"))

    @Test fun toCsv_headerAndRows() {
        val csv = toCsv(
            listOf(
                tx(TxType.EXPENSE, 50_000, "Makan", "nasi, ayam", LocalDate.of(2026, 12, 5)),
                tx(TxType.INCOME, 1_000_000, "Gaji", day = LocalDate.of(2026, 12, 1)),
            )
        )
        val lines = csv.trimEnd().lines()
        assertEquals("Tanggal;Jenis;Kategori;Nominal;Catatan", lines[0])
        assertEquals("2026-12-05;Pengeluaran;Makan;50000;nasi, ayam", lines[1])
        assertEquals("2026-12-01;Pemasukan;Gaji;1000000;", lines[2])
    }
}
