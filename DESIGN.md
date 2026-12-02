# PreLuv V4 Design System dan Spesifikasi UI/UX (DESIGN.md)

## 1. Produk, Pengguna, dan Tujuan V4

PreLuv adalah aplikasi jual beli pakaian preloved antarmahasiswa di Malang untuk mata kuliah Pengembangan Aplikasi Mobile (Android Kotlin dan Jetpack Compose, target patokan 360 dp dengan adaptasi 320 dp hingga 412 dp, disiapkan untuk presentasi prototipe iPhone 16 Pro 402 x 874 pt). Versi V4 merombak total kelemahan visual dan alur dari V3 berdasarkan 20 temuan QA pada dokumen PRELUV_QA_KNOWLEDGE_CENTER.md. Pembaruan utama mencakup penggabungan layar Onboarding 3 dengan layar Buat Akun bergaya Pic 1, perombakan halaman Profil bergaya Pic 2, peningkatan bilah navigasi bawah menjadi kapsul kaca cair interaktif bergaya Pic 11, pembersihan total AI-slop pil sesuai panduan Unslop, penggantian ikon ke bahasa garis tipis @hairline/icons, penambahan Editor Foto sebelum unggah, perbaikan menyeluruh kontras Dark Mode, serta dukungan salinan bilingual Indonesia dan Inggris (ID/EN).

## 2. Arah Visual, Prinsip Unslop, dan Pagar Anti-Pil

DESIGN READ: ENERGY=2 RHYTHM=2 MOTION=2 | FOCAL MECHANISM: Quiet porcelain and obsidian surfaces framing garment photography and a single interactive Pic 11 fluid liquid glass bottom capsule with sliding lens indicator.

Seluruh layar V4 menerapkan disiplin Unslop sembilan tahap: satu momen visual cerah pada tiap layar (foto pakaian, ilustrasi header auth, atau lensa kaca cair aktif) dikelilingi krom netral yang tenang. Penggunaan bentuk pil penuh (radius 9999 dp) dilarang pada metadata produk, indikator langkah penjual, status unggahan kartu, filter sekunder, dan baris aksi. Radius dikunci ke skala konsentris yang jelas: 10 hingga 12 dp untuk kolom isian, tombol formulir, dan gambar dalam kartu, 16 hingga 20 dp untuk kartu kelompok dan pratinjau, serta 24 hingga 28 dp untuk lembar bawah dan dialog modal. Bentuk kapsul penuh hanya diizinkan pada dua elemen yang memiliki alasan hirarki jelas: bilah navigasi kaca cair bawah (Pic 11) dan tombol aksi utama pada layar Buat Akun (Pic 1).

| Area Perombakan V4 | Masalah di V3 | Standar V4 Terkunci | Acuan |
| --- | --- | --- | --- |
| Auth dan Onboarding 3 | Layar Mulai/Masuk terpisah dan kolom rekomendasi sandi kustom memecah fokus | Onboarding 1 dan 2 memakai panah gerak pegas, lalu langkah 3 langsung menyatu ke kartu Buat Akun dengan header organik Alpine Emerald, tombol Google di dalam aplikasi, input Nama Depan/Belakang, Email, Sandi, serta opsi peran Pembeli atau Penjual | Pic 1 dan Temuan QA 2, 3, 4, 7 |
| Profil Pengguna | Layout penuh kotak dan pil acak tanpa pengelompokan jelas | Header judul tengah, kartu identitas tunggal (foto bulat, nama, email, kecamatan GPS), diikuti grup kartu putih/obsidian bersih untuk Akun, Preferensi (Tema Light/Dark, Bahasa ID/EN), dan Bantuan dengan baris 52 dp serta panah kanan | Pic 2 dan Temuan QA 5, 6, 9, 20 |
| Bilah Navigasi Bawah | Bilah tab datar, kilatan putih saat klik berulang, belum responsif | Kapsul kaca cair gelap/terang bergaya Pic 11 dengan lensa indikator geser yang membungkus tab aktif, sorotan tepi spekular tipis, tombol aksi terpisah opsional, dan zero white flash pada ketukan tab berulang | Pic 11 dan Temuan QA 8, 18 |
| Alur Jual dan Editor Foto | Tiga pil langkah, bug kursor teks contoh, banner gagal statis, slot cacat wajib, kontras gelap rusak | Indikator langkah garis bersih (tanpa pil), placeholder asli pada input kosong, Editor Foto (potong, putar, balik, kuas penanda), slot 4 Bukti Cacat opsional untuk kondisi Baik/Seperti Baru, dan dialog serta pratinjau penuh token Dark Mode | Pic 3, 4, 5, 6 dan Temuan QA 10 sampai 15 |
| Katalog Pembeli | Metadata pil menumpuk, banner penawaran Bella hardcoded, listing baru tidak sinkron lintas akun | Kartu katalog bersih tanpa pil metadata (ukuran dan kecamatan berupa teks meta tenang), hapus banner Bella statis, dukung katalog contoh awal dan sinkronisasi listing terbit lintas akun | Temuan QA 1, 7, 16, 17 |
| Bahasa Ikon dan Salinan | Ikon tebal tidak konsisten dan teks terasa kaku ala AI | Standarisasi penuh @hairline/icons stroke 1.5 px dengan sudut membulat, penulisan ulang salinan sesuai Copywriting 2.0 tanpa tanda seru, dan sakelar Bahasa ID/EN | Temuan QA 19, 20 |

