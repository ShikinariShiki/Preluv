# PreLuv PAM, Product Requirements Document

## Metadata

| Atribut | Ketentuan Dokumen |
| --- | --- |
| Nama Produk | PreLuv |
| Kontrak Akademik | Pengembangan Aplikasi Mobile (PAM) |
| Status Dokumen | Disetujui untuk Prototipe FigCraft dan Build Android PAM |
| Target Pengumpulan | 13 Desember 2026 |
| Anggota 1 | Modul Penjual, Listing, Ukuran, Foto, dan Kesepakatan Sisi Penjual |
| Anggota 2 | Modul Pembeli, Jelajah, Filter, Detail, Favorit, Chat, dan COD Sisi Pembeli |
| Anggota 3 (Kak Kevin) | Modul Admin, Kategori, Moderasi Laporan/Produk, plus Design System dan Prototype FigCraft |
| Peran Pengguna | Pengunjung, Pembeli (Bella), Penjual (Rizqi), dan Admin atau Moderator |
| Teknologi Wajib | Kotlin, Jetpack Compose, ViewModel, Supabase Auth, PostgreSQL, dan Storage |
| Dokumen Terkait | DESIGN.md dan docs/supabase-compose-contract.md |

## Problem & Evidence

Mahasiswa di Malang sering memperjualbelikan pakaian bekas melalui media sosial yang terpecah-pecah sehingga calon pembeli kesulitan mencari ukuran yang pas, menilai cacat kain, dan memantau status barang. Pembeli dan penjual juga harus berpindah aplikasi antara katalog foto dan ruang pesan untuk menyepakati jadwal bertemu langsung. Rancangan PreLuv menyatukan penelusuran berbasis ukuran terukur sentimeter, foto terstruktur per sudut pakaian, serta negosiasi dan kesepakatan COD di dalam satu alur.

| Klaim atau Fakta | Status | Sumber | Dampak ke Cakupan |
| --- | --- | --- | --- |
| Penjualan pakaian bekas antarmahasiswa di media sosial tersebar dan kondisi pakaian sulit dinilai tanpa chat | Observed (F) | PreLuv-Master-Spec-PRD-Design.md Bagian 3 | Katalog wajib menampilkan foto terstruktur, kondisi, dan ukuran sebelum pengguna membuka chat |
| Pengukuran lebar dada atau lingkar pinggang dalam sentimeter membantu pembeli menilai kecocokan pakaian sebelum chat | Inferred (I) | PreLuv-Master-Spec-PRD-Design.md Bagian 3 | Form jual dan layar detail memisahkan ukuran label pabrik dari ukuran terukur dalam sentimeter |
| Tugas PAM mewajibkan 3 anggota mengelola minimal 1 tabel dengan operasi Create, Read, daftar Compose, dan ViewModel | Observed (F) | PreLuv-Master-Spec-PRD-Design.md Bagian 1 dan 2 | Fitur dibagi menjadi Modul 1 (Penjual), Modul 2 (Pembeli), dan Modul 3 (Admin) di atas autentikasi bersama |
| Satu akun pengguna reguler dapat membeli sekaligus menjual pakaian, sedangkan peran admin khusus moderasi | Proposed (P) | PreLuv-Master-Spec-PRD-Design.md Bagian 2 dan 6 | Satu profil dasar mendukung dua alur transaksi tanpa registrasi akun terpisah |
| Kelayakan alur pembeli, penjual, dan admin dapat diuji lewat prototipe klik dan skenario dua akun di staging | Planned Test (T) | PreLuv-Master-Spec-PRD-Design.md Bagian 3 dan 4 | Seluruh ID kebutuhan memiliki kriteria uji yang dapat diperiksa sebelum pengumpulan 13 Desember 2026 |

## Goals

Setiap anggota kelompok dan pemilik modul membangun pengalaman yang utuh, terukur, dan memenuhi rubrik mata kuliah PAM pada 13 Desember 2026. Empat sasaran produk berikut menjadi acuan keberhasilan prototipe FigCraft maupun aplikasi Android.

