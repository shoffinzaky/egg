# Evaluasi kode egg (2026-12-10)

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

## 2. Masalah yang ditemukan (belum diubah, menunggu persetujuan)

Diurutkan dari yang paling penting. Sebagian kecil mengubah perilaku (memperbaiki bug), jadi sengaja
belum dikerjakan.

### Bug yang bisa merugikan pemain

1. **Surat bisa terkirim gratis / tombol "Mengirim..." macet** (`ui/Post.kt` ±1158, `net/Social.kt` ±355).
   Koin baru dipotong setelah kirim berhasil, dan pengiriman tidak punya batas waktu.
   Perbaikan: potong koin dulu, kembalikan kalau gagal; beri batas waktu 15 detik.
2. **"Tamu hantu" saat main ke rumah teman** (`ui/Town.kt` ±668). Kalau pindah tab saat berangkat,
   teman bisa melihat tamu padahal pet tidak pergi. Perbaikan: cek dan berangkatkan pet dulu, batalkan kalau gagal.
3. **Teman yang dihapus bisa menambahkan diri lagi** (`net/Social.kt` ±345 + aturan Firebase).
   Perbaikan: hapus juga catatan "outgoing" saat menghapus teman.
4. **Alarm surat bisa hilang** saat pengecekan latar belakang berjalan (`notify/CareWorker.kt` ±49).
5. **Notifikasi keinginan bisa menyebut makanan yang salah** (`CareWorker.kt` ±101), karena keinginan dipilih acak lagi saat game dibuka.
6. **Kode cadangan cloud bisa berganti diam-diam** (`net/Backup.kt` ±124).
7. **Data surat/teman bisa tertimpa kalau gagal dibaca** (`net/SocialStore.kt` ±43).

### Kinerja

8. **Layar utama digambar ulang ~16x per detik** (`ui/MainActivity.kt` ±295). Semua panel ikut
   dihitung ulang, jadi baterai lebih boros. Perbaikan: jam teks 1 detik, animasi saja yang 60 ms.

### Kecil (1-2 baris)

9. Kebun: siram saat hujan berhenti kadang tidak merespons (`ui/Garden.kt` ±291).
10. Misi/teka-teki di-refresh saat menggambar layar (`ui/Tasks.kt` ±48, `ui/Garden.kt` ±729); sudah dilakukan oleh Engine.
11. Pesan "Catat kode baru" setelah pulihkan data langsung tertimpa pesan lain (`ui/SettingsExtra.kt` ±183).
12. Baca ulang buku memberi XP tanpa batas (`ui/Library.kt` ±1158).
13. Build rilis diam-diam memakai kunci debug kalau secrets hilang (`app/build.gradle.kts`): APK tidak bisa
    menimpa versi lama. Sebaiknya build gagal saja.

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
