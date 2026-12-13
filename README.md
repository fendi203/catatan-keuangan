# Catatan Keuangan

Aplikasi Android sederhana untuk mencatat keuangan pribadi. Offline, tanpa login, data tersimpan di HP.

## Fitur
- Saldo total serta pemasukan dan pengeluaran bulan ini
- Catat pemasukan/pengeluaran: nominal, kategori, tanggal, catatan
- Ketuk transaksi untuk mengubah atau menghapus
- Kategori bawaan, bisa ditambah (tekan lama untuk menghapus)
- Laporan bulanan dengan diagram per kategori
- Ekspor ke CSV (bisa dibuka di Excel / Google Sheets)

## Mengunduh APK
1. Buka halaman **Releases** repo ini dari HP: https://github.com/fendi203/catatan-keuangan/releases/latest
2. Ketuk **catatan-keuangan.apk** untuk mengunduh.
3. Buka file itu. Jika muncul peringatan, izinkan "Instal dari sumber tidak dikenal".

Setiap perubahan kode otomatis menghasilkan rilis baru.

Butuh Android 7.0 atau lebih baru.

## Build sendiri
```
./gradlew assembleRelease
```
APK ada di `app/build/outputs/apk/release/app-release.apk`.
