# Telurku

Game pet virtual pixel berwarna untuk Android. Telur misterius menetas jadi hewan acak
(kucing, rubah, atau naga kecil). Rawat dia setiap hari, maka dia tumbuh dan berubah wujud
sesuai cara kamu merawatnya.

## Cara pasang

1. Buka halaman **Releases** repo ini, lalu unduh `Telurku.apk` dari rilis `latest`.
2. Buka file itu di HP dan izinkan "pasang dari sumber ini" jika diminta.
3. Saat pertama dibuka, izinkan notifikasi supaya pet bisa memanggil kamu.

## Isi versi 0.1

- Telur acak dengan tingkat kelangkaan: Biasa (kucing), Jarang (rubah), Langka (naga kecil).
  Corak telur memberi petunjuk.
- 5 sifat bawaan acak: Rakus, Pemalas, Ceria, Manja, Jorok.
- 5 status: kenyang, senang, energi, bersih, sehat. Waktu berjalan walau aplikasi ditutup.
  Saat tidur, status tidak turun.
- Tumbuh: telur, bayi (1 hari), anak (2 hari), remaja (3 hari), dewasa (sekitar 1 minggu).
- 3 wujud dewasa: Bintang (dirawat rajin), Biasa, Gembul (kebanyakan kue).
- Kabur kalau lapar atau sedih 12 jam. Bawa pulang lewat mini-game **Cari Jejak**.
- Pensiun: pet dewasa berangkat bertualang, tercatat di Buku Koleksi, lalu kamu dapat telur baru.
- Mini-game **Tangkap Buah**.
- Notifikasi pengingat (dicek tiap sekitar 30 menit).

## Catatan teknis

- Kotlin + Jetpack Compose. Semua gambar pixel ditulis di kode (`game/SpriteData.kt`).
- Build otomatis lewat GitHub Actions setiap push ke `main`.
- Kunci tanda tangan APK hanya ada di laptop (folder `keystore/`, tidak ikut ke GitHub).
  GitHub Actions membacanya dari **Repository secrets** `TELURKU_KEYSTORE_B64` dan
  `TELURKU_KEYSTORE_PASSWORD`. Simpan salinan folder `keystore/` di tempat aman.
  Jika hilang, update berikutnya harus uninstall dulu (dan simpanan game ikut hilang).
- Progres pengerjaan ada di [PROGRESS.md](PROGRESS.md).