1. Pembeli menemukan pakaian yang sesuai dengan menggabungkan filter kategori, ukuran terukur atau label, batas harga rupiah, dan kecamatan di Malang secara konsisten.
2. Pembeli menilai kelayakan pakai tanpa membuka chat berkat pemisahan label pabrik dengan angka sentimeter, deskripsi kondisi dari penjual, serta foto depan, belakang, detail, dan bukti cacat.
3. Penjual menyelesaikan pembuatan draf, pengisian panduan ukur, unggah foto ke Supabase Storage dengan ulang per slot, dan pengelolaan status listing secara mandiri.
4. Kedua pihak melihat harga, waktu, dan titik temu COD yang sama setelah tawaran diterima secara atomik, sementara Admin mengelola kategori dan moderasi produk maupun laporan pelanggaran secara tertib.

## Constraints

Aplikasi Android dibangun memakai Kotlin, Jetpack Compose, arsitektur ViewModel, serta layanan Supabase (Auth, PostgreSQL, dan Storage). Tampilan v1 dikunci pada mode terang (Light mode) dengan patokan lebar layar Android 360 dp serta tetap terbaca rapi pada 320 dp dan 412 dp. Tipografi memakai keluarga font Allo berlisensi SIL OFL 1.1 dengan bundel aset lokal untuk Android.

Ketentuan akademik PAM mewajibkan tiap anggota mengimplementasikan minimal 1 fitur yang terhubung ke minimal 1 tabel basis data dengan operasi Create dan Read, ditampilkan menggunakan LazyColumn, LazyRow, atau LazyVerticalGrid, serta dikelola oleh ViewModel. Secara kolektif, kelompok wajib menghadirkan sistem Login dan Register, ViewModel pada seluruh layar, serta minimal 1 fitur unggah dan tampil ulang gambar dari Cloud Storage.

Dari sisi keamanan, aplikasi Android dilarang keras menyimpan kunci service_role Supabase. Seluruh pembacaan dan penulisan tabel dilindungi kebijakan Row Level Security (RLS) berbasis sesi pengguna yang masuk. Luaran akhir pada 13 Desember 2026 mencakup aplikasi Android yang berjalan, laporan sesuai templat dosen, tautan video demo, dan tautan repositori Git bersih tanpa kunci rahasia.

## Non-Goals

Batasan ruang lingkup berikut menjaga pengumpulan PAM pada 13 Desember 2026 selesai tepat waktu tanpa pelebaran fitur yang tidak diminta.

1. Tidak menjual kategori selain pakaian pada v1, sehingga sepatu, topi, tas, dan aksesori berada di luar cakupan aplikasi.
2. Tidak mengintegrasikan payment gateway nyata pada build PAM 13 Desember 2026, sehingga alur PAY-1 hanya tampil sebagai simulasi pasca-PAM di prototipe FigCraft.
3. Tidak menyediakan mode gelap (dark mode) pada v1 karena seluruh token warna dikunci pada tema terang Katalog Kampus.
4. Tidak menanam kunci service_role Supabase di dalam kode klien Android atau repositori publik.
5. Tidak membangun filter radius peta GPS langsung, ulasan pasca-transaksi nyata (HIST-1), atau transaksi penuh tukar-tambah dan wishlist lanjutan pada build PAM tahap 2 apabila menghambat jadwal, sementara eksplorasi antarmukanya tetap disiapkan di tahap 1 FigCraft.

## Pembagian Modul dan Tahap Eksekusi

Fondasi autentikasi dan profil dasar dikerjakan bersama melalui AuthViewModel dan ProfileViewModel sebelum ketiga modul berjalan paralel. Pembagian peran pengembang menjaga agar setiap anggota memenuhi syarat Create, Read, daftar Compose, dan ViewModel secara mandiri.

