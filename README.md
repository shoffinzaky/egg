# Telurku

Game pet virtual pixel berwarna untuk Android. Telur misterius menetas jadi hewan acak
(kucing, rubah, atau naga kecil). Rawat dia setiap hari, maka dia tumbuh dan berubah wujud
sesuai cara kamu merawatnya.

## Cara pasang

1. Buka halaman **Releases** repo ini, lalu unduh `egg.apk` dari rilis `latest`.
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

## Tambahan versi 0.2

- **Koin**: dari mini-game, hadiah harian (sekali sehari), dan pet yang pensiun.
- **Makanan**: Nasi (gratis), Buah, Ikan, Kue, Es Krim. Kue dan es krim dihitung camilan.
- **Toko aksesori**: Pita, Topi Pesta, Syal, Kacamata, Mahkota Bunga, Topi Penyihir.
  Bisa dilihat dulu di pet sebelum dibeli. Tetap dimiliki walau pet berganti generasi.
- Mini-game baru: **Tebak Arah** dan **Lompat Batu**.
- Menu **Lainnya**: **mode cepat** (1 menit = 1 jam) untuk uji coba. (Kode simpanan dihapus di v0.5.)

## Tambahan versi 0.3

- Hewan baru: **Kelinci** (biasa), **Pinguin** (jarang), dan **Naga Emas** (super langka, dari telur pelangi).
- **Dekorasi kamar** di Toko: dinding, karpet, dan perabot. Beberapa perabot punya efek
  (Kasur Empuk, Pot Tanaman, Bola Mainan).
- **Cuaca** berganti tiap 3 jam dan terlihat di jendela; hujan bikin pet lebih cepat murung.
- **Event**: akhir pekan (hadiah dobel), bulan Desember (lampu hias), 1 Januari dan 17 Agustus (hadiah 100 koin).

## Tambahan versi 0.4

- **Suara dan musik** pixel (bisa dimatikan di menu Lainnya).
- **Prestasi**: 17 tantangan dengan hadiah koin.
- **Kebun**: tanam Wortel, Jagung, Stroberi; siram; panen ke Dapur untuk makanan gratis.
- **Jalan-jalan** ke Pantai, Hutan, atau Gunung. Pet pulang membawa koin, makanan, kadang harta langka.
- APK lebih kecil (R8) dan target Android terbaru.

## Tambahan versi 0.5 (masukan pengguna)

- **Masak** di Dapur: 6 resep dari hasil kebun (Sup Wortel, Jagung Bakar, Puding Stroberi,
  Perkedel Jagung, Salad Kebun, Nasi Goreng Sayur). Tiap masakan punya kenyang, senang, sehat sendiri.
- **Toko tab Jual**: jual hasil panen dan masakan untuk koin.
- **Tangkap Buah** tanpa batas waktu: ada bom jebakan, 3 nyawa, buah emas bernilai 3.
- **Lompat Batu** lebih cepat dan makin lama makin ngebut.
- Game baru: **Susun Balok** (balok jatuh), **Kartu Kembar** (cari pasangan), **Ketuk Kepiting** (3 nyawa).
- **Jalan-jalan**: hitung mundur menit:detik (sama di atas dan bawah), layar menampilkan tempat tujuan
  dengan pet berjalan dan garis kemajuan.
- **Energi**: tidur memulihkan jauh lebih cepat (40/jam, Kasur 55/jam); saat HP ditinggal pet beristirahat
  dan energinya pelan-pelan naik.
- **Ganti nama** pet di menu Lainnya. Kode simpanan dihapus.
- 9 aksesori baru (total 15), huruf pixel buatan sendiri, tombol bergaya pixel.
- Perbaikan: angka koin di Toko kadang tidak berubah setelah membeli.

## Catatan teknis

- Kotlin + Jetpack Compose. Semua gambar pixel ditulis di kode (`game/SpriteData.kt`).
- Build otomatis lewat GitHub Actions setiap push ke `main`.
- Kunci tanda tangan APK hanya ada di laptop (folder `keystore/`, tidak ikut ke GitHub).
  GitHub Actions membacanya dari **Repository secrets** `TELURKU_KEYSTORE_B64` dan
  `TELURKU_KEYSTORE_PASSWORD`. Simpan salinan folder `keystore/` di tempat aman.
  Jika hilang, update berikutnya harus uninstall dulu (dan simpanan game ikut hilang).
- Progres pengerjaan ada di [PROGRESS.md](PROGRESS.md).
