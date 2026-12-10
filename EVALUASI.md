# Evaluasi kode egg (2026-12-10, diperbarui v0.20)

Tujuan: kode lebih mudah dirawat dan dikembangkan **tanpa mengubah aturan main**.
Semua angka permainan (harga, waktu, hadiah) dan alur game tetap sama.

## 1. Yang sudah dikerjakan (v0.19)

### Engine.kt dipecah per topik

Dulu semua aturan game ada di satu file `game/Engine.kt` (1.416 baris). Sekarang Engine.kt
tinggal 217 baris: **semua angka permainan** + "daftar isi" yang menunjuk ke file aturannya.
Isi aturannya disalin apa adanya (tidak ada angka atau urutan yang berubah).

| File | Isi |
|---|---|
| `Engine.kt` | Semua angka permainan + pintu masuk. Layar tetap memanggil `Engine.xxx(...)` seperti dulu. |
| `WorldRules.kt` | Siang/malam, cuaca, musim, hari libur, nomor hari, format jam "mm:ss" |
| `LifeRules.kt` | Jam game per menit, status turun, keinginan, tumbuh, kabur, pensiun, telur baru |
| `CareRules.kt` | Makan, mandi, sapu pup, tidur, obat, ganti nama |
| `PlayRules.kt` | Hadiah tiap mini-game |
| `StyleRules.kt` | Aksesori, baju, dekorasi |
| `PantryRules.kt` | Kulkas |
| `CookRules.kt` | Panci masak, racik, batal, ambil masakan |
| `MarketRules.kt` | Supermarket dan lapak jual |
| `GardenRules.kt` | Kebun dan petak |
| `TripRules.kt` | Jalan-jalan dan main ke rumah teman |
| `GoalRules.kt` | Hadiah harian, prestasi, misi harian |
| `TasteRules.kt` | Selera pet, Teka-teki Rasa |
| `Meta.kt` | (sudah ada) level, XP, kunci fitur, tema, pedagang, kado, album |

**Cara menambah aturan baru:** tulis di file yang cocok, lalu tambah satu baris "pintu" di Engine.kt.
Contoh: prestasi baru cukup satu baris di `GoalRules.reached`.

### Tutorial singkat

- Pemasangan baru langsung melihat panduan 6 halaman pendek (Lewati / Lanjut / Mulai).
- Pemain lama tidak dipaksa melihatnya (simpanan lama dianggap sudah tahu).
- Bisa dibuka lagi: Pengaturan > **Cara Main**. File: `ui/Tutorial.kt`.

## 2. Bug yang ditemukan dan perbaikannya (v0.20)

Setiap temuan dicek dulu di kode sebelum diubah.

| # | Masalah | Status |
|---|---|---|
| 1 | Surat bisa gratis kalau keluar layar saat mengirim; tombol "Mengirim..." bisa macet | **Diperbaiki.** Pengiriman tidak terputus walau layar ditutup; tunggu maks 15 detik. Kalau server menolak: tidak bayar. Kalau internet lambat: bayar, surat terkirim begitu tersambung. (Firebase tidak mengizinkan pengirim menarik surat, jadi "tarik kembali" tidak mungkin.) |
| 2 | "Tamu hantu" saat main ke rumah teman | **Diperbaiki.** Pet berangkat dulu di HP, baru kabar dikirim; kalau server menolak, keberangkatan dibatalkan (energi & jatah kunjungan kembali). |
| 3 | Teman yang dihapus bisa menambahkan diri lagi | **Diperbaiki.** Catatan "outgoing" dihapus saat menghapus teman dan setelah jadi teman. Aturan Firebase tidak perlu diubah. |
| 4 | Alarm surat hilang saat cek latar belakang | **Diperbaiki.** Waktu tiba surat diingat di HP (`Reminders.letterTimes`). |
| 5 | Notifikasi keinginan menyebut makanan yang salah | **Diperbaiki.** Teksnya kini "X punya keinginan! Lihat di Dapur." |
| 6 | Kode cadangan berganti diam-diam | **Diperbaiki.** Kode baru langsung disimpan dan pemain diberi tahu. |
| 7 | Data surat/teman tertimpa kalau gagal dibaca | **Diperbaiki.** Teks rusak disisihkan ke `data_broken` dulu. |
| 8 | Layar utama digambar ulang ~16x per detik | **Belum.** Ini soal hemat baterai, bukan aturan salah. Perbaikannya menyentuh cara semua gambar bergerak menerima waktu (banyak file); sebaiknya dikerjakan terpisah setelah uji di HP. |
| 9 | Siram kebun tidak merespons setelah hujan berhenti | **Diperbaiki** (`rememberUpdatedState`). |
| 10 | Misi/teka-teki diperbarui saat menggambar layar | **Diperbaiki.** Cukup dari Engine. |
| 11 | Pesan "Catat kode baru" tertimpa | **Diperbaiki.** Toast kedua dihapus. |
| 12 | Baca ulang buku memberi XP tanpa batas | **Diperbaiki.** Hadiah baca ulang sekali sehari per buku (simpanan `rereadDay`, `rereadToday`). |
| 13 | APK berkunci sementara bisa terbit | **Diperbaiki.** CI tidak menerbitkan APK kalau secrets tanda tangan hilang. |
| - | Kegagalan koneksi Firebase tidak terlihat; `ensureCode` menelan pembatalan | **Diperbaiki.** Status jadi ERROR (tersambung ulang saat aplikasi dibuka lagi). |
| - | `MainActivity.resumed` tanpa `@Volatile` | **Tidak benar**, sudah ada `@Volatile`. |

## 3. Saran perapian berikutnya (tidak mengubah permainan)

- **File UI yang besar** dipecah dengan memindahkan komponen utuh ke file sendiri:
  `Library.kt` (1.455 baris), `Post.kt` (1.308), `Scene.kt` (999), `Kitchen.kt` (875),
  `Garden.kt` (790, berisi juga layar Prestasi & Misi), `MainActivity.kt` (790, berisi juga Kamar & Koleksi).
- **Kode kembar** dijadikan satu: loop frame mini-game (3 file), panel "Selesai" mini-game (6 game),
  kotak isian teks (4 file), grid tombol `chunked` (13 tempat), warna yang ditulis ulang
  (`0xFF7A6A8A` 46x, `0xFF3E9A52` 28x) dijadikan nama di `Pal`.
- **Batas angka yang berbeda-beda**: tanda "lapar" di UI pakai 40, Mandi 60, notifikasi 25/30.
  Sebaiknya satu fungsi `Engine.isHungry` / `needsBath`.
- **Rumus waktu mode cepat ditulis ulang di UI** (`Town.kt`, `Garden.kt`); pakai fungsi Engine.
- **Lima fungsi "nomor hari"** di Engine/Meta/FoodQuiz/SocialStore; satukan di satu tempat (format sama, tanpa ubah simpanan).
- **Simpanan ditulis manual di dua tempat** (`Store.kt`). Tambah tes otomatis di CI: simpan lalu muat,
  semua isi harus sama. Ini penjaga paling murah supaya update tidak menghapus data.
- Nomor tab Dapur/Supermarket (`tab == 4`) diganti nama (enum) seperti `Room` dan `Tab`.

## 4. Yang sudah baik

- Simpanan aman: cadangan otomatis, simpanan rusak disisihkan, nama enum dijaga dari R8.
- Worker notifikasi tidak menulis simpanan, jadi tidak bertabrakan dengan aplikasi.
- Data (makanan, resep, buku, gambar) terpisah dari logika.