| Pengembang | Modul Utama | Operasi Create & Read + ViewModel | Daftar Compose Wajib |
| --- | --- | --- | --- |
| Anggota 1 | Penjual, Listing, Ukuran, Foto, dan Kesepakatan Sisi Penjual | Create dan Read pada products, listing_measurements, dan listing_photos plus unggah ke Storage lewat SellerViewModel | LazyColumn pada Produk Saya dan daftar tawaran masuk |
| Anggota 2 | Pembeli, Jelajah, Filter, Detail, Favorit, Chat, dan COD Sisi Pembeli | Create dan Read pada favorites dan offers atau purchase_requests lewat BuyerViewModel | LazyVerticalGrid pada Katalog dan LazyColumn pada Favorit serta Riwayat |
| Anggota 3 (Kak Kevin) | Admin, Kategori, Moderasi Laporan/Produk, plus Design System dan Prototype FigCraft | Create dan Read pada categories dan reports serta moderasi products lewat AdminViewModel | LazyColumn pada Kelola Kategori dan Antrean Moderasi atau Laporan |
| Bersama | Autentikasi, Verifikasi Email, Pemulihan Akses, dan Preferensi Area | Operasi sesi dan profil dasar lewat AuthViewModel dan ProfileViewModel | Alur onboarding, pilih kecamatan, dan navigasi utama |

Pelaksanaan produk dibagi menjadi tiga tahap agar prototipe visual, build PAM, dan pengembangan lanjutan tetap terarah.

| Tahap | Cakupan Utama | Kriteria Siap Lanjut |
| --- | --- | --- |
| Tahap 1 | Eksplorasi 3 arah visual, penguncian Design System Allo Katalog Kampus, dan prototipe klik FigCraft untuk alur bersama serta Modul 1, 2, dan 3 termasuk eksplorasi wishlist, tukar-tambah, dan checkout simulasi | Alur pembeli, penjual, dan admin dapat diklik lengkap, arah visual disepakati, dan kontrak komponen Compose siap |
| Tahap 2 | Build Android PAM dengan target 13 Desember 2026 mencakup AUTH-1..3, SRCH-1..3, ITEM-1..3, SELL-1..3, CHAT-1..3, TRX-1..3, MOD-1..3, dan ACCT-1..2 | Ketiga modul lolos syarat Create, Read, daftar Compose, ViewModel, dan Cloud Storage, dua akun menuntaskan COD di staging, video demo dan repositori bersih |
| Tahap 3 | Pengembangan lanjutan pasca-PAM meliputi wishlist penuh WISH-1, tukar-tambah SWAP-1, checkout simulasi ke payment gateway PAY-1, riwayat ulasan HIST-1, dan filter radius peta | Prioritas pengembangan disusun berdasarkan hasil uji coba pilot tertutup |

## Matriks Keterlacakan Kebutuhan (Traceability Table)

Seluruh 28 kode kebutuhan dari Master Spec v0.4 ditelusuri dari sumber kebutuhan hingga cara verifikasinya. Tag klaim membedakan kebutuhan yang ditetapkan sejak awal proyek (F), alasan pengalaman pengguna (I), rancangan sistem dan antarmuka (P), serta metode pengujian target (T).

