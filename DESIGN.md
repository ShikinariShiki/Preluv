# PreLuv V3 Design System dan Spesifikasi UI/UX (DESIGN.md)

## 1. Produk, Pengguna, dan Tujuan V3

PreLuv adalah aplikasi jual beli pakaian *preloved* antarmahasiswa di Malang untuk mata kuliah Pengembangan Aplikasi Mobile (Android Kotlin dan Jetpack Compose, target patokan 360 dp dengan adaptasi sempit 320 dp hingga 412 dp, disiapkan untuk presentasi prototipe iPhone 16 Pro 402 x 874 pt). Versi V3 merombak total tata letak V2 agar memenuhi tujuh prinsip dasar desain UI/UX (*User-Centricity*, *Consistency*, *Hierarchy*, *Simplicity*, *Accessibility*, *Feedback*, *Error Prevention dan User Control*), tujuh faktor *UX Honeycomb* Peter Morville (*Useful*, *Usable*, *Desirable*, *Findable*, *Accessible*, *Credible*, *Valuable*), serta pembersihan menyeluruh *AI slop tics*.

## 2. Arah Visual dan Integrasi Kit iOS 26

DESIGN READ: ENERGY=2 RHYTHM=2 MOTION=2; FOCAL MECHANISM: iOS 26 multi-layer Liquid Glass chrome framing full-bleed studio garment stages with seamless Light and Dark adaptive elevation.

Seluruh kontrol kaca mengambang (*floating tab island*, gelembung navigasi chat *Pic 2*, tombol kembali dan simpan di atas foto, serta tombol kaca sekunder) mengadopsi resep berlapis **Glassmorphic UI Kit for iOS 26** (`OquFxeRXIVvVTz6ujlMkxI`): latar `plusLighter` ditambah `colorBurn` 20 persen, `backgroundBlur` radius 40, dan tiga lapis `innerShadow` spekular (`plusDarker` difus 22 px plus sudut `plusLighter` 2 px dan -2 px). Halaman *Onboarding* 1 hingga 3 dan layar *Auth* menerapkan atmosfer gradasi lembut (*linearGradient*) ala referensi *Laundrify* dan *WhisprAI* serta prinsip *Reward Early, Punish Late* tanpa daftar syarat kata sandi merah atau kolom konfirmasi sandi ganda.

| Aspek V3 | Perbaikan dari V2 | Acuan Desain |
| --- | --- | --- |
| Ruang Chat (Modul 1 dan 2) | Menghapus kartu penahan ruang yang terlalu rapat, menghadirkan gelembung chat dua arah gaya iOS 26 *Pic 2* dengan header kaca terpisah (*<*, avatar tengah mengambang, aksi kanan) serta komposer pil melayang penuh | Pic 2 referensi iMessage iOS 26 |
| Onboarding dan Guide Tour | Menambahkan 3 layar *Onboarding* (Splash gradasi, Kurasi Kampus, Preview Ukur) plus 3 overlay *Interactive Guide Tour* sebelum atau sesudah beranda | Pic 4, 5, 6 referensi *Onboarding* |
| Login dan Register | Menghilangkan dinding aturan sandi merah dan *Confirm Password*, memakai input sandi *monospace*, pengukur kekuatan pada garis tepi, tombol rekomendasi kata sandi acak (*PrLv-84kM-29xA*), serta karakter kaca privasi (*peeking eyes*) | Video *Day 8 of Removing AI Slop* |
| Mode Gelap Adaptif | Menambahkan varian lengkap **Dark Mode** di seluruh alur Pembeli, Penjual, dan Admin berbasis kenaikan kecerahan permukaan (*#0B0D10 -> #151920 -> #1F252F*) | Hack 8 Dark Mode Elevation |
| Kebersihan Teks dan Kapitalisasi | Menghapus seluruh teks keterangan abu-abu redundan di bawah judul atau tombol, membuang 100 persen rantai middot, merapikan *Title Case* judul barang, dan memberi margin 110 px untuk label seksi | Hirarki Visual dan *unslop-ui* U1-U25 |

## 3. Token Warna Dual-Mode (`Light` dan `Dark`, WCAG 2.2)

| Token Variabel | Mode Light | Mode Dark | Rasio Kontras Terukur | Kegunaan |
| --- | --- | --- | --- | --- |
| color/background | #F5F6F8 | #0B0D10 | 17.22:1 / 17.97:1 (PASS) | Kanvas dasar layar |
| color/surface | #FFFFFF | #151920 | 18.62:1 / 16.28:1 (PASS) | Kartu, formulir, lembar bawah |
| color/stage | #ECEFF3 | #1F252F | 16.14:1 / 14.22:1 (PASS) | Panggung foto 4:5 dan panel bertingkat |
| color/text/primary | #111315 | #F4F6F9 | 17.22:1 / 17.97:1 (PASS) | Judul, harga, teks chat |
| color/text/secondary | #5B6470 | #9AA4B2 | 5.55:1 / 6.99:1 (PASS) | Label isian dan stempel waktu |
| color/action/primary | #0E6B50 | #16A377 | 6.49:1 / 5.83:1 (PASS) | Tombol aksi utama Alpine Emerald |
| color/action/selected | #E6F4EF | #123D31 | 7.45:1 / 8.61:1 (PASS) | Chip terpilih dan status tersedia |
| color/action/selected_fg | #0B5842 | #86EFAC | 7.45:1 / 8.61:1 (PASS) | Teks di atas chip terpilih |
| color/ink/dark | #111315 | #F4F6F9 | 18.62:1 / 16.28:1 (PASS) | Pil aksi kontras tinggi |
| color/border/subtle | #1113151A | #FFFFFF1F | Alpha border adaptif | Garis kartu halus dan pemisah |
| color/border/control | #85909E | #64748B | 3.24:1 / 3.70:1 (PASS UI Control) | Garis tepi input interaktif |
| color/status/reserved_bg | #FEF3C7 | #3B2B0B | 6.15:1 / 9.48:1 (PASS) | Latar badge dipesan dan antrean |
| color/status/reserved_fg | #854D0E | #FCD34D | 6.15:1 / 9.48:1 (PASS) | Teks badge dipesan dan antrean |
| color/status/error_bg | #FEE2E2 | #3F1519 | 6.80:1 / 8.30:1 (PASS) | Latar error dan aksi destruktif |
| color/status/error_fg | #991B1B | #FCA5A5 | 6.80:1 / 8.30:1 (PASS) | Teks error dan tombol hapus |

## 4. Aturan Spasi, Concentric Radius, dan Peta Interaksi

Seluruh layar iPhone 16 Pro (402 x 874 pt) wajib memanfaatkan tinggi penuh 874 pt secara proporsional: *gutter* horizontal 20 pt, jarak antarblok 16 hingga 20 pt, area sentuh minimal 48 pt, dan dok aksi utama selalu tertambat rapi di atas *Home Indicator*. Kartu dalam membungkus sudut secara konsentris (`inner = outer - padding`), misalnya kartu luar radius 24 pt berpadding 12 pt memakai tahap gambar dalam radius 12 pt, sedangkan modal dialog memiliki padding seragam 20 pt sehingga tombol aksi bawah tidak pernah menyentuh atau terpotong garis kartu. Seluruh tombol, kartu produk, tab pulau kaca, dan 12 overlay di halaman Buyer, Seller, dan Admin terhubung 100 persen melalui interaksi prototipe `navigate`, `openOverlay`, `closeOverlay`, dan `back`.
