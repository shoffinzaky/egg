# Telurku — Progress Log

> Log ini dibuat supaya pekerjaan bisa dilanjutkan kalau sesi terputus.
> Update setiap kali satu langkah selesai.

**Last updated:** 2026-12-10 (v0.22)

## Cara melanjutkan (untuk Claude / sesi berikutnya)

1. Baca file ini dan `README.md`.
2. Cek tabel **Status** di bawah: lanjutkan baris pertama yang belum `done`.
3. Folder proyek: `D:\projekku(2)\egg` (repo git sendiri, di dalam folder Guardrail tapi
   di-exclude lewat `.git/info/exclude` milik Guardrail). Remote: github.com/shoffinzaky/egg.
4. Build dilakukan oleh GitHub Actions (`.github/workflows/build.yml`) setiap push ke `main`.
   - Hasil build otomatis disimpan ke branch `ci-logs`, file `log.txt`.
     Baca dengan: `git fetch origin ci-logs` lalu `git show FETCH_HEAD:log.txt`.
   - APK yang berhasil di-build diunggah ke GitHub Release `latest` (file `egg.apk`).
   - Perubahan yang hanya menyentuh file `.md` tidak memicu build.
   - Ukuran APK tertulis di baris `apk_size_mb=` di awal `log.txt` (mulai build 5).
5. Laptop pengguna tidak punya Java/Android SDK/`gh`; jangan mengandalkan build lokal.

## Konsep (disepakati dengan pengguna)

**Arah sejak v14 (2026-12-09, pilihan "B, Seimbang"):** campuran Pou + Hay Day, tapi pet adalah pusatnya.
Kebun, dapur, dan toko ada untuk memenuhi keinginan pet. Inti permainan: memasak kreatif sambil belajar
kuliner Nusantara. Tiga pilar: **Mikir, Senang, Info baru**. Fitur dibuka bertahap per level pemain.
Keinginan harian selalu jelas; teka-teki hanya bonus, tidak pernah menghalangi. Fakta harus akurat.
Skala kecil, Firebase tetap dipakai, update kecil sesuai keinginan pengguna.

- Pet virtual pixel berwarna, sejenis Tamagotchi tapi karakter dan nama sendiri.
- Hewan acak per telur dengan kelangkaan. Versi 1: kucing (biasa), rubah (jarang), naga kecil (langka).
- Tidak ada kematian: kalau ditelantarkan **kabur** (bisa dibujuk pulang), kalau tua **pensiun**
  bertualang, masuk Buku Koleksi, lalu dapat telur baru (peluang langka naik kalau dirawat baik).
- Rencana: v1 inti perawatan → v2 koin, toko, aksesori, 2 mini-game lagi, kode simpanan
  → v3 dekorasi kamar, cuaca, hadiah harian, hewan baru.

## Keputusan penting

| Keputusan | Alasan |
|---|---|
| APK Android langsung (bukan game web) | Pengguna hanya memakai Android. Notifikasi dan simpanan lebih andal. |
| Kotlin + Compose, struktur build sama dengan Guardrail | Sistem build CI sudah terbukti jalan. |
| Gambar pixel ditulis sebagai teks di `SpriteData.kt` | Tidak perlu file gambar; mudah diubah. Sumbernya `tools/sprites.py` (jalankan `python tools/sprites.py preview.png app/src/main/java/com/telurku/app/game/SpriteData.kt` untuk pratinjau + regenerasi). |
| Simulasi per menit dari `lastUpdate` (maks 20 hari) | Waktu terasa berjalan walau aplikasi ditutup. |
| Worker notifikasi tidak menyimpan game | Menghindari tabrakan simpanan dengan aplikasi; simulasi deterministik. |
| Status berhenti turun saat tidur; pet tertidur sendiri kalau energi habis | Supaya tidak perlu bangun malam-malam. |
| SharedPreferences + JSON | Data kecil, tanpa dependency tambahan. |
| Kunci tanda tangan terpisah dari Guardrail (`keystore/telurku.p12`, di-gitignore) | Secrets: `TELURKU_KEYSTORE_B64`, `TELURKU_KEYSTORE_PASSWORD`. |

## Struktur aturan game (sejak v0.19)

`game/Engine.kt` hanya berisi **semua angka permainan** + pintu masuk satu baris per aksi.
Aturannya ada di file per topik: `WorldRules` (cuaca/musim/hari), `LifeRules` (jam game, tumbuh, kabur,
pensiun, telur), `CareRules`, `PlayRules`, `StyleRules`, `PantryRules`, `CookRules`, `MarketRules`,
`GardenRules`, `TripRules`, `GoalRules` (hadiah harian/prestasi/misi), `TasteRules` (selera, teka-teki).
Aturan baru: tulis di file yang cocok, lalu tambah satu baris di Engine.kt. Evaluasi lengkap + daftar
bug yang belum diperbaiki: `EVALUASI.md`.

## Angka permainan (di `game/Engine.kt`)

- Menetas 1 menit. Bayi s.d. 24 jam, anak s.d. 72 jam, remaja s.d. 144 jam, pensiun di 312 jam.
- Turun per jam saat bangun: kenyang 7, senang 5, energi 4 (2x di malam 22.00–06.00), bersih 3 + 4 per pup.
  Dikali pengali sifat. Pup tiap 4 jam (maks 5).
- Kabur: kenyang atau senang di 0 selama 12 jam, atau sehat 0.
- v5: tidur +40 energi/jam (Kasur +55). Kalau catch-up >= 10 menit asli (HP ditinggal), pet yang bangun
  mendapat +6 energi/jam, bukan turun.
- v5 jual: Wortel 3, Jagung 4, Stroberi 6, masakan 8-20. Susun Balok 2 koin/baris, Kepiting 1 koin/2 ekor,
  Kartu Kembar 6-16 koin (makin sedikit langkah makin banyak).
- Koin: awal 30, hadiah harian 20, pensiun 50; Tangkap Buah 1/buah, Tebak Arah 3/benar, Lompat Batu 1/batu.
- Mode cepat: 60 menit game per menit asli (jam siang/malam tetap jam asli).
- Telur: peluang dasar Biasa ~69%, Jarang 25%, Langka 5%, Super 1% (naik dengan bonus perawatan).
- Cuaca: hujan → senang turun 1.25x (kecuali Ceria), cerah → 0.9x. Kasur: energi tidur 20/jam (bukan 15).
  Tanaman: kotor 0.8x. Bola: senang 0.85x.
