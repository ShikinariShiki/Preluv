# Panduan Kerja Tim PreLuv (Kevin, Lingga, dan Jeje)

Panduan ini dibuat supaya Kevin, Lingga, dan Jeje bisa langsung mengerti cara memakai *master prompt*, membaca desain di Figma, menjalankan proyek di Android Studio, lalu menggabungkan kode ke [GitHub PreLuv](https://github.com/ShikinariShiki/Preluv) tanpa bentrok sebelum 13 Desember 2026. Ikuti urutan langkah dari atas ke bawah agar tidak ada bagian yang tertinggal atau error saat dijalankan.

## 1. Pembagian Tugas dan Urutan Mulai

Karena repositori GitHub PreLuv saat ini masih kosong, Kevin harus menyiapkan fondasi proyek dan mendorongnya ke cabang "main" terlebih dahulu. Setelah cabang "main" terisi, Lingga dan Jeje baru menyalin repositori tersebut lalu mengerjakan bagiannya masing-masing secara bersamaan.

| Anggota | Tugas Utama | Cabang Git | File Master Prompt JSON | Halaman Figma |
| --- | --- | --- | --- | --- |
| Kevin (Tahap 1) | Proyek Android, SQL Supabase, Tema, dan Layar Masuk/Onboarding | main | PROMPT_ANGGOTA_3_KEVIN_FOUNDATION_ADMIN.json | Halaman 01 dan Halaman 03 Baris 1 |
| Lingga | Fitur Penjual (Jual Baju, Ukuran, Foto 4 Sudut, Terima Tawaran) | feat/modul-1-seller | PROMPT_ANGGOTA_1_SELLER.json | Halaman 04 (7 layar dan 4 overlay) |
| Jeje | Fitur Pembeli (Katalog, Filter, Detail, Favorit, Chat, COD) | feat/modul-2-buyer | PROMPT_ANGGOTA_2_BUYER.json | Halaman 03 Baris 2 sampai 4 (8 layar dan 8 overlay) |
| Kevin (Tahap 2) | Fitur Admin (Kategori, Moderasi Barang/Laporan, Blokir, Hapus Akun) | feat/modul-3-admin | PROMPT_ANGGOTA_3_KEVIN_FOUNDATION_ADMIN.json | Halaman 05 (7 layar dan 5 overlay) |

## 2. Langkah Pertama Khusus Kevin (Wajib Sebelum Lingga dan Jeje Mulai)

Bagian ini hanya dijalankan oleh Kevin di awal supaya Lingga dan Jeje punya kerangka aplikasi yang tinggal pakai.

1. Buka folder proyek desain "preluv-pam" di Antigravity atau alat *AI coding* pilihanmu, lalu buka file "docs/prompts/PROMPT_ANGGOTA_3_KEVIN_FOUNDATION_ADMIN.json".
2. Salin seluruh isi file JSON tersebut ke jendela obrolan AI bersama perintah singkat seperti contoh di bawah:

```text
Jalankan Phase A dari master prompt JSON di atas memakai spesifikasi di PRD.md, DESIGN.md, docs/supabase-compose-contract.md, dan exports/PreLuv-Tokens.variables.json. Berhenti untuk lapor kalau Phase A sudah siap di-push ke main.
```

3. Setelah AI selesai membuat proyek Android, pastikan file ".gitignore" sudah memasukkan "local.properties" supaya kunci rahasia Supabase tidak ikut naik ke GitHub publik.
4. Uji coba kompilasi lewat terminal di folder proyek Android:

```bash
./gradlew :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug
```

5. Kalau tidak ada *error* merah, dorong proyek awal tersebut ke cabang "main" di GitHub:

```bash
git init -b main
git remote add origin https://github.com/ShikinariShiki/Preluv.git
git status --ignored
git add .
git commit -m "chore: fondasi android, skema sql supabase, tema v3, dan auth preluv"
git push -u origin main
```

6. Buka menu SQL Editor di *dashboard* Supabase tim, lalu tempel dan jalankan file "supabase/migrations/001_preluv_schema_rls_rpc.sql" dan "supabase/seed.sql".
7. Kirimkan dua nilai ini secara pribadi ke Lingga dan Jeje lewat chat tim, dan ingat jangan pernah mengirim atau menanam kunci "service_role" ke dalam proyek Android:

```text
SUPABASE_URL = https://xxxx.supabase.co
SUPABASE_ANON_KEY = eyJ... (kunci publik anon dari Supabase Settings -> API)
```

8. Baru setelah itu buat cabang pribadi untuk mengerjakan bagian Admin:

```bash
git checkout -b feat/modul-3-admin
```

## 3. Langkah Mulai untuk Lingga dan Jeje

Begitu Kevin mengabari bahwa cabang "main" di GitHub sudah siap, Lingga dan Jeje tinggal mengikuti urutan ini untuk menyiapkan laptop masing-masing.

1. Pastikan di laptop sudah terpasang Android Studio (versi Ladybug atau Meerkat ke atas), Git, serta JDK 17. Di dalam Android Studio, buka menu Settings lalu Android SDK dan pastikan SDK Android API 34 atau 35 sudah terunduh.
2. Buka terminal atau Git Bash, pindah ke folder kerja yang diinginkan, lalu unduh proyek dari GitHub dengan perintah berikut:

```bash
git clone https://github.com/ShikinariShiki/Preluv.git
cd Preluv
```

3. Segera buat cabang kerja pribadi supaya kode kalian tidak tercampur. Lingga menjalankan perintah baris pertama, sedangkan Jeje menjalankan baris kedua:

```bash
# Untuk Lingga:
git checkout -b feat/modul-1-seller

# Untuk Jeje:
git checkout -b feat/modul-2-buyer
```

4. Buka folder "Preluv" di Android Studio lewat menu File lalu Open. Tunggu sebentar sampai Android Studio selesai membaca seluruh file proyek.
5. Di daftar file sebelah kiri, cek apakah sudah ada file "local.properties". Jika belum ada, buat atau salin dari "local.properties.example", lalu tambahkan dua baris kunci dari Kevin di bagian paling bawah:

```properties
sdk.dir=C:\\Users\\NAMA_LAPTOP_KALIAN\\AppData\\Local\\Android\\Sdk
SUPABASE_URL=MASUKKAN_URL_DARI_KEVIN
SUPABASE_ANON_KEY=MASUKKAN_ANON_KEY_DARI_KEVIN
```

6. Klik tombol ikon gajah "Sync Project with Gradle Files" di pojok kanan atas Android Studio dan tunggu tulisan sukses muncul di bagian bawah.
7. Hubungkan HP Android memakai kabel USB (pastikan "USB Debugging" aktif di Opsi Pengembang) atau buat perangkat virtual di Device Manager, lalu tekan tombol Run segitiga hijau untuk memastikan layar *onboarding* dan *login* awal milik Kevin sudah bisa terbuka normal di layar HP.

## 4. Cara Memakai Master Prompt JSON dan Membaca Figma

Setelah proyek berjalan lancar di Android Studio, saatnya menyuruh asisten *AI coding* (seperti Cursor, Antigravity, Windsurf, Codex, atau Claude Code) menuliskan kode fitur kalian sesuai aturan JSON. File *master prompt* bertindak sebagai buku aturan super detail supaya AI tidak ngarang fitur, tidak merusak folder teman lain, dan tidak memakai warna atau nama tabel yang salah.

1. Buka folder proyek "Preluv" di editor *AI coding* kalian, lalu buka juga berkas desain di [Figma PreLuv](https://www.figma.com/design/ePTMB1n18kWdbyMij8i5lw) melalui peramban atau aplikasi Figma Desktop.
2. Kenali halaman Figma bagian masing-masing supaya tinggal mencontoh tampilannya:
   Lingga melihat Halaman 04 untuk 7 layar Penjual dan 4 *overlay*, sementara Jeje melihat Halaman 03 baris 2 sampai 4 untuk 8 layar Pembeli dan 8 *overlay*, dan keduanya memakai komponen tombol serta bar navigasi bawah dari Halaman 01 yang sudah dibuatkan Kevin di kode.
3. Penting untuk warna dan tema: desain akhir kita memakai warna V3 (*Cool Porcelain* terang "#F5F6F8", hijau "#0E6B50", dan versi *dark mode* "#0B0D10"). Abaikan warna krem V1 ("#F7F4ED") jika kalian melihatnya tertulis di catatan lama baris 128 sampai 148 file kontrak Supabase, karena di kode "main" sudah tersedia warna V3 yang benar.
4. Salin seluruh isi file prompt JSON milik kalian ("PROMPT_ANGGOTA_1_SELLER.json" untuk Lingga atau "PROMPT_ANGGOTA_2_BUYER.json" untuk Jeje), lalu tempel ke chat agen *AI coding* diikuti instruksi sederhana seperti ini:

```text
Kamu akan mengerjakan bagian saya berdasarkan master prompt JSON di atas. Baca dulu kode yang sudah ada di branch main saat ini supaya kamu tahu nama package Tema, Navigasi, dan SupabaseClient-nya, lalu jalankan STEP_0 dan STEP_1 dulu. Jangan pernah mengubah file milik Kevin atau teman lain.
```

5. Kerjakan bertahap dari "STEP_0" hingga "STEP_4". Setiap selesai satu langkah, suruh AI membuktikan hasilnya lewat perintah uji di terminal Android Studio berikut sebelum lanjut ke langkah berikutnya:

```bash
./gradlew :app:compileDebugKotlin :app:testDebugUnitTest
```

6. Cek tampilan aplikasi di HP atau Emulator langsung menggunakan dua mode layar (Mode Terang dan Mode Gelap) serta bandingkan dengan gambar di Figma supaya posisi tombol, gambar pakaian, dan kartu tidak terpotong.

## 5. Batas Folder dan Cara Gabung Kode ke GitHub

Agar kode Kevin, Lingga, dan Jeje tidak saling menimpa saat digabung nanti, masing-masing hanya boleh mengedit di dalam foldernya sendiri. Jika butuh tambahan tombol bersama atau halaman navigasi baru di luar folder pribadi, beri tahu Kevin untuk ditambahkan ke cabang "main".

| Folder di Proyek | Yang Boleh Mengedit | Yang Dilarang Mengedit | Isi Folder |
| --- | --- | --- | --- |
| ui/theme, ui/components, feature/auth, feature/admin, supabase | Kevin | Lingga dan Jeje | Warna tema, huruf Allo, tombol kaca, layar masuk, migrasi SQL, dan menu Admin |
| app/src/main/java/id/ac/ub/preluv/feature/seller dan test seller | Lingga | Kevin dan Jeje | Seluruh layar dan logika Modul 1 Penjual |
| app/src/main/java/id/ac/ub/preluv/feature/buyer dan test buyer | Jeje | Kevin dan Lingga | Seluruh layar dan logika Modul 2 Pembeli |

Setiap kali selesai mengerjakan satu fitur dan kompilasi Android Studio sukses tanpa error, simpan dan kirim pekerjaan kalian ke GitHub memakai langkah aman ini:

1. Cek daftar file yang berubah agar tidak ada file milik orang lain atau "local.properties" yang tersentuh:

```bash
git status
```

2. Simpan pekerjaan ke cabang lokal (ganti folder "seller" menjadi "buyer" kalau Jeje yang menjalankan):

```bash
git add app/src/main/java/id/ac/ub/preluv/feature/seller app/src/test/java/id/ac/ub/preluv/feature/seller
git commit -m "feat(seller): selesaikan unggah foto 4 sudut dan terima tawaran"
```

3. Ambil pembaruan terbaru dari cabang "main" punya Kevin supaya kode kalian selalu cocok sebelum dikirim ke GitHub:

```bash
git fetch origin
git rebase origin/main
./gradlew :app:compileDebugKotlin :app:testDebugUnitTest
```

4. Dorong cabang kalian ke GitHub (Lingga memakai "feat/modul-1-seller", Jeje memakai "feat/modul-2-buyer"):

```bash
git push -u origin feat/modul-1-seller
```

5. Buka halaman [GitHub PreLuv](https://github.com/ShikinariShiki/Preluv), klik tombol hijau "Compare & pull request", pastikan arahnya menuju cabang "main", lalu minta Kevin memeriksa dan melakukan *merge*.

## 6. Latihan Gabungan 3 Akun Sebelum Kumpul (13 Desember 2026)

Minimal tiga hari sebelum tanggal pengumpulan, Kevin, Lingga, dan Jeje wajib mencoba alur lengkap aplikasi secara bersamaan dari HP masing-masing yang sudah terhubung ke satu *database* Supabase bersama:

1. Lingga masuk memakai akun Penjual (Rizqi), mengisi form jual 3 langkah, mengunggah 4 foto pakaian, sengaja mencoba memutus internet pada satu foto untuk mengetes tombol Coba Lagi, lalu menerbitkan listing kemeja flanel.
2. Kevin masuk memakai akun Admin, mengecek antrean moderasi, menguji penolakan dengan catatan wajib, lalu menyetujui listing milik Lingga dan mencoba menonaktifkan salah satu kategori lama tanpa merusak data produk lama.
3. Jeje membuka aplikasi tanpa login terlebih dahulu, memfilter katalog ke kecamatan Lowokwaru, mencoba memasukkan harga minimal lebih besar dari maksimal untuk melihat pesan penolakan, lalu masuk dengan akun Pembeli (Bella) dan menyimpan kemeja tadi ke Favorit.
4. Jeje mengirim pesan chat dan menawar harga COD, sedangkan Lingga menekan Terima Tawaran di HP-nya. Pastikan harga dan jadwal COD di kedua HP langsung berubah sama persis, dan pastikan Lingga tidak lagi bisa mengedit harga barang karena statusnya sudah terkunci menjadi Dipesan.
5. Pastikan hasil pencarian kata "service_role" di seluruh folder proyek Git tidak menemukan apa pun, aplikasi tetap rapi di Mode Terang dan Mode Gelap, lalu rekam video demo PAM dari hasil gabungan ini.
