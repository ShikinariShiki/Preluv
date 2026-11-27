# PreLuv (Preloved Kampus Malang)

PreLuv adalah aplikasi jual beli pakaian bekas layak pakai antarmahasiswa di Malang untuk mata kuliah Pengembangan Aplikasi Mobile (PAM) Fakultas Ilmu Komputer Universitas Brawijaya. Proyek ini memakai Android Kotlin, Jetpack Compose, arsitektur ViewModel, dan Supabase sebagai backend bersama.

## Pembagian Modul Tim

| Anggota | Cakupan Modul | Paket Utama |
| --- | --- | --- |
| Kevin | Fondasi Android, SQL Supabase, Tema V3, Autentikasi, dan Admin | `core/`, `ui/theme/`, `ui/components/`, `feature/auth/`, `feature/admin/` |
| Lingga | Modul 1 Penjual (listing, ukuran terukur, foto 4 sudut, tawaran masuk) | `feature/seller/` |
| Jeje | Modul 2 Pembeli (katalog, filter, detail, favorit, chat, ringkasan COD) | `feature/buyer/` |

## Persiapan Awal di Laptop Masing-Masing

1. Pastikan JDK 17 atau JDK 21 serta Android SDK API 35 sudah terpasang.
2. Salin berkas `local.properties.example` menjadi `local.properties` di akar proyek.
3. Isi `sdk.dir`, `SUPABASE_URL`, `SUPABASE_ANON_KEY`, dan `GOOGLE_WEB_CLIENT_ID` dari koordinator tim tanpa pernah memasukkan kunci `service_role`.
4. Jalankan sinkronisasi Gradle di Android Studio atau uji lewat terminal:

```bash
./gradlew :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug
```

## Dokumen Rujukan

1. Spesifikasi kebutuhan produk dan matriks uji ada di [PRD.md](PRD.md).
2. Spesifikasi desain V3 Light dan Dark mode ada di [DESIGN.md](DESIGN.md) serta [exports/PreLuv-Tokens.variables.json](exports/PreLuv-Tokens.variables.json).
3. Kontrak tabel PostgreSQL, RLS, Storage, dan Compose ada di [docs/supabase-compose-contract.md](docs/supabase-compose-contract.md).
4. Alur Git dan cabang kerja tim ada di [docs/TEAM_CODING_PLAYBOOK.md](docs/TEAM_CODING_PLAYBOOK.md).
