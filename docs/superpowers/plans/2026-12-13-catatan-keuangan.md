# Catatan Keuangan Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** APK Android pencatatan keuangan pribadi, offline, Bahasa Indonesia.

**Architecture:** Satu modul `app`. Room menyimpan transaksi & kategori; satu `FinanceViewModel` membuka Flow ke UI Compose dengan navigasi 3 layar (Beranda, Form, Laporan). Logika murni (format Rupiah, ringkasan, CSV) dipisah ke `domain/` agar bisa diuji JVM unit test.

**Tech Stack:** Kotlin 2.0, AGP 8.7, Compose BOM, Material3, Room (KSP), Navigation Compose, JUnit4. Build & test di GitHub Actions.

**Spec:** `docs/superpowers/specs/2026-12-13-catatan-keuangan-design.md`

## Global Constraints
- minSdk 24, targetSdk 35, applicationId `com.fendi.catatankeuangan`.
- Semua teks UI Bahasa Indonesia. Nominal disimpan sebagai `Long` rupiah (tanpa desimal), ditampilkan `Rp 150.000`.
- Tanpa izin internet, tanpa login.
- Tidak ada Android SDK lokal: verifikasi = workflow GitHub Actions hijau (`./gradlew testDebugUnitTest assembleDebug`).

## Review Focus
- Nominal kosong / 0 / bukan angka → tombol Simpan tidak menyimpan, tampil pesan. (Test: `parseNominal` di Task 2.)
- Nominal besar (≥ 1 miliar) → format benar, tanpa overflow. (Test Task 2.)
- Catatan berisi koma, kutip, atau baris baru → CSV tetap valid. (Test `csvEscape` Task 2.)
- Bulan tanpa transaksi → laporan menampilkan "Belum ada transaksi", tidak crash. (Test `summarize` list kosong Task 2.)
- Menghapus kategori yang dipakai transaksi → transaksi tetap tampil (kategori disimpan sebagai nama teks). (Desain Task 3.)

---

### Task 1: Kerangka proyek + CI
**Files:** `settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `gradle.properties`, gradle wrapper, `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `.github/workflows/build.yml`, ikon adaptif.
- [ ] Buat proyek dan `MainActivity` Compose kosong.
- [ ] Workflow: JDK 17, `android-actions/setup-android`, jalankan `./gradlew testDebugUnitTest assembleDebug`, unggah `app-debug.apk` sebagai artifact `catatan-keuangan-apk`.
- [ ] Commit.

### Task 2: Domain murni (TDD)
**Files:** `app/src/main/java/com/fendi/catatankeuangan/domain/{Money.kt,Summary.kt,Csv.kt}`, test `app/src/test/java/.../domain/DomainTest.kt`
**Produces:** `formatRupiah(v: Long): String`, `parseNominal(s: String): Long?`, `data class Summary(income: Long, expense: Long, byCategory: List<Pair<String, Long>>)`, `summarize(list: List<Transaction>): Summary`, `toCsv(list: List<Transaction>): String`, `csvEscape(s: String): String`.
- [ ] Test: `formatRupiah(150000)=="Rp 150.000"`, `formatRupiah(1_500_000_000)=="Rp 1.500.000.000"`, `formatRupiah(-5000)=="-Rp 5.000"`; `parseNominal("150.000")==150000`, `parseNominal("")==null`, `parseNominal("0")==null`, `parseNominal("abc")==null`; `summarize(emptyList())` semua 0; `csvEscape("a,\"b\"")=="\"a,\"\"b\"\"\""`; header CSV `Tanggal,Jenis,Kategori,Nominal,Catatan`.
- [ ] Implementasi sampai lulus (dikonfirmasi di CI). Commit.

### Task 3: Data Room
**Files:** `data/{Transaction.kt,Category.kt,FinanceDao.kt,AppDatabase.kt,Repository.kt}`
**Produces:** `Transaction(id: Long=0, type: TxType, amount: Long, category: String, dateEpochDay: Long, note: String)`, `enum TxType { INCOME, EXPENSE }`, `Category(id, name, type)`; DAO: `observeAll(): Flow<List<Transaction>>`, `observeMonth(start: Long, end: Long)`, `upsert`, `delete`, `observeCategories()`, `insertCategory`, `deleteCategory`. Kategori bawaan di-seed saat DB dibuat: Pengeluaran {Makan, Transport, Belanja, Tagihan, Hiburan, Kesehatan, Lainnya}, Pemasukan {Gaji, Usaha, Hadiah, Lainnya}.
- [ ] Implementasi. Commit.

### Task 4: UI
**Files:** `ui/{FinanceViewModel.kt,HomeScreen.kt,TransactionFormScreen.kt,ReportScreen.kt,PieChart.kt,Nav.kt,theme/Theme.kt}`, `export/CsvExporter.kt` (FileProvider + share intent), `res/xml/file_paths.xml`.
- [ ] Beranda: kartu saldo, pemasukan & pengeluaran bulan ini, list per tanggal, FAB +, ikon Laporan & Ekspor.
- [ ] Form: toggle jenis, nominal (keyboard angka), dropdown kategori + "Tambah kategori", date picker, catatan; Simpan/Hapus.
- [ ] Laporan: pemilih bulan ◀ ▶, diagram lingkaran Canvas, daftar total per kategori; kosong → "Belum ada transaksi".
- [ ] CI hijau, APK terunggah. Commit.