| ID | Kebutuhan dan Ringkasan Perilaku | Tahap | Modul | Tag | Kriteria Penerimaan dan Cara Uji |
| --- | --- | --- | --- | --- | --- |
| AUTH-1 | Katalog publik terbuka untuk pengunjung, sedangkan daftar, verifikasi email, login, dan satu akun untuk jual-beli mewajibkan sesi masuk sebelum chat, beli, atau jual | Tahap 2 | Bersama | F, P | Pengunjung bisa menjelajah katalog tanpa login, namun tombol chat, tawar, dan jual mengarahkan ke layar Masuk dan kembali dengan satu akun yang sama (T) |
| AUTH-2 | Pemulihan tautan verifikasi atau reset yang kedaluwarsa serta lanjutan aksi asal setelah login dengan pengecekan ulang status listing | Tahap 2 | Bersama | P | Pengguna meminta ulang tautan baru dan saat kembali ke aksi asal, sistem memeriksa ulang apakah listing masih Tersedia atau sudah berubah (T) |
| AUTH-3 | Pilihan kecamatan awal di Malang seperti Lowokwaru, Klojen, Sukun, Blimbing, dan Kedungkandang yang dapat diubah dari pencarian | Tahap 2 | Bersama | I, P | Pemilihan kecamatan tersimpan di profil atau filter awal dan langsung menyaring daftar katalog saat dibuka ulang (T) |
| SRCH-1 | Pencarian listing berstatus Tersedia berdasarkan kata kunci serta tampilan filter aktif dan tombol reset saat hasil kosong | Tahap 2 | Modul 2 | F, P | Pencarian tanpa kecocokan menampilkan ilustrasi kosong, daftar filter aktif yang memengaruhi hasil, dan tombol Reset Filter yang mengembalikan katalog (T) |
| SRCH-2 | Kombinasi filter kategori, ukuran terstruktur, rentang harga valid, dan kecamatan yang bertahan saat kembali dari halaman detail | Tahap 2 | Modul 2 | P | Input harga minimum lebih besar dari maksimum ditolak dengan pesan jelas, dan daftar hasil tetap mempertahankan status filter setelah tombol kembali ditekan (T) |
| SRCH-3 | Urutan hasil katalog berdasarkan terbaru atau harga termurah/termahal secara konsisten antarhalaman | Tahap 2 | Modul 2 | P | Pengurutan harga naik dan turun tampil konsisten saat gulir LazyVerticalGrid tanpa duplikasi atau lompatan baris (T) |
| ITEM-1 | Layar detail menampilkan galeri foto, judul, harga, kecamatan, kondisi, ukuran, dan info penjual yang diizinkan dengan tombol aksi sesuai status dan pemilik | Tahap 2 | Modul 2 | F, P | Pemilik listing melihat tombol kelola listing bukan tombol tawar, dan nomor kontak pribadi penjual tetap tersembunyi sebelum kesepakatan (T) |
| ITEM-2 | Galeri foto depan, belakang, detail, dan bukti cacat dengan teks kondisi serta keterangan cacat tetap terbaca jelas jika gambar gagal dimuat | Tahap 2 | Modul 2 | I, P | Status kondisi dilabeli "Info dari penjual" dan kotak keterangan cacat tetap muncul utuh walau pemuatan gambar terputus (T) |
| ITEM-3 | Pemisahan visual ukuran label pabrik dan ukuran terukur dalam cm, termasuk dukungan pakaian tanpa label atau free size | Tahap 2 | Modul 1 & 2 | I, P | Label ukuran dan angka sentimeter tampil dalam blok terpisah lengkap dengan keterangan letak ukur walau label bernilai Tanpa Label (T) |
| SELL-1 | Penjual memilih jenis pakaian, mengisi ukuran label dan cm, kondisi serta cacat, harga, kecamatan, mengunggah foto ke Storage, dan menyimpan draf | Tahap 2 | Modul 1 | F, P | Penjual dapat menyimpan draf ke tabel products, menutup layar, lalu membuka kembali data dan foto yang tersimpan lewat SellerViewModel (T) |
| SELL-2 | Validasi terbit untuk kolom wajib dan foto, ulang unggah per slot gagal tanpa menghapus isian form, dan cegah listing ganda saat kirim ulang | Tahap 2 | Modul 1 | P | Ketika satu slot foto gagal unggah, penekanan tombol Coba Lagi hanya mengulang slot terkait dan publikasi ganda dicegah dengan idempotensi (T) |
| SELL-3 | Pemilik mengedit atau mengarsipkan listing berstatus Tersedia, namun pengubahan harga, ukuran, kondisi, dan arsip diblokir saat status Dipesan | Tahap 2 | Modul 1 | P | Upaya edit atau arsip pada listing berstatus Dipesan ditolak oleh ViewModel dan RLS dengan pemberitahuan kesepakatan aktif (T) |
| CHAT-1 | Percakapan dibuka dari detail listing dengan kartu ringkasan pakaian tetap di bagian atas ruang chat untuk bertanya atau menawar | Tahap 2 | Modul 1 & 2 | F, P | Kartu ringkasan pakaian selalu terlihat di puncak ruang chat dan terikat ke satu pasangan listing serta pembeli (T) |
| CHAT-2 | Pesan gagal kirim memakai client_request_id yang sama saat dikirim ulang agar tidak ganda, dan akses chat tertutup bagi akun di luar percakapan | Tahap 2 | Modul 1 & 2 | P | Mengirim ulang pesan gagal tidak menambah baris duplikat di tabel messages dan akun pihak ketiga ditolak oleh RLS (T) |
| CHAT-3 | Siklus tawaran mendukung tolak atau tawaran pengganti yang menggantikan tawaran lama, serta penolakan otomatis jika listing sudah tidak Tersedia | Tahap 2 | Modul 1 & 2 | P | Mengirim tawaran pengganti mengubah tawaran sebelumnya menjadi superseded dan penawaran pada barang terjual ditolak dengan alasan jelas (T) |
| TRX-1 | Kedua pihak melihat harga sepakat, waktu, dan titik temu COD yang sama di ringkasan, sedangkan titik temu privat hanya untuk peserta transaksi | Tahap 2 | Modul 1 & 2 | F, P | Akun pembeli dan penjual menampilkan harga, jadwal, dan lokasi COD identik sementara akun luar ditolak saat membaca cod_agreements (T) |
| TRX-2 | Penerimaan tawaran memperbarui status tawaran, membuat kesepakatan COD, dan mengunci status listing secara atomik di basis data | Tahap 2 | Modul 1 & 2 | P | Dua permintaan terima tawaran paralel pada satu listing menghasilkan maksimal satu baris cod_agreements aktif melalui fungsi RPC transaksi (T) |
| TRX-3 | Pembatalan kesepakatan mengembalikan listing ke Tersedia jika tidak dibatasi, konfirmasi pembeli mengubah ke Terjual, ubah jadwal butuh setuju dua pihak, dan lewat jadwal tidak selesai otomatis | Tahap 2 | Modul 1 & 2 | P | Pengujian status memastikan jadwal terlewat menampilkan penanda Lewat Jadwal tanpa otomatis berubah menjadi Terjual (T) |
| MOD-1 | Aturan konten tampil sebelum unggah konten pertama dan pelaporan listing atau akun memberi konfirmasi penerimaan laporan | Tahap 2 | Modul 3 | F, P | Pengiriman laporan membuat baris baru di tabel reports dan menampilkan konfirmasi nomor tiket laporan ke pelapor (T) |
| MOD-2 | Pemblokiran akun menolak pesan baru antara dua pihak, sedangkan akses status dan bantuan pada COD aktif tetap mengikuti kebijakan keamanan | Tahap 2 | Modul 3 | P | Setelah blokir tercatat di tabel blocks, kirim pesan baru ditolak RLS sementara peserta COD aktif tetap melihat status kesepakatan berjalan (T) |
| MOD-3 | Admin mengelola kategori (buat, baca, ubah, nonaktif tanpa putus relasi produk lama) serta memeriksa antrean produk pending dan laporan untuk disetujui, ditolak dengan moderation_note, atau disembunyikan | Tahap 2 | Modul 3 | F, P | Kategori nonaktif tetap menjaga produk lama terbaca, dan penolakan atau penyembunyian oleh Admin menulis moderation_note atau resolution serta menghapus barang dari katalog publik (T) |
| ACCT-1 | Jalur permintaan penghapusan akun tersedia di dalam aplikasi dan halaman web pendukung dengan pratinjau dampak terhadap listing dan COD aktif | Tahap 2 | Modul 3 | F, P | Sebelum konfirmasi, layar menampilkan jumlah listing aktif dan status COD yang terdampak agar pengguna paham konsekuensi penghapusan (T) |
| ACCT-2 | Pengiriman ulang permintaan penghapusan akun tidak membuat duplikasi baris pada deletion_requests | Tahap 2 | Modul 3 | P | Penekanan ulang atau sinkronisasi ulang tetap mempertahankan satu permintaan aktif per user_id di deletion_requests (T) |
| WISH-1 | Simpan, buka ulang, dan hapus pakaian favorit dari katalog atau detail dengan penanda jelas apabila status barang berubah menjadi Terjual | Tahap 1 & 3 | Modul 2 | P | Ketuk ikon hati menyimpan ke favorites dan barang yang sudah terjual tetap tampil di Favorit dengan lencana Terjual serta tombol aksi nonaktif (T) |
| SWAP-1 | Penjual dapat mengaktifkan opsi tukar-tambah sehingga pembeli memilih pakaian miliknya yang memenuhi syarat, meninjau selisih harga, dan mengirim usulan ke chat | Tahap 1 & 3 | Modul 1 & 2 | P | Lembar usulan tukar-tambah di FigCraft menampilkan dua pakaian beserta selisih rupiah yang terhitung jelas sebelum masuk ke chat (T) |
| PAY-1 [Simulasi] | Ringkasan checkout satu pakaian, metode pembayaran, biaya, total rupiah, serta status tertunda, berhasil, dan gagal yang seluruhnya berlabel "Simulasi" | Tahap 1 & 3 | Modul 2 | P | Seluruh kartu dan tombol checkout di prototipe FigCraft membawa lencana "SIMULASI · Pasca-PAM" dan tidak memanggil gateway pembayaran asli (T) |
| HIST-1 | Riwayat transaksi selesai dan ulasan terverifikasi antarpengguna untuk pengembangan sesudah pilot tertutup | Tahap 3 | Modul 2 | P | Dirancang hanya untuk fase pasca-PAM setelah uji pilot selesai tanpa menambah klaim ulasan palsu pada v1 (T) |

