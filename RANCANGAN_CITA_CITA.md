# Rancangan: Cita-cita Pet + Buku Harian (draf, belum dibangun)

**Tujuan game:** merawat sahabat kecil, sambil tanpa sadar belajar hal baru.
Fitur ini memberi tiap pet sesuatu untuk digapai selama hidupnya (sekitar 13 hari).

## 1. Aturan dasar

- Begitu menetas, pet mendapat **1 cita-cita**, dipilih dari 2 pilihan sesuai sifatnya.
- Kemajuan dihitung **sejak pet itu menetas** (pet lama tidak ikut terhitung).
- Target dibuat **santai**: cukup tercapai kalau bermain sebentar tiap hari.
- Tercapai → pesta kecil, pet sangat senang, foto "Mimpi terwujud" di Album.
- Saat pensiun: cap **"Mimpinya terwujud"** atau **"Belum sempat"** di Buku Kenangan. Tidak ada hukuman.
- Pet yang sedang hidup saat update: langsung diberi cita-cita, dihitung mulai hari itu.

## 2. Daftar cita-cita

| Sifat | Cita-cita | Target | Pilar |
|---|---|---|---|
| Rakus | **Pencicip Ulung**: "Aku ingin mencicipi banyak masakan!" | makan 8 masakan berbeda | Info baru |
| Rakus | **Koki Kecil**: "Aku ingin lihat kamu masak terus!" | masak 10 kali | Mikir |
| Ceria | **Penjelajah**: "Aku ingin ke pantai, hutan, dan gunung!" | 3 tempat, masing-masing sekali | Senang |
| Ceria | **Juara Main**: "Ayo main sampai puas!" | main 15 mini-game | Senang |
| Pemalas | **Kamar Impian**: "Aku ingin kamar paling nyaman." | 4 dekorasi terpasang di kamar | Senang |
| Pemalas | **Pendengar Dongeng**: "Bacakan aku cerita, ya." | selesai baca 5 kali | Info baru |
| Manja | **Disayang**: "Penuhi keinginanku, ya!" | penuhi 6 keinginan | Senang |
| Manja | **Kenali Aku**: "Tebak makanan kesukaanku!" | temukan 4 selera (suka/tidak suka) | Mikir |
| Jorok | **Petani Lumpur**: "Aku suka main tanah di kebun!" | panen 10 kali | Mikir |
| Jorok | **Wangi Sekali Saja**: "Kali ini aku mau mandi... mungkin." | mandi 10 kali | Senang |
| Naga Emas (khusus) | **Keliling Nusantara**: "Aku ingin rasa dari banyak daerah!" | cicipi masakan dari 5 daerah | Info baru |

Catatan:
- Cita-cita yang butuh fitur terkunci level (Buku Lv3, Dekorasi Lv4) diganti pilihan lainnya kalau fitur itu belum terbuka.
- Cita-cita yang butuh teman **tidak dipakai**, supaya tidak ada yang terhalang karena tidak punya teman.

## 3. Hadiah (usulan, bisa diubah)

- Saat tercapai: Senang +30, +30 koin, foto Album.
- Saat pensiun dengan mimpi terwujud: surat perpisahan khusus + **peluang telur langka sedikit naik** (sama seperti wujud Bintang).

## 4. Buku Harian

- Satu halaman per hari hidup pet, ditulis dengan suara si pet. Maksimal 4 baris pendek.
- Isi diambil dari kejadian hari itu: makan apa, ke mana, baca apa, panen apa, perasaannya.
- Tiap halaman punya **1 fakta kecil** dari masakan atau buku hari itu (dari `Facts.kt` yang sudah ada).
- Baris terakhir selalu kemajuan cita-cita.
- Dibuka dari kartu pet (ketuk pet) → **Buku Harian**.

### Contoh (Mochi, Kucing, sifat Rakus, cita-cita Pencicip Ulung)

**Hari 1**
> Aku baru menetas! Dunia luas sekali.
> Aku makan ikan. Enak!
> Mimpiku: cicipi 8 masakan. (1/8)

**Hari 4**
> Hari ini aku makan Rendang. Pedas... tapi enak.
> Katanya Rendang asalnya dari Sumatra Barat.
> Tadi aku main Tangkap Buah. Dapat 12!
> Mimpiku: 5/8 masakan.

**Hari 9**
> Hujan seharian. Aku tidur siang lama sekali.
> Kamu masak Klepon. Ada gula merah di dalamnya!
> Mimpiku terwujud! Terima kasih, ya!

**Halaman kalau hari itu sepi**
> Hari ini sepi. Aku menunggumu...
> Mimpiku: 6/8 masakan.

## 5. Buku Kenangan (Buku Koleksi yang diperluas)

Tiap pet yang pensiun tercatat:
> **Mochi** · Kucing Bintang · 13 hari
> Mimpi: Pencicip Ulung · **Terwujud**
> "Terima kasih sudah memberiku makanan enak setiap hari."

## 6. Yang dibangun (perkiraan)

- `game/DreamRules.kt` (baru): pilih cita-cita, hitung kemajuan, cek saat pensiun, susun buku harian.
- `Model.kt` + `Store.kt`: isian baru (cita-cita, titik awal hitungan, daftar makanan/tempat pet ini, halaman harian). Simpanan lama aman.
- UI: baris cita-cita di kartu pet + kamar, layar Buku Harian, Buku Kenangan di Koleksi.
- Satu kali build.