## 3. Token Warna Dual-Mode (Light dan Dark, Terukur WCAG 2.2)

Seluruh pasangan warna di bawah telah diukur langsung menggunakan contrast-check.py dari antislop-human. Tidak ada satu pun komponen yang boleh memakai warna terang statis di atas mode gelap.

| Token Variabel | Mode Light | Mode Dark | Rasio Kontras Terukur (Light / Dark) | Kegunaan |
| --- | --- | --- | --- | --- |
| color/background | #F5F6F8 | #0B0D10 | 17.22:1 / 17.97:1 (PASS) | Kanvas dasar layar dan latar transisi |
| color/surface | #FFFFFF | #151920 | 18.62:1 / 16.28:1 (PASS) | Kartu kelompok, formulir, dan dialog modal |
| color/stage | #ECEFF3 | #1F252F | 16.14:1 / 14.22:1 (PASS) | Panggung foto 4:5, slot kosong, dan elevasi tingkat dua |
| color/input/fill | #F2F4F7 | #1F252F | 4.51:1 / 5.09:1 (PASS Placeholder) | Latar kolom isian formulir tanpa garis berat |
| color/text/primary | #111315 | #F4F6F9 | 18.62:1 / 16.28:1 (PASS) | Judul layar, nama barang, harga, dan isi input |
| color/text/secondary | #5B6470 | #9AA4B2 | 6.00:1 / 6.99:1 (PASS) | Label grup, kecamatan, dan keterangan pendukung |
| color/text/rule | #475467 | #CBD5E1 | 7.58:1 / 11.87:1 (PASS) | Teks daftar aturan konten pada layar Pratinjau |
| color/text/placeholder | #667085 | #8B95A5 | 4.51:1 / 5.09:1 (PASS) | Teks placeholder asli saat input masih kosong |
| color/action/primary | #0E6B50 | #16A377 | 6.49:1 / 5.83:1 (PASS) | Aksen Alpine Emerald dan tombol aksi utama |
| color/action/primary_fg | #FFFFFF | #061510 | 6.49:1 / 5.83:1 (PASS) | Teks di atas tombol aksi utama |
| color/action/selected | #E6F4EF | #123D31 | 7.45:1 / 8.61:1 (PASS) | Latar indikator terpilih halus dan status tersedia |
| color/action/selected_fg | #0B5842 | #86EFAC | 7.45:1 / 8.61:1 (PASS) | Teks di atas latar terpilih |
| color/ink/dark | #111315 | #F4F6F9 | 18.62:1 / 17.97:1 (PASS) | Tombol Buat Akun kontras tinggi bergaya Pic 1 |
| color/ink/fg | #FFFFFF | #0B0D10 | 18.62:1 / 17.97:1 (PASS) | Teks di atas tombol kontras tinggi |
| color/auth/banner | #0E6B50 | #0D523E | 6.49:1 / 8.46:1 (PASS) | Panggung header organik layar Buat Akun |
| color/glass/bar | #EEF1F5 | #181E27 | 6.79:1 / 11.28:1 (PASS Inactive) | Dasar kapsul kaca cair navigasi bawah |
| color/glass/lens | #FFFFFF | #2A3340 | 8.44:1 / 12.76:1 (PASS Active) | Lensa geser kaca cair tab aktif |
| color/border/subtle | #1113151A | #FFFFFF1F | Alpha border adaptif | Garis pemisah tipis dan bingkai kartu |
| color/border/control | #85909E | #64748B | 3.24:1 / 3.70:1 (PASS UI 3:1) | Garis tepi tombol sekunder dan kontrol fokus |
| color/status/reserved_bg | #FEF3C7 | #3B2B0B | 6.15:1 / 9.48:1 (PASS) | Latar status dipesan dan peringatan aktif nyata |
| color/status/reserved_fg | #854D0E | #FCD34D | 6.15:1 / 9.48:1 (PASS) | Teks status dipesan dan peringatan aktif nyata |
| color/status/error_bg | #FEE2E2 | #3F1519 | 6.80:1 / 8.30:1 (PASS) | Latar kegagalan nyata dan aksi keluar/hapus |
| color/status/error_fg | #991B1B | #FCA5A5 | 6.80:1 / 8.30:1 (PASS) | Teks kegagalan nyata dan tombol destruktif |

