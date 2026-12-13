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
1. Buka tab **Actions** di repo ini.
2. Pilih build teratas yang bertanda ✅ hijau.
3. Di bagian **Artifacts**, unduh **catatan-keuangan-apk** (berbentuk .zip).
4. Ekstrak zip-nya, lalu kirim `app-debug.apk` ke HP Android.
5. Buka file itu di HP. Jika muncul peringatan, izinkan "Instal dari sumber tidak dikenal".

Butuh Android 7.0 atau lebih baru.

## Build sendiri
```
./gradlew assembleDebug
```
APK ada di `app/build/outputs/apk/debug/app-debug.apk`.