- Hadiah harian: 20; akhir pekan 40; Desember 30; 1 Jan & 17 Ags 100.
- Kebun: Wortel 2 jam/2 buah (benih 3), Jagung 4 jam/3 (6), Stroberi 6 jam/3 (10). Siram atau hujan = 1,5x.
- Jalan-jalan: Pantai 30 mnt/energi 15, Hutan 60/25, Gunung 120/35 (15% harta langka). Selama pergi: lapar 3,5/jam saja.
- Wujud dewasa: Gembul kalau kue ≥ 8 dan > 60% jumlah nasi; Bintang kalau (kesalahan + 3×kabur) ≤ 3.
- v9 masak: waktu nyata 1 bahan 1:00, 2 bahan 1:30, 3 bahan 2:00, 4 bahan 3:00 (mode cepat /60). Resep jadi **2 porsi**, gosong 1.
  Hasil tetap di panci sampai diambil (perlu tempat di kulkas). Satu panci sekaligus.
- v9 kulkas: muat 30 → 45 → 60 → 80 → 100 (perbesar 60/120/200/300 koin); dekorasi Kulkas Besar +10.
  Panen, belanja, dan ambil masakan ditolak kalau kulkas penuh. Hadiah (jalan-jalan, kotak, surat) tetap masuk walau penuh.
- v9 supermarket: stok per hari per bahan (Telur 6, Susu 5, Tepung 6, Gula 6, Keju 3, Bawang 8, Cokelat 3, Mie 4,
  Ayam 3, Udang 3, Pisang 5), isi ulang tiap ganti tanggal. Jumlah beli bebas 1..sisa stok.
- v13: masak = **1 porsi** (`Engine.PORTIONS`); semua panen 2 buah (+1 kalau sedang musimnya).
  Main ke rumah teman maks 3x per teman per hari (`Engine.VISITS_PER_DAY`), koin +2 per hati keakraban.
  Keakraban: surat +2 poin, main +3 poin; hati di 3/8/15/25/40 poin (`SocialStore.HEART_AT`).
  Harga dekorasi/baju naik ~1,5x; rumah tema 300-520 koin.

## Status