## 4. Tipografi, Ikonografi @hairline/icons, dan Spasi

Antarmuka memakai satu keluarga huruf utama Allo (Regular 400, Medium 500, SemiBold 600, Bold 700) dengan angka tabular untuk harga dan ukuran sentimeter. Ukuran teks dikunci ke skala ringkas: judul utama 26 hingga 28 pt Bold, judul layar 20 pt SemiBold, harga 17 hingga 20 pt Bold, judul bagian 15 hingga 16 pt SemiBold, isi 14 hingga 15 pt Regular, dan meta 12 hingga 13 pt Medium. Tidak ada huruf kapital penuh dengan jarak lebar pada label bagian dan tidak ada miring untuk penekanan.

Seluruh ikon berpindah ke spesifikasi garis tipis @hairline/icons: stroke seragam 1.5 px, round cap, round join, kotak optik 20 x 20 dp pada baris daftar dan bilah atas, serta 22 x 22 dp pada kapsul navigasi bawah. Warna ikon selalu mengikuti peran teks di sampingnya (primer untuk aktif, sekunder untuk pasif) tanpa blok warna latar atau emoji dekoratif.

Skala spasi mengikuti kelipatan 4 dp: margin tepi layar 20 dp, jarak antarblok 16 hingga 20 dp, tinggi baris daftar Profil 52 dp, tinggi kolom input 50 dp, tinggi tombol utama 52 dp, dan target sentuh minimal 48 x 48 dp.

## 5. Spesifikasi Komponen Inti V4

### A. Layar Buat Akun Terpadu (Pic 1 Adaptasi PreLuv)

