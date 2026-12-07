# Pengingat Tugas

Aplikasi Android untuk pengingat tugas dengan tampilan sederhana.

## Fitur
- Tambah tugas: nama, tanggal, jam.
- Notifikasi dengan suara alarm dan getar saat waktunya tiba.
- Pengingat tetap berjalan setelah HP restart (dijadwalkan ulang otomatis).
- Jika waktu tugas terlewat saat HP mati, muncul notifikasi "Tugas terlewat" begitu HP menyala.
- Centang untuk menandai selesai, tombol Hapus untuk menghapus.

Catatan: HP yang benar-benar mati tidak bisa membunyikan alarm. Pengingat berjalan kembali begitu HP dinyalakan.

## Build lewat GitHub
1. Buat repository baru di GitHub.
2. Upload seluruh isi folder ini (termasuk folder `.github`) ke branch `main`.
3. Buka tab **Actions** > **Build APK**. Build berjalan otomatis setelah upload, atau klik **Run workflow**.
4. Setelah selesai (tanda centang hijau), buka run tersebut, unduh **PengingatTugas-debug** di bagian Artifacts.
5. Ekstrak zip, salin `app-debug.apk` ke HP, lalu pasang (izinkan instal dari sumber tidak dikenal).

## Pengaturan HP agar pengingat andal
Di beberapa merek (Xiaomi, Oppo, Vivo, Samsung), buka Pengaturan > Aplikasi > Pengingat Tugas, lalu:
- Izinkan notifikasi.
- Matikan pembatasan baterai (pilih "Tanpa batasan").
- Aktifkan "Mulai otomatis" bila ada.
