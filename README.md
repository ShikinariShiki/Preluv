# PreLuv (Preloved Kampus Malang)

PreLuv adalah aplikasi jual beli pakaian bekas layak pakai antarmahasiswa di Malang untuk mata kuliah Pengembangan Aplikasi Mobile (PAM) Fakultas Ilmu Komputer Universitas Brawijaya. Proyek ini dibangun menggunakan Android Kotlin, Jetpack Compose, arsitektur ViewModel dengan `StateFlow`, serta Supabase (Auth, PostgreSQL dengan Row Level Security, dan Storage).

## Tim Pengembang

| Anggota | NIM | Cakupan Modul | Paket Utama |
| --- | --- | --- | --- |
| Puri Retno Nurlingga | 245150407111054 | Modul 1 Penjual (listing, ukuran cm, foto 4 sudut + kamera, tawaran masuk) | `feature/seller/` |
| Ajeng Nurul Faizah | 245150407111035 | Modul 2 Pembeli (katalog, filter, detail, favorit, chat reaktif, COD) | `feature/buyer/` |
| Nathanael Kevin Irwanto | 245150400111059 | Fondasi Android, SQL Supabase, Tema, Autentikasi, Profil, dan Modul 3 Admin | `core/`, `ui/`, `feature/auth/`, `feature/admin/` |

## Fitur Utama Versi Terbaru

1. Autentikasi email dan Google Sign-In dengan penyimpanan sesi otomatis sehingga pengguna lama langsung masuk ke beranda tanpa mengulang onboarding serta tombol kembali keluar aplikasi dengan bersih.
2. Deteksi otomatis kecamatan COD di Malang (`Lowokwaru`, `Klojen`, `Sukun`, `Blimbing`, `Kedungkandang`) melalui izin lokasi GPS saat pertama kali aplikasi dibuka.
3. Katalog `LazyVerticalGrid`, filter kategori, ukuran terukur sentimeter terpisah dari label pabrik, detail bukti cacat, favorit, dan ruang chat pembeli-penjual lengkap dengan *typing indicator*.
4. Unggah 4 sudut foto pakaian dan foto profil per akun langsung melalui Kamera atau Galeri, dilengkapi Editor Foto (*crop*, putar, balik, dan kuas penanda cacat) yang tersimpan ke bucket `listing-photos` dan `avatars` Supabase Storage.
5. Panel Admin untuk pengelolaan kategori (*soft-deactivate*), antrian moderasi produk dengan catatan alasan wajib, antrian laporan pelanggaran, pemblokiran akun, dan permintaan penghapusan akun idempoten.

## Persiapan Awal di Laptop

1. Pastikan JDK 21 (atau JDK 17) serta Android SDK API 35 (`platforms;android-35` dan `build-tools;35.0.0`) sudah terpasang.
2. Salin berkas `local.properties.example` menjadi `local.properties` di akar proyek.
3. Isi `sdk.dir`, `SUPABASE_URL`, `SUPABASE_ANON_KEY`, dan `GOOGLE_WEB_CLIENT_ID` tanpa pernah memasukkan kunci `service_role` ke kode sumber.
4. Uji kompilasi dan bangun APK lewat terminal:

```bash
./gradlew :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug
```

## Dokumen Rujukan

1. Spesifikasi kebutuhan produk dan matriks uji ada di [PRD.md](PRD.md).
2. Spesifikasi desain V3/V4 Light dan Dark mode ada di [DESIGN.md](DESIGN.md).
3. Kontrak tabel PostgreSQL, RLS, Storage, dan Compose ada di [docs/supabase-compose-contract.md](docs/supabase-compose-contract.md).
4. Alur Git dan cabang kerja tim ada di [docs/TEAM_CODING_PLAYBOOK.md](docs/TEAM_CODING_PLAYBOOK.md).
