# Catatan Keuangan — Desain Singkat

**Tujuan:** aplikasi Android (APK) untuk mencatat keuangan pribadi, offline, tanpa login.

## Fitur
- Layar utama: saldo, ringkasan pemasukan/pengeluaran bulan ini, daftar transaksi dikelompokkan per tanggal.
- Tombol + : tambah transaksi (Pemasukan/Pengeluaran, nominal Rupiah, kategori, tanggal, catatan).
- Ketuk transaksi untuk edit/hapus.
- Kategori bawaan + bisa tambah sendiri.
- Laporan: pilih bulan, total per kategori + diagram lingkaran.
- Ekspor CSV (dibagikan lewat share sheet Android).
- Bahasa Indonesia, Android 7+ (minSdk 24).

## Non-goal
Sinkronisasi cloud, multi-pengguna, login.

## Pendekatan
- Dipilih: Kotlin + Jetpack Compose + Room (SQLite lokal). Standar Android modern.
- Ditolak: Flutter/React Native (tidak perlu lintas platform), WebView/PWA (user minta APK native).
- Build: GitHub Actions (dl.google.com diblokir di sesi ini), APK debug diunggah sebagai artifact.