Layar Buat Akun menggantikan Onboarding langkah 3 dan menghilangkan layar Mulai/Masuk terpisah. Bagian atas menampilkan header warna Alpine Emerald (#0E6B50 Light / #0D523E Dark) dengan dua bentuk lengkung organik lembut beraksen sage dan pasir di sudut kiri dan kanan serta judul tengah "Buat Akun" atau "Create an account". Lembar putih atau obsidian bertumpu di atas header dengan sudut atas 28 dp dan memuat tombol "Lanjutkan dengan Google" bergaris tipis, pemisah "atau", pilihan segmen peran Pembeli atau Penjual, kolom Nama Depan dan Nama Belakang sejajar, kolom Email, kolom Kata Sandi dengan tombol mata terpisah di sisi kanan (tanpa kotak rekomendasi kata sandi kustom), tombol utama kontras tinggi "Buat Akun", keterangan kebijakan ringkas, dan tautan "Sudah punya akun? Masuk di sini".

### B. Layar Profil Terkelompok (Pic 2 Adaptasi PreLuv)

Layar Profil menempatkan judul "Profil" di tengah atas, diikuti kartu identitas tunggal beradius 20 dp yang menampilkan foto profil bulat 60 dp, nama pengguna, email, dan kecamatan Malang hasil deteksi GPS. Di bawahnya tersusun tiga kelompok kartu bersih dengan judul bagian datar di luar kartu: kelompok Akun (Kelola Profil, Keamanan dan Sandi, Notifikasi, Bahasa dengan nilai kanan ID atau EN), kelompok Preferensi (Peran Aktif, Tema dengan nilai kanan Terang atau Gelap, Lokasi COD Malang), dan kelompok Bantuan (Pusat Bantuan, Keluar Akun). Setiap baris dipisahkan garis hairline 1 px di bagian dalam kartu tanpa satu pun pil dekoratif.

### C. Bilah Navigasi Kaca Cair Interaktif (Pic 11)

Bilah bawah mengambang 16 dp di atas Home Indicator sebagai kapsul kaca cair beradius penuh setinggi 64 dp dengan efek blur latar radius 38 hingga 40, garis tepi spekular 1 px di sisi atas-kiri dan bawah-kanan, serta bayangan ambient lembut. Tab aktif dibungkus lensa kaca oval yang meluncur mulus saat berpindah tab (spring damping 0.78, stiffness 380) dengan ikon Hairline dan label pendek di bawahnya. Di sisi kanan dapat berdiri tombol bulat kaca terpisah (diameter 56 dp) untuk aksi cepat pencarian atau tambah jual sesuai konteks peran. Mengetuk tab yang sedang aktif tidak memicu rekomposisi putih dan hanya menjalankan penyegaran halus pada tab Katalog, Jual, atau Chat.

### D. Alur Penjual Tanpa Pil dan Editor Foto

Header layar Jual memakai langkah berurutan tipis dengan garis progres datar (Jenis, Ukuran, Foto) tanpa tiga pil kapsul. Seluruh TextField diawali nilai kosong dan memakai placeholder sejati. Setelah pengguna memilih foto, layar Editor Foto terbuka dengan kanvas foto 4:5, bingkai potong 3x3, empat tombol alat bergaris tipis (Potong, Putar, Balik, Tandai Cacat), serta tombol Simpan. Pada layar Unggah Foto, empat slot tersusun 2x2 dengan sudut konsentris 12 dp di dalam kartu 18 dp, label nomor di bawah foto, status teks tenang (tanpa pil "Terunggah"), slot 4 bertanda Opsional untuk kondisi Baik atau Seperti Baru, dan tanpa banner peringatan statis. Layar Pratinjau dan Dialog Terbitkan memakai permukaan adaptif penuh Light/Dark sehingga teks aturan dan tombol konfirmasi selalu memenuhi rasio minimal 4.5:1.

### E. Katalog Pembeli Bersih (Unslopped)

Bagian atas menampilkan identitas PreLuv, kecamatan GPS aktif sebagai teks interaktif ringkas dengan ikon pin garis tipis, kolom pencarian bersih, dan bilah kategori garis bawah/segmen tenang tanpa gerombolan pil. Kartu produk 2 kolom memakai rasio foto 4:5 dengan radius konsentris, judul 1 baris, harga tebal tabular, serta satu baris meta datar berisi ukuran dan kecamatan tanpa lencana kapsul menumpuk. Seluruh banner promo statis seperti penawaran Bella dihapus total.

## 6. Dukungan Bahasa (ID / EN) dan Verifikasi

Seluruh string antarmuka disusun melalui kamus bilingual ID dan EN yang dapat diubah langsung dari halaman Profil tanpa memuat ulang aplikasi. Semua salinan melewati pemeriksaan Copywriting 2.0: kata kerja aktif, panjang rata-rata di bawah 25 kata, bebas tanda seru, bebas kata pengisi AI, dan bebas titik akhir pada label pendek serta sel tabel. Verifikasi visual V4 dilakukan melalui skrip multi-kursor FigFast build_v4_overhaul.py dengan ekspor PNG ke folder shots_v4 pada kedua mode Light dan Dark.