## Alur Utama, Validasi, dan Kasus Tepi

Seluruh alur dirancang agar pengguna selalu dapat memulihkan kesalahan tanpa kehilangan data yang sudah diketik.

1. Alur pembeli dimulai dari penelusuran katalog publik pada tab Jelajah, penyaringan rentang harga atau ukuran, pemeriksaan detail pakaian dan foto cacat, lalu login apabila belum memiliki sesi sebelum mengirim pesan atau tawaran COD.
2. Alur penjual dimulai dari pemilihan jenis pakaian pada tab Jual, pengisian ukuran label dan ukuran sentimeter disertai tautan panduan cara ukur, pengunggahan empat sudut foto ke Supabase Storage, pembacaan aturan konten, lalu penerbitan listing.
3. Alur moderasi Kak Kevin dimulai dari Panel Admin yang menampilkan ringkasan antrean kategori, produk berstatus pending, dan laporan pelanggaran, diikuti keputusan setujui, tolak dengan alasan wajib pada moderation_note, atau nonaktifkan kategori tanpa menghapus riwayat produk lama.
4. Validasi masukan menolak harga nol atau negatif, menolak rentang harga minimum yang melebihi maksimum, melarang pengiriman penawaran pada barang berstatus Dipesan atau Terjual, dan menahan perubahan atau pengarsipan listing ketika statusnya Dipesan.
5. Penanganan kegagalan jaringan mengisolasi kegagalan unggah foto ke slot masing-masing dengan tombol Coba Lagi serta memakai client_request_id pada pengiriman pesan chat agar pesan tidak pernah tercatat ganda.

## Downstream Handoffs dan Kriteria Rilis

Spesifikasi desain visual, palet terverifikasi kontras, dan komponen berada di dokumen DESIGN.md. Kontrak tabel Supabase, kebijakan RLS, jalur Supabase Storage, dan pengikatan tema ke Jetpack Compose berada di dokumen docs/supabase-compose-contract.md. Sebelum pengumpulan akhir pada 13 Desember 2026, seluruh perubahan kode Android akan diperiksa terhadap tabel keterlacakan PRD di atas, pengujian dua akun pada staging untuk siklus listing hingga COD selesai, serta audit kebersihan repositori Git agar bebas dari kunci rahasia.