| # | Langkah | Status | Catatan |
|---|---|---|---|
| 1 | Cek setup Guardrail & repo egg | done | Repo egg kosong. Tidak ada Java/SDK/gh lokal. |
| 2 | Kerangka proyek Gradle + CI | done | AGP 8.7.3, Kotlin 2.0.21, Gradle 8.9, minSdk 26 |
| 3 | Logika game (Model, Engine, Store) | done (belum diuji) | `game/` |
| 4 | Gambar pixel + ruangan + UI | done (belum diuji) | `game/SpriteData.kt`, `ui/` |
| 5 | Mini-game Tangkap Buah & Cari Jejak, notifikasi | done (belum diuji) | `ui/Games.kt`, `notify/CareWorker.kt` |
| 6 | Push pertama, perbaiki error build, APK jadi | done | Build 1 sukses tanpa error kompilasi |
| 7 | Pengguna menambahkan 2 secrets signing, lalu build ulang | done | Build 2 ditandatangani kunci permanen. Secrets disalin lewat terminal (`Get-Content ... -Raw \| Set-Clipboard`) lalu ditempel di halaman Settings → Secrets. |
| 9 | v2: koin, 5 makanan berharga, hadiah harian 20 koin, koin pensiun 50 | done (belum diuji) | `Engine.feed`, `claimDailyGift` |
| 10 | v2: 6 aksesori + Toko (pratinjau, beli, pakai, lepas) | done (belum diuji) | `ui/Shop.kt`, posisi aksesori dihitung dari sprite (`drawAccessory`) |
| 11 | v2: mini-game Tebak Arah & Lompat Batu, menu pilih game | done (belum diuji) | `ui/Games2.kt` |
| 12 | v2: kode simpanan (salin/tempel, pindah HP) + mode cepat 60x | done (belum diuji) | Layar "Lainnya" |
| 13 | Build v2 | done | Build 3 sukses, tanda tangan permanen |
| 14 | v3: hewan baru Kelinci (biasa), Pinguin (jarang), Naga Emas (super langka, telur pelangi) | done (belum diuji) | Sprite di `tools/sprites.py` → `SpriteData.kt` (ada peta `ALL`) |
| 15 | v3: dekorasi kamar (3 dinding, 2 karpet, 4 perabot dengan efek) + tab Dekorasi di Toko | done (belum diuji) | `Decor` di Model, gambar di `Scene.kt` |
| 16 | v3: cuaca tiap 3 jam (cerah/berawan/hujan) + event (akhir pekan, Desember, 1 Jan, 17 Ags) | done (belum diuji) | `Engine.weatherAt`, `Engine.eventAt` |
| 17 | Build v3 | done | Build 4 sukses, tanda tangan permanen |
| 18 | v4: suara efek + musik chiptune (dibuat oleh kode, tanpa file audio), bisa dimatikan di Lainnya | done (belum diuji) | `ui/Sound.kt` |
| 19 | v4: 17 pencapaian dengan hadiah koin + layar Prestasi | done (belum diuji) | `Engine.checkAchievements` dipanggil di `MainActivity.changed()` |
| 20 | v4: kebun 3 petak (Wortel/Jagung/Stroberi), siram, panen ke Dapur; hujan = tersiram | done (belum diuji) | `ui/Garden.kt`; makanan kebun `buyable = false` |
| 21 | v4: jalan-jalan ke Pantai/Hutan/Gunung, hadiah koin/makanan/harta langka | done (belum diuji) | `Engine.startTrip/finishTrip` |
| 22 | v4: R8 (minify + shrink resources), targetSdk 35, ukuran APK dicatat di log CI | done (belum diuji) | `proguard-rules.pro` menjaga nama enum untuk simpanan |
| 23 | Build v4 | done | Build 6 sukses. APK 1,07 MB (sebelumnya ~6 MB) |
| 24 | Nama file rilis jadi `egg.apk` (nama aplikasi di HP tetap Telurku); ikon telur diperbesar | done | Build 7 sukses, APK 1,07 MB. Ikon dibuat oleh `tools/icon.py` (pratinjau `tools/icon_preview.png`) |
| 25 | v5 (masukan pengguna 2026-12-07): masak 6 resep + tab Jual di Toko | done (belum diuji) | `Recipe` di Model, `ui/Kitchen.kt`, `Engine.cook/sell` |
| 26 | v5: Tangkap Buah tanpa waktu + bom + 3 nyawa; Lompat Batu lebih cepat | done (belum diuji) | `ui/Games.kt`, `ui/Games2.kt` |
| 27 | v5: game baru Susun Balok, Kartu Kembar, Ketuk Kepiting | done (belum diuji) | `ui/Games3.kt`. Nama "Susun Balok" sengaja bukan nama game lain. |
| 28 | v5: jalan-jalan pakai jam asli (`tripEndsAt`), hitung mundur mm:ss di atas & bawah, layar tujuan + pet berjalan | done (belum diuji) | `Scene.drawTrip`. Simpanan lama dikonversi dari `exploreLeft`. |
| 29 | v5: energi tidur 40/jam (Kasur 55), naik 6/jam saat HP ditinggal (catch-up >= 10 menit) | done (belum diuji) | Layar berhenti menjalankan jam saat aplikasi di latar belakang (`MainActivity.resumed`). |
| 30 | v5: ganti nama, hapus kode simpanan, 9 aksesori baru, huruf pixel + tombol pixel | done (belum diuji) | Huruf: `tools/font.py` → `ui/FontData.kt` (pratinjau `tools/font_preview.png`). Aksesori: `tools/acc_preview2.py`. |
| 31 | v5: perbaikan koin tidak sinkron | done (belum diuji) | Penyebab: Compose strong skipping melewati layar karena objek Game sama. Dimatikan di `app/build.gradle.kts`. |
| 32 | Build v5 | done | Build 8 sukses, APK 1,08 MB. |
| 33 | v6 (masukan pengguna 2026-12-07): data baru (bahan supermarket, 16 resep, pasar, misi, keinginan, 8 petak, prestasi diklaim) | done (belum diuji) | `game/Model.kt`, `game/Engine.kt`. Enum hanya ditambah, tidak ada yang diganti nama/dihapus. |
| 34 | v6: simpanan aman saat update | done (belum diuji) | `Store.kt` versi 6: simpanan sah disalin ke `game_backup`; simpanan rusak disimpan di `game_broken` lalu pakai cadangan. Simpanan lama: prestasi yang sudah terbuka dianggap sudah diklaim. |
| 35 | v6: huruf kembali ke Text Monospace Bold (lineHeight +8), tombol "?" (`InfoButton`) | done (belum diuji) | `ui/Widgets.kt`. Huruf pixel masih dipakai di dalam gambar (`drawPixelText`). |
| 36 | v6: layar utama per ruangan (Kamar/Dapur/Mandi/Kebun/Kota), tanda merah di tombol, judul EGG, baris hari pendek | done (belum diuji) | `ui/MainActivity.kt` (`Room`, `BedroomPanel`) |
| 37 | v6: Dapur (Masak, Racik, Buku Menu), Kota (Supermarket, Pasar, Jalan2), Kamar Mandi interaktif, Kebun 2 halaman | done (belum diuji) | `ui/Kitchen.kt`, `ui/Town.kt`, `ui/Bath.kt`, `ui/Garden.kt` |
| 38 | v6: pet tidur di kasur, ketuk pup, dekorasi baru, coba dekorasi sebelum beli, animasi halus | done (belum diuji) | `ui/Scene.kt`, `ui/Shop.kt`. Jam layar 60 ms. |
| 39 | v6: nama aplikasi "egg" (label + notifikasi) | done | Paket `com.telurku.app` dan prefs `telurku` sengaja tetap supaya update tidak menghapus data. |
| 40 | v7 (masukan pengguna 2026-12-07): level pemain 1-20 (XP dari semua kegiatan, hadiah koin tiap naik level, membuka bahan/benih/petak/tema/game bertahap) | done (belum diuji) | `game/Meta.kt` (`xpFor`, `unlocksAt`, `maxPlots`). Simpanan lama: XP ditaksir dari statistik, hadiah level lama tidak dibayar ulang. |
| 41 | v7: 5 tema Toko (Klasik, Tropis, Kerajaan, Masa Depan, Angkasa), tiap tema 4 dekorasi + topi + baju, dibeli satuan, lengkap = +100 koin | done (belum diuji) | `Theme`, `Decor.theme`, `Accessory.outfit` (slot baju terpisah dari topi, `drawOutfit`). |
| 42 | v7: hadiah beruntun harian (hari ke-7 = barang tema acak), pedagang keliling (3 jam/hari, diskon 25%), kotak misterius, ulang tahun pet (pesta di kamar), album foto | done (belum diuji) | `Meta.applyStreak`, `merchantHere`, `stepGift/openGift`, `stepBirthday`, `snap`. Tab Pedagang di Kota. |
| 43 | v7: game Mancing (Level 2) dan Masak Kilat (Level 3) | done (belum diuji) | `ui/Games4.kt`, `Engine.finishFish/finishRush`. |
| 44 | v7: tampilan: header tetap (EGG, nama pet, hari/hitung mundur jalan-jalan satu-satunya, koin, level), tombol ruangan + menu di bawah, Kembali di bawah, Koleksi lebih besar + Album, teks ? dipersingkat, kolom nama dengan petunjuk di dalam | done (belum diuji) | `ui/MainActivity.kt`, `BackBar` di `ui/Shop.kt`. |
| 45 | v7: pemandangan jalan-jalan pakai piksel setengah ukuran; gunung biru bersalju + kabut + pinus, pantai dan hutan lebih detail | done (belum diuji) | `Scene.drawTrip` (`s = px / 2`). |
| 46 | v7: notifikasi kabar baik (pet pulang, barang laku, panen siap, kotak misterius, pedagang datang), tiap kabar sekali | done (belum diuji) | `CareWorker.sendEvents`, kunci tersimpan di `events_seen`. |
| 47 | v7.1 (masukan pengguna 2026-12-07): Kota jadi satu menu luar dengan tab sama besar: Toko (lapak, papan "TOKO"), Supermarket, Butik (aksesori/baju/dekorasi, dulu tombol Toko di bawah), Pedagang, Jalan2 | done (belum diuji) | `TownPanel(tab, setTab, butikTab)`, `ButikPanel` di `ui/Shop.kt`. Tombol Dekorasi di Kamar membuka Kota > Butik > Dekorasi. |
| 48 | v7.1: saat pet pergi: kamar kosong, adegan jalan-jalan hanya di Kota > Jalan2, tab Kota lain terkunci | done (belum diuji) | `PetScene(trip = true)` |
| 49 | v7.1: latar Toko dan Supermarket piksel setengah ukuran (langit gradasi, awan, rumah, pohon, etalase, pintu geser) | done (belum diuji) | `drawTownBack`, `drawSupermarket` di `ui/Town.kt` |
| 50 | v7.1: header lebih besar + baris kabar (pesan game pindah ke header); semua tombol "?" dihapus; "Lainnya" jadi "Pengaturan"; mandi ditolak kalau Bersih >= 90 | done (belum diuji) | `Engine.canBathe` |
| 51 | v7.1: ukuran tombol seragam (min 84x50 dp, huruf 13; tab 12); coba aksesori hanya 1 barang, bisa Batal | done (belum diuji) | `PixelButton` pakai `defaultMinSize` |
| 52 | v7.2: awan/benda bergerak tidak lagi keluar dari gambar | done (belum diuji) | Semua `Canvas` diberi `clipToBounds()` (Compose tidak memotong gambar di luar kotak secara otomatis). |
| 53 | v7.2: Pedagang lebih detail: gerobak + pedagang bergambar halus, penjelasan singkat, tiap barang ada gambar pratinjau (pet memakai / kamar / dapur), jenis, tema, harga biasa vs sekarang, catatan level Butik; barang yang dibeli tetap di gerobak sebagai "Terjual" | done (belum diuji) | `drawMerchant`, `OfferRow`; simpanan baru `merchantDay`, `merchantSold`. |
| 54 | v7.3: Butik dihapus dari Kota; aksesori, baju, dan dekorasi dibeli lewat tombol Dekorasi di Kamar (layar DEKORASI: tab Ruangan / Aksesori). Kota: Toko, Supermarket, Pedagang, Jalan2 (2x2) | done (belum diuji) | `DecorScreen` di `ui/Shop.kt`, `Screen.SHOP` |
| 55 | v7.3: tembok dapur tembus (bagian kanan bawah tidak tergambar) diperbaiki: ubin tembok sampai lantai + list bawah | done (belum diuji) | `drawKitchen` |
| 56 | v7.3: Nasi tidak gratis lagi (3 koin), supaya pemain berusaha | done (belum diuji) | `Food.NASI` harga 3 |
| 57 | v8 Teman tahap 1: tiap pemain otomatis dapat kode tetap (EGG-XXXXXX), dibagikan sekali lewat WA; tambah teman pakai kode, terima/tolak, daftar teman (gambar pet teman, hati keakraban), hapus/blokir | done (belum diuji) | Firebase gratis (Spark): login anonim + Realtime Database asia-southeast1. `net/Social.kt`, `ui/Friends.kt`, menu **Teman** di bawah. |
| 58 | v8 Kantor Pos: surat teks bebas (maks 300) + 8 stiker bawaan + hadiah (koin/1 makanan), perangko pakai koin (Biasa 5 koin tiba 4-8 jam, Kilat 20 koin tiba 1 jam), maks 3 surat/hari; Kotak Pos (Masuk/Terkirim), surat disimpan di HP | done (belum diuji) | `net/SocialStore.kt` (prefs `telurku_social`). Surat dihapus dari server setelah dibuka. |
| 59 | v8 Notifikasi surat tiba dan permintaan teman (cek tiap 30 menit) | done (belum diuji) | `CareWorker.friendEvents` |
| 60 | Aturan keamanan database | todo (pengguna) | Isi `database.rules.json` ditempel di Firebase console → Realtime Database → Rules → Publish. Login Anonymous harus aktif. |
| 61 | v8.1: Kebun jadi **Halaman**; halaman pertama = Depan Rumah (rumah, pagar, pet di luar) dengan kotak surat merah yang bergoyang + bendera naik saat ada surat. Ketuk kotak surat → layar KOTAK SURAT (Masuk / Riwayat) | done (belum diuji) | `ui/Post.kt` `FrontYard`, `MailboxScreen`; `GardenPanel` halaman 0..2 |
| 62 | v8.1: Kirim surat hanya di Kota > **Kantor Pos** (dikunci saat pet pergi): pilih teman → tulis di kertas bergaris + tempel stiker → pilih perangko bergambar (Telur/Bunga 5 koin 4-8 jam, Gunung 10 koin 2-4 jam, Kilat 20 koin 1 jam) + hadiah → animasi kertas dilipat, masuk amplop, perangko, stempel "TOK!", dibawa merpati | done (belum diuji) | `PostOfficePanel`, `WriteLetterScreen`, `SendingLetter`; surat menyimpan field `stamp` |
| 63 | v8.1: Animasi buka surat (amplop bergoyang, segel hati lepas, tutup terbuka, kertas keluar, koin/kilau) + tampilan baca seperti surat asli (kertas bergaris, garis margin, lipatan, perangko + cap pos, stiker, "Salam sayang" + gambar pet) | done (belum diuji) | `OpeningLetter`, `LetterView` |
| 64 | v8.1: Menu Teman hanya urusan teman (kode, tambah, daftar, hapus/blokir) | done (belum diuji) | `ui/Friends.kt` |
| 65 | v9 (masukan pengguna 2026-12-08): 7 sayuran kebun (Bayam, Timun, Cabai, Buncis, Terong, Kubis, Labu), bahan supermarket Ayam/Udang/Pisang, 12 resep baru: 4 biasa + 8 **Resep Rahasia** (Chikuro, Es Pisang Ijo, Dimsum, Martabak Manis, Takoyaki, Mochi Stroberi, Kolak Labu, Gado-gado) | done (belum diuji) | `Recipe.secret`. Gambar sayur di `CropArt` (Garden.kt), masakan di `Dish` (Pixel.kt). |
| 66 | v9: masak butuh 1-3 menit nyata, hasil 2 porsi, tombol/ketuk panci untuk ambil, tanda di tombol Dapur, notifikasi "sudah matang" | done (belum diuji) | `Engine.cook/experiment/collectCook`, simpanan `cookFood..cookLength` |
| 67 | v9: Kulkas (tab di Dapur, ketuk kulkas di gambar): kapasitas, perbesar, Makan, Buang | done (belum diuji) | `Engine.fridgeCap/upgradeFridge/discard`, `FridgeTab` |
| 68 | v9: animasi "foto" tiap masak resep rahasia (tudung saji turun, dibuka, kilat kamera CEKREK!, bingkai polaroid + nama) | done (belum diuji) | `ui/Showcase.kt` |
| 69 | v9: Pedagang digabung ke Supermarket (tab Bahan / Barang / Halaman). Stok harian terbatas, pilih jumlah dengan - / +. 7 hiasan halaman (Rumah Burung, Lampu Taman, Bangku, Bunga Matahari, Kolam Ikan, Air Mancur, Kincir) tampil di Depan Rumah | done (belum diuji) | `Town.kt` `GroceryRow`, `YardRow`; `Post.kt` `drawYardDecor`. Notifikasi pedagang dihapus. |
| 70 | v9: perbaikan ketuk pup/kado (detektor ketuk tidak lagi dipasang ulang tiap 60 ms; area ketuk lebih besar; kilau saat pup dibersihkan) | done (belum diuji) | `PetScene` pakai `rememberUpdatedState` + `pointerInput(Unit)` |
| 71 | v9: tulisan judul dobel di layar game selesai (bayangan hanya untuk judul terang) | done (belum diuji) | `PixelText` |
| 72 | v9: semua tombol berbunyi (otomatis "tap" kalau aksinya tidak berbunyi); efek baru memotong efek lama supaya tidak telat/menumpuk | done (belum diuji) | `PixelButton`, `Sound.play` |
| 73 | v9.1 (masukan pengguna 2026-12-08: notifikasi telat/kurang): alarm tepat waktu untuk kabar yang waktunya diketahui (surat tiba, masakan matang, panen, barang laku, pet pulang, kotak kejutan, perkiraan lapar/sedih/pup/kotor, keinginan), cek rutin 15 menit (dulu 30), satu notifikasi per kabar (tidak saling menimpa), kabar baru: keinginan pet, perlu mandi, ulang tahun. Tidak ada notifikasi saat game sedang dibuka. | done (belum diuji) | `notify/Reminders.kt` (`AlarmManager.setAndAllowWhileIdle`, tanpa izin khusus; alarm hanya memicu `CareWorker` yang memeriksa keadaan sebenarnya). Dipasang di `MainActivity.onPause` dan setelah tiap cek. Kalau internet mati, surat yang sudah diberitahukan tidak diulang. |
| 74 | v10 (permintaan pengguna 2026-12-08): perpustakaan. 20 buku (12 legenda, 4 fabel, 4 cerita Pulau Cangkang) ditulis ulang dengan kata-kata sendiri, 7-8 halaman pendek + kuis 3 soal. Sampul pixel 24x32 (judul huruf pixel + gambar 16 px). Dibeli di Supermarket tab Buku, dibaca di Kamar > Buku: layar penuh kertas bergaris, geser kiri/kanan (HorizontalPager) + tombol < >, pet ikut membaca di pojok, pembatas halaman tersimpan. Hadiah selesai pertama: 10 + 5/jawaban benar koin, 15 XP, pet senang. Prestasi: BACA_1/5/10/SEMUA, KUIS_SEMPURNA, KUIS_10. | done (belum diuji) | `game/Books.kt` (`Book`, `BookText`, `Reading`), `ui/Library.kt`. Simpanan versi 10: `booksOwned`, `booksRead`, `quizPerfect`, `bookmarks`, `readTimes`. Banyuwangi & Mandalika dibuat versi lembut untuk anak. |
| 75 | v10: Supermarket 4 tab (2x2): Makanan, Dekorasi (barang tema dekor + hiasan halaman), Baju (barang tema aksesori), Buku | done (belum diuji) | `Meta.offers(g, clothes)` sekarang 3 per jenis |
| 76 | v10: tombol Kamar: Dekorasi / Buku / Koleksi; Obat (saat sakit) pindah ke baris sendiri | done (belum diuji) | `Screen.PUSTAKA` |
| 77 | v10.1 (masukan pengguna 2026-12-08): tiap ruangan punya tugasnya sendiri. Kamar: Main, Tidur, Buku, Koleksi. Makan pindah ke Dapur (tab Makan: semua makanan + stok, ikon). Obat pindah ke Mandi. Dekorasi dan Aksesori dibeli/dipasang di Supermarket (tab Dekorasi: Kamar/Dapur/Halaman dengan pratinjau + diskon tema hari ini; tab Baju: aksesori dengan pratinjau pet + diskon). Lencana ruangan ikut pindah (Dapur saat lapar, Mandi saat sakit). | done (belum diuji) | `DecorScreen` dihapus, `DecorShop`/`AccessoryShop` jadi internal; `Screen.SHOP` dihapus |
| 78 | v10.1: masak bisa dibatalkan; bahan kembali ke kulkas | done (belum diuji) | `Engine.cancelCook`, simpanan `cookUsed` (simpanan lama: pakai resep) |
| 79 | v10.1: Dapur tab Bahan: semua bahan (Kebun / Supermarket), stok atau level buka; ketuk bahan = daftar resep yang memakainya (yang belum ketemu tampil ???) | done (belum diuji) | `IngredientTab` |
| 80 | v10.1: Buku Menu: resep yang belum ketemu (termasuk rahasia) menampilkan bahannya + jumlah, nama makanan tetap ??? (usul pengguna) | done (belum diuji) | `RecipeRow` |
| 81 | v10.2 (permintaan pengguna 2026-12-08): animasi foto resep rahasia jadi foto dari atas: taplak kotak-kotak, piring bundar, garpu di serbet, sendok; layar kamera (sudut bidik merapat, kotak fokus putih lalu hijau, "FOKUS..."/"SIAP!"), masakan buram lalu tajam, kilat "CEKREK!", lalu jadi polaroid berisi foto meja yang sama | done (belum diuji) | `Showcase.kt`: `drawFlatLay`, `drawViewfinder`, `disc` |
| 82 | v11 (permintaan pengguna 2026-12-08): musim. Musim Hujan dan Musim Kemarau bergantian tiap minggu (Senin-Minggu, jam HP). Hujan: peluang hujan 4/10; kemarau 1/10. Sayur musiman hanya bisa ditanam di musimnya dan +1 panen kalau dipanen di musimnya (Hujan: bayam, timun, kubis, labu; Kemarau: tomat, cabai, buncis, terong; lainnya kapan saja). Kebun & halaman: rumput kuning + tanah retak saat kemarau, genangan saat hujan. Info musim di kebun, baris atas, dan tab Bahan. Prestasi PANEN_MUSIM (10 panen musiman). | done (belum diuji) | `Season`, `Crop.season`, `Engine.seasonAt/seasonDaysLeft/seasonBonus`, simpanan `seasonHarvests` |
| 83 | v11: 3 buku Pilih Cerita (Misteri Gua Kristal 4 akhir, Pasar Malam Bulan Purnama 4 akhir, Perahu Kertas Kepi 4 akhir): pembaca memilih jalan cerita lewat tombol; halaman bisa digeser; akhir berbeda. Hadiah: akhir pertama +20 koin, akhir baru +10 koin. Rak menampilkan "Akhir x/4". Prestasi AKHIR_SEMUA. | done (belum diuji) | `game/BookPaths.kt` (`StoryNode`, `BookPaths.follow`), `Reading.reachEnding`, `BranchReader`; simpanan `endings` ("BUKU:id") |
| 84 | v12 (permintaan pengguna 2026-12-08, "Cara 1"): main ke rumah teman. Kota > Jalan2 > bagian "Rumah Teman": tombol Main per teman (perlu internet). Pet pergi 1 jam (energi -10), 1x per teman per hari. Selama itu pet muncul di kamar teman (melompat, ada hati) dan teman dapat kabar "Pet X mampir ke rumahmu!" + senang +10 + foto Album. Di Jalan2 terlihat kamar teman: dua pet main lempar bola. Pulang: 5-15 koin, 1 oleh-oleh (kue/es krim/cokelat/puding/kue cokelat), senang +10 ekstra, foto Album. Kedua pemain harus pakai versi baru (versi lama melihatnya sebagai surat kosong). | done (belum diuji) | `Place.RUMAH_TEMAN`, `Engine.canVisit/startVisit/welcomeGuest`, `Social.sendVisit/guests/endVisit`, `drawVisit`, `drawGuest`, `FriendVisits`; dikirim lewat `mail/{uid}` dengan anak `visit` (aturan server tidak berubah); simpanan `visitName/visitCode/visitDay/visitedToday/visits/guestsSeen` |
| 85 | v13 (masukan pengguna 2026-12-09, daftar panjang): pet pergi = tidak bisa masak; kabar header dihapus, ganti pesan krem di tengah yang muncul sebentar (`Toast`); buku lebih kecil di tengah + isi lebih banyak/bergambar; surat di tengah layar saat dibaca; tamu teman memblokir pergi/berkunjung (profil server `awayUntil/hostUntil`), main ke teman 3x/hari; masak 1 porsi, panen 2; resep 2 langkah (bahan olahan Nasi, Roti, Bumbu Halus, Santan, Kaldu) + sandwich/burger/dll; 5 sayur baru, 9 bahan supermarket baru; 14 resep rahasia Nusantara (rendang, soto, sate, tumpeng, dll) dengan Fakta unik di animasi foto; gambar makanan lebih detail (`FoodArt`, `FoodArtB`); harga diseimbangkan; keakraban berhati + gelar; header baru (nama, tahap "Anak Kucing", ikon koin, bar level); judul EGG dihapus; nama di polaroid lebih kecil; musim di Halaman; rumah tema di Depan Rumah (slot RUMAH, 8 rumah); 3 tema baru (Nusantara, Bawah Laut, Negeri Permen); tema lengkap = prestasi + lagu tema (pilih di Pengaturan > Lagu). | done (belum diuji) | `Facts.kt`, `ThemeArt.kt`, `FoodArt*.kt`, `Toast/ToastHost/CoinText` (Widgets), `Sound.setMusic/preview`, `Engine.cookAway/hosting/visitsLeft`, `Social.visitBlocked`, `SocialStore.hearts/title`; simpanan versi 11: `hostUntil, visitCount, music, visitHearts, twoStepCooks, bestHearts` |
| 86 | v14 (arah baru, 2026-12-09): menu ringkas 4 tombol (Rumah = Kamar/Dapur/Mandi bisa digeser, Halaman, Kota, Tugas) + tombol Atur di header; kunci fitur per level (`Feature`: Racik & Jalan2 Lv2, Toko & Buku Lv3, Dekorasi/Baju & Teka-teki Lv4, Teman & Surat Lv5; game Kartu Lv2, Susun Balok Lv3, Kepiting Lv4) dengan gembok + pesan "terbuka di Level X", bar level menampilkan "Berikutnya", layar naik level menjelaskan fitur baru; Tugas = keinginan + Teka-teki Rasa (petunjuk 5 koin, hadiah 40) + misi + prestasi; selera pet per jenis (suka +10 senang, tidak suka -5) + kartu pet (ketuk pet); masakan sendiri +5 senang & XP 5; panel "Hari ini"; pop-up "Apa yang baru"; Buku Resep + Peta Nusantara + Kuis Rasa di Dapur; notifikasi per jenis; cadangan cloud dengan kode pulih; kartu Tentang (IG @zaaaakyyyy, Kirim Saran = DM); mode cepat dihapus; fakta dicek ulang. | done (belum diuji) | `Feature`, `NotifyKind`, `Meta.open/nextUnlock/featuresAt`, `Engine.taste/refreshRiddle/buyClue`, `ui/Tasks.kt`, `ui/About.kt`, `ui/RecipeBook.kt`, `ui/SettingsExtra.kt`, `net/Backup.kt`, `Facts.clues/region`; simpanan versi 12. **Aturan Firebase baru (`backups`) harus ditempel pengguna.** |
| 87 | v14.1 + v15 (2026-12-09): nama masakan tanpa embel-embel (Burger, Pizza, Salad, Nasi Goreng); Chikuro = chicken crispy roll bergaya Jepang (gambar baru, resep Ayam+Tepung+Telur, fakta, petunjuk, peta Jepang). v15: 4 bahan baru (Gula Merah Lv1, Tepung Ketan Lv2, Sagu Lv3, Nangka Muda Lv3) dan 7 resep rahasia daerah (Mie Aceh, Gudeg, Ayam Betutu, Soto Banjar, Tinutuan, Papeda, Se'i) supaya Peta Nusantara terisi dari Aceh sampai Papua (wilayah baru: Aceh, Yogyakarta, Bali, NTT, Kalsel, Manado, Maluku & Papua). Resep lama lebih tepat: Pempek pakai sagu, Klepon & Mochi tepung ketan, Klepon/Wedang Jahe/Es Cendol/Kolak gula merah. | done (belum diuji) | `Food`/`Recipe` (hanya ditambah), `Region`, `Facts`, gambar `ui/FoodArtC.kt`, `NEWS_KEY = "v15"` |
| 88 | v16 (2026-12-09): tombol "Atur" jadi ikon gerigi (`GearButton`); tombol Instagram dihapus, tinggal "Kirim Saran via DM"; tanaman kebun digambar ulang 12x12 detail per tahap (benih, tunas, tumbuh per jenis, panen per jenis) di `ui/CropArt3.kt`; lagu awal baru: lullaby F mayor pelan, gelombang PLUCK (kotak musik) + echo, bass arpeggio segitiga; label "Lagu tenang". | done (belum diuji) | `NEWS_KEY = "v16"` |
| 89 | v17 (2026-12-09): bug pedagang diskon (barang tema terkunci level tetap bisa dibeli) diperbaiki di `Meta.buyOffer` + tombol; slot baru `DecorSlot.MANDI` (pilih satu, `DecorSlot.single`) dengan 8 kamar mandi bertema (`ui/ThemeBath.kt`), tab "Mandi" di Dekorasi; ruangan bertema (dinding kamar, hiasan dapur terbanyak, kamar mandi) dapat hiasan atas sesuai tema (`ui/ThemeTop.kt`) menggantikan lampu/bendera acara; gembok kecil di semua tombol terkunci (`PixelButton(locked)`); pratinjau pedagang untuk rumah/halaman/kamar mandi. | done (belum diuji) | `NEWS_KEY = "v17"` |
| 90 | v18 (2026-12-09): ikon kuas (`BrushButton`, terkunci sampai fitur GAYA Lv4) di baris ruangan Rumah dan di Halaman; membuka `DecorPicker` (pratinjau ruangan + pasang/lepas dekorasi milik sendiri untuk ruangan itu). Membeli tetap di Supermarket > Dekorasi. `GearButton` kini memakai `PixelIconButton`. | done (belum diuji) | `NEWS_KEY = "v18"` |
| 91 | v19 (2026-12-10): evaluasi kode. Engine.kt (1.416 baris) dipecah jadi 12 file `*Rules.kt` per topik tanpa mengubah angka/aturan; Engine.kt tinggal angka + pintu masuk (217 baris), jadi layar tidak diubah. Tutorial 6 halaman saat pertama pasang (`ui/Tutorial.kt`, simpanan `tutorialDone`, simpanan lama = sudah), bisa dibuka lagi di Pengaturan > Cara Main. `EVALUASI.md` berisi 13 temuan bug + saran perapian (belum dikerjakan, menunggu persetujuan). | done (belum diuji) | `NEWS_KEY = "v19"` |
| 92 | v20 (2026-12-10): perbaikan bug dari `EVALUASI.md` (12 dari 13; kinerja gambar ulang ditunda). Kirim surat & main ke teman tidak terputus saat pindah layar (`withContext(NonCancellable)`, `Social.Sent` OK/FAILED/LATER, batas 15 detik); kunjungan: pet berangkat dulu, `Engine.undoVisit` kalau gagal; hapus teman juga hapus `outgoing`; alarm surat diingat (`Reminders.letterTimes`); notifikasi keinginan tanpa nama makanan; kode cadangan baru disimpan + diberitahukan; data sosial rusak disisihkan; siram kebun setelah hujan; baca ulang buku: hadiah sekali sehari per buku (simpanan `rereadDay/rereadToday`); CI tidak menerbitkan APK berkunci sementara. | done (belum diuji) | `NEWS_KEY = "v20"` |
| 93 | v21 (2026-12-10): **Cita-cita pet + Buku Harian** (rancangan di `RANCANGAN_CITA_CITA.md`, disetujui pengguna). Tiap pet menetas dengan 1 mimpi sesuai sifat (`Dream`, 11 mimpi, `game/DreamRules.kt`), dihitung sejak menetas; terwujud = +30 senang, +30 koin, foto Album, peluang telur langka +1 tingkat. Buku Harian: maks 4 baris per hari + 1 fakta asal masakan, 20 halaman, dibuka dari kartu pet (`ui/Diary.kt`). Kenangan mencatat mimpi (Terwujud/Belum sempat). Pet lama dapat mimpi dihitung dari hari update. Simpanan lama aman (field `opt*`). | done (belum diuji) | `NEWS_KEY = "v21"` |
| 94 | v22 (2026-12-10): ikon gear baru (15x15 berbayang; `PixelIconButton` kini menyesuaikan ukuran ikon). Gambar baru untuk dekorasi biasa di `ui/DecorArt.kt`: dinding biru/hijau/bintang + list kayu, karpet oval berumbai, kasur, lampu dinding, lukisan, rak buku, akuarium, tanaman besar, bola; dapur: tirai, kemangi, rak bumbu, jam (pindah ke atas kulkas), lampu gantung; semua hiasan halaman. Perabot lantai kamar ditata otomatis (`floorLayout`): bergeser supaya tidak bertumpuk, kasur tetap di kiri. Pratinjau gambar dibuat dengan transpiler Python kecil (di luar repo). | done (belum diuji) | `NEWS_KEY = "v22"` |
| 8 | Uji di HP (dilakukan pengguna) | todo | v7 perlu dicek: update dari v6 tanpa kehilangan data, naik level + dialog, tema/baju, pedagang, kotak misterius, Mancing, Masak Kilat, notifikasi baru, pemandangan gunung. |

## Riwayat build

| Run | Commit | Hasil | Catatan |
|---|---|---|---|
| 33 | ee3813a | sukses | v0.20 (perbaikan 12 bug dari EVALUASI.md). APK 2,47 MB. Lolos pada percobaan pertama. |
| 34 | 6cbc363 | sukses | v0.21 (cita-cita pet + buku harian). Lolos pada percobaan pertama, 1m 56s. |
| 35 | a70a235 | sukses | v0.22 (gear baru, dekorasi dipercantik, tata letak kamar). APK 2,48 MB. Lolos pada percobaan pertama. |
| 32 | 4e9b617 | sukses | v0.19 (Engine dipecah jadi 12 file aturan, tutorial pertama pasang, EVALUASI.md). APK 2,47 MB. Lolos pada percobaan pertama. |
| 31 | 58c22e5 | sukses | v0.18 (ikon kuas per ruangan). APK 2,45 MB (isi dicek). |
| 30 | f507f01 | sukses | v0.17 (kamar mandi bertema, hiasan atas tema, gembok, bug pedagang). APK 2,45 MB. |
| 29 | 0c7edde | sukses | v0.16 (gerigi, kebun detail, lagu tenang). APK 2,42 MB; ukuran sama dengan build 27-28 karena APK diratakan per blok 4 KB (isi sudah dicek: string baru ada di dex). |
| 28 | 778e497 | sukses | v0.15 (masakan daerah, bahan baru). APK 2,42 MB. |
| 27 | 2ff28e4 | sukses | v0.14.1 (nama masakan polos, Chikuro). APK 2,42 MB. |
| 26 | 78945b1 | sukses | **v0.14** (arah baru: menu 4 tombol, kunci per level, Tugas + Teka-teki Rasa, selera pet, Buku Resep + Peta Nusantara + Kuis Rasa, cadangan cloud, notifikasi per jenis, kartu Tentang). APK 2,42 MB. |
| 25 | 467bc9f | gagal | Teks tab Kota terpotong baris (`"$label` + baris baru) di Town.kt. Satu-satunya error. |
| 24 | a7c1eae | sukses | **v0.13** (masukan panjang 2026-12-09: resep 2 langkah, masakan Nusantara + fakta unik, gambar makanan detail, rumah & lagu tema, 3 tema baru, keakraban teman, pesan krem, buku bergambar). APK 2,37 MB. |
| 23 | 9e95ea8 | gagal | v0.13: `import com.telurku.app.game.Facts` lupa di Kitchen.kt. Satu-satunya error. |
| 22 | 0e4c684 | sukses | **v0.12** (main ke rumah teman: pet pergi 1 jam, muncul di kamar teman, pulang bawa oleh-oleh + foto). APK 2,29 MB. Lolos pada percobaan pertama. |
| 21 | d1e9b57 | sukses | **v0.11** (musim hujan/kemarau + sayur musiman, 3 buku Pilih Cerita). APK 2,29 MB. Lolos pada percobaan pertama. |
| 20 | 0cacb53 | sukses | **v0.10.2** (animasi foto resep rahasia dari atas: meja kotak-kotak, layar kamera dengan fokus, polaroid). APK 2,28 MB. Lolos pada percobaan pertama. |
| 19 | c703380 | sukses | **v0.10.1** (tiap ruangan punya tugas sendiri: makan di Dapur, obat di Mandi, dekorasi/baju di Supermarket; batal masak; tab Bahan; resep belum ketemu tampil bahannya). APK 2,28 MB. Lolos pada percobaan pertama. |
| 18 | 219bb47 | sukses | **v0.10** (perpustakaan 20 buku + sampul pixel + kuis, Supermarket 4 tab). APK 2,28 MB. Lolos pada percobaan pertama. |
| 17 | 3025aab | sukses | **v0.9.1** (notifikasi tepat waktu lewat alarm, cek 15 menit, satu notifikasi per kabar, kabar keinginan/mandi/ulang tahun). APK 2,20 MB. Lolos pada percobaan pertama. |
| 16 | a93823a | sukses | **v0.9** (resep rahasia, sayuran, kulkas, masak 1-3 menit, stok supermarket + hiasan halaman, animasi foto makanan, perbaikan ketuk/teks/bunyi). APK 2,18 MB (ukuran hampir sama dengan build 15; kompilasi Kotlin tetap berjalan penuh, 46 task). Lolos pada percobaan pertama. |
| 15 | 9b286f6 | sukses | **v0.8.1** (Halaman + kotak surat bergoyang, Kantor Pos di Kota, perangko bergambar, stempel, animasi kirim & buka surat, tampilan surat). APK 2,18 MB. Lolos pada percobaan pertama. |
| 14 | 3357dca | sukses | **v0.8** (Teman: kode pemain, daftar teman, Kantor Pos surat + stiker + perangko, notifikasi surat). APK 2,15 MB (naik karena Firebase). Lolos pada percobaan pertama. |
| 13 | e388de2 | sukses | **v0.7.3** (Butik dihapus, belanja lewat Dekorasi; tembok dapur; nasi 3 koin). APK 1,17 MB. Lolos pada percobaan pertama. |
| 12 | e2474b7 | sukses | **v0.7.2** (awan tidak keluar gambar, Pedagang lebih detail + status Terjual). APK 1,17 MB. Lolos pada percobaan pertama. |
| 11 | b47a77e | sukses | **v0.7.1** (Kota satu menu luar + Butik, kamar kosong saat pergi, latar kota halus, header + kabar, tombol seragam, tanpa "?", Pengaturan). APK 1,17 MB. Lolos pada percobaan pertama. |
| 10 | 2c44e34 | sukses | **v0.7** (level, tema + baju, beruntun, pedagang, kotak misterius, ulang tahun, album, Mancing, Masak Kilat, tata letak baru, pemandangan halus, notifikasi kabar baik). APK 1,17 MB. Lolos pada percobaan pertama. |
| 9 | 6dcc37f | sukses | **v0.6** (ruangan, Racik/Buku Menu, Supermarket, Pasar, kamar mandi, kebun 2 halaman, misi, nama egg). APK 1,14 MB. Lolos pada percobaan pertama. |
| 8 | 8b30617 | sukses | **v0.5** (masukan pengguna: masak, jual, 3 game baru, hitung mundur, huruf pixel, 9 aksesori, perbaikan koin). APK 1,08 MB. Kunci permanen. Peringatan: `enableStrongSkippingMode` usang, tetap jalan. |
| 7 | f38eddc | sukses | File rilis sekarang `egg.apk`, ikon telur lebih besar. APK 1,07 MB. |
| 6 | 765014a | sukses | **v0.4** (suara, prestasi, kebun, jalan-jalan, R8, targetSdk 35). **APK 1,07 MB.** Kunci permanen. Perlu diuji: simpanan lama tetap terbaca setelah R8. |
| 5 | 6880e6e | gagal | v0.4: `when` di `Sprites.food` belum punya cabang WORTEL/JAGUNG/STROBERI. Diperbaiki dengan memakai gambar `CropArt`. |
| 4 | 473820a | sukses | **v0.3** (Kelinci, Pinguin, Naga Emas, dekorasi kamar, cuaca, event). Kunci permanen. |
| 3 | d953a6e | sukses | **v0.2** (koin, toko, aksesori, 2 mini-game baru, kode simpanan, mode cepat). Kunci permanen. |
| 2 | 50328fc | sukses | **Tanda tangan permanen aktif** (secrets terbaca). APK aman dipasang di HP. |
| 1 | 7e03079 | sukses | Kompilasi lolos. Secrets signing belum diisi, jadi APK memakai kunci sementara (nanti harus uninstall sebelum pasang versi bertanda tangan permanen). |

## Ide / TODO berikutnya
- **Tantangan skor lewat surat ("Cara 2", ide pengguna 2026-12-08, belum dibuat):** main mini-game, kirim skor ke teman lewat Kantor Pos, teman mencoba mengalahkan; pemenang dapat hadiah.
- Berkunjung ke rumah teman (dijelaskan ke pengguna 2026-12-08, belum diputuskan): profil teman perlu menyimpan dekorasi terpasang; layar lihat kamar/halaman teman (hanya lihat); tinggalkan 1 hadiah kecil per hari yang muncul di kotak surat teman.

- **Teman tahap 2: Taman** (ketemuan realtime berdua, hanya dengan teman yang sudah tukar kode). Tahap 3: Berkunjung.
  Batas: uid anonim hilang kalau aplikasi di-uninstall (kode baru); paket gratis maks 100 koneksi bersamaan
  (aplikasi memutus koneksi saat di latar belakang).
- **Mode teman/pasangan (ide awal, tahap 1 sudah jadi di v8):** masing-masing tetap punya pet sendiri di HP sendiri,
  lalu saling berinteraksi. Rencana: Firebase sebagai "kotak surat" (profil pet + kiriman), berteman lewat kode
  seperti EGG-4821, game tetap jalan offline. Fitur bertahap: (1) Teman + Kirim Hadiah + Keakraban,
  (2) Berkunjung + Mini-game Tanding, (3) Jalan-jalan Berdua + Telur Persahabatan (warna campuran).
  Perlu: pengguna membuat proyek Firebase sendiri, izin INTERNET, APK naik ~1-2 MB.

- Widget layar utama (ditunda pengguna).
- Ekspresi wajah lebih beragam, animasi makan, ulang tahun pet, foto pet untuk dibagikan.
- Lebih banyak hewan (mis. unicorn, kura-kura) dan mini-game.
- Supaya tidak dianggap berbahaya saat dipasang: pengguna bisa daftar Android developer verification
  (akun Limited Distribution, maks 20 perangkat) atau terbitkan di Play Store. Berlaku di Indonesia sejak 30 Sep 2026.
- Ekspresi wajah lebih beragam (senang/sedih) di sprite.
