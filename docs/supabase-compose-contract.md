# Kontrak Supabase dan Jetpack Compose PreLuv

Dokumen ini mengikat kebutuhan fungsional pada PRD.md dan token visual pada DESIGN.md ke skema basis data Supabase PostgreSQL, kebijakan Row Level Security (RLS), jalur penyimpanan Supabase Storage, serta pengikatan tema dan daftar Compose untuk Modul 1, Modul 2, dan Modul 3.

## Pembagian Kepemilikan dan Arsitektur Klien

Aplikasi Android berkomunikasi langsung dengan Supabase memakai kunci publik anon dan token sesi JWT pengguna setelah masuk. Kunci service_role tidak pernah ditanam di aplikasi klien Android maupun disimpan di repositori kode. Seluruh layar dikelola oleh ViewModel terpisah sesuai kepemilikan modul: AuthViewModel dan ProfileViewModel untuk fondasi bersama, SellerViewModel untuk Modul 1 (Anggota 1), BuyerViewModel untuk Modul 2 (Anggota 2), serta AdminViewModel untuk Modul 3 (Anggota 3 Kak Kevin).

## Pemetaan 12 Entitas Data ke Tabel PostgreSQL

Bagian 6 pada spesifikasi induk merangkum dua belas kelompok entitas inti. Di sisi fisik PostgreSQL, kelompok keamanan akun dipisah menjadi tabel blocks dan tabel reports sehingga seluruh 12 entitas spesifikasi terpetakan ke tabel SQL terstruktur tanpa mencampur dua struktur kolom berbeda.

| No | Entitas di Master Spec | Nama Tabel PostgreSQL | Kolom Utama dan Tipe Ringkas | Modul Pemilik & ViewModel | Operasi PAM Wajib |
| --- | --- | --- | --- | --- | --- |
| 1 | profiles | public.profiles | user_id (uuid PK FK auth.users), display_name, phone, home_district_code, role (user/admin), email_verified_at, account_status, created_at | Bersama (AuthViewModel, ProfileViewModel) | Create saat daftar, Read dan Update profil serta kecamatan awal |
| 2 | categories | public.categories | category_id (uuid PK), name, parent_id (uuid nullable FK categories), label, description, is_active (boolean), created_at | Modul 3 Kak Kevin (AdminViewModel) | Create, Read semua aktif dan nonaktif, Update label serta soft-deactivate is_active |
| 3 | products (listings) | public.products | listing_id (uuid PK), seller_id (FK profiles), category_id (FK categories), title, description, price_idr (int > 0), district_code, size_label, size_filter_code, condition_code, defect_description, availability_status (draft/available/reserved/sold/archived), moderation_status (pending/approved/rejected/hidden), moderation_note, swap_enabled (boolean), published_at, created_at | Modul 1 (SellerViewModel) & Modul 3 (AdminViewModel) | Modul 1 Create dan Update draf/status, Modul 2 Read katalog, Modul 3 Read antrean dan Update moderasi plus moderation_note |
| 4 | listing_measurements | public.listing_measurements | measurement_id (uuid PK), listing_id (FK products), measurement_type (chest_width/top_length/waist_circ/bottom_length), value_cm (numeric/int > 0) | Modul 1 (SellerViewModel) & Modul 2 (BuyerViewModel) | Create dari form langkah 2 penjual, Read terpisah dari ukuran label di layar detail |
| 5 | listing_photos | public.listing_photos | photo_id (uuid PK), listing_id (FK products), object_path (text), photo_role (front/back/detail/defect), sort_order (int), is_cover (boolean) | Modul 1 (SellerViewModel) & Modul 2 (BuyerViewModel) | Create setelah unggah Storage berhasil, Read sebagai galeri 4 sudut |
| 6 | favorites | public.favorites | favorite_id (uuid PK), user_id (FK profiles), listing_id (FK products), created_at, constraint unik (user_id, listing_id) | Modul 2 Anggota 2 (BuyerViewModel) | Create (simpan favorit), Read (daftar Favorit dengan status produk terkini), Delete (hapus favorit) |
| 7 | conversations | public.conversations | conversation_id (uuid PK), listing_id (FK products), buyer_id (FK profiles), seller_id (FK profiles), updated_at, constraint unik (listing_id, buyer_id) | Modul 1 & Modul 2 (BuyerViewModel, SellerViewModel) | Create saat chat pertama dibuka, Read daftar pesan untuk peserta |
| 8 | messages | public.messages | message_id (uuid PK), conversation_id (FK conversations), sender_id (FK profiles), client_request_id (uuid), body (text), sent_at, constraint unik (conversation_id, client_request_id) | Modul 1 & Modul 2 (BuyerViewModel, SellerViewModel) | Create idempoten saat kirim ulang gagal, Read riwayat percakapan |
| 9 | offers / purchase_requests | public.offers | offer_id (uuid PK), conversation_id (FK conversations), listing_id (FK products), proposed_by (FK profiles), amount_idr (int > 0), meeting_at (timestamptz), meeting_place (text), status (pending/accepted/rejected/cancelled/superseded/completed), supersedes_offer_id (uuid nullable), created_at | Modul 2 (BuyerViewModel) & Modul 1 (SellerViewModel) | Create tawaran pembeli atau tawaran balik penjual, Read riwayat tawaran, Update status atomik |
| 10 | cod_agreements | public.cod_agreements | agreement_id (uuid PK), offer_id (FK offers), listing_id (FK products), buyer_id (FK profiles), seller_id (FK profiles), agreed_price_idr (int > 0), meeting_at (timestamptz), meeting_place (text), status (active/overdue/completed/cancelled), completed_at, cancelled_at | Modul 1 & Modul 2 (BuyerViewModel, SellerViewModel) | Create lewat fungsi RPC atomik TRX-2, Read khusus peserta, Update selesai atau batal |
| 11 | blocks dan reports | public.blocks dan public.reports | blocks (block_id uuid PK, blocker_id, blocked_id, created_at) dan reports (report_id uuid PK, reporter_id, target_type listing/account, target_id, reason_code, notes, status open/reviewed/resolved/dismissed, resolution, created_at) | Modul 3 Kak Kevin (AdminViewModel) | Pengguna Create laporan atau blokir, sementara Admin Read antrean laporan dan Update status serta resolution |
| 12 | deletion_requests | public.deletion_requests | request_id (uuid PK), user_id (FK profiles), status (pending/processing/completed), impact_snapshot (jsonb), requested_at, resolved_at, indeks unik parsial per user_id saat pending | Modul 3 & Bersama (ProfileViewModel, AdminViewModel) | Create idempoten tanpa duplikasi permintaan aktif, Read status oleh pemilik akun dan Admin |

## Kebijakan Keamanan RLS dan Konsistensi Transaksi

Seluruh tabel pada skema public wajib mengaktifkan Row Level Security. Kebijakan akses membedakan empat tingkatan pelaku: Pengunjung tanpa login, Pemilik data, Peserta percakapan atau transaksi, serta Admin dengan nilai kolom role bernilai admin pada tabel profiles.

| Tabel | Baca (SELECT) | Tulis dan Ubah (INSERT, UPDATE, DELETE) | Penjaga Integritas Tambahan |
| --- | --- | --- | --- |
| profiles | Pemilik membaca seluruh kolom miliknya, sedangkan publik hanya melihat display_name dan kecamatan lewat view aman tanpa phone atau email | Pemilik hanya bisa mengubah display_name, phone, dan home_district_code, sedangkan kolom role hanya boleh diubah dari konsol backend Supabase | Mencegah eskalasi hak akses menjadi admin dari klien Android |
| categories | Publik dan seluruh pengguna dapat membaca daftar kategori aktif, sedangkan Admin membaca seluruh kategori aktif maupun nonaktif | Hanya pengguna dengan role admin yang dapat menjalankan INSERT dan UPDATE | Kategori yang sudah dipakai produk lama dinonaktifkan lewat is_active = false bukan DELETE |
| products | Pengunjung hanya melihat produk dengan availability_status available dan moderation_status approved, penjual melihat seluruh miliknya, dan Admin melihat seluruh antrean | Penjual hanya dapat INSERT dan UPDATE produk miliknya sesuai aturan status, sedangkan Admin hanya mengubah moderation_status dan moderation_note | Trigger atau RLS menolak perubahan price_idr, size_label, condition_code, atau arsip oleh penjual saat availability_status bernilai reserved |
| listing_measurements & listing_photos | Mengikuti visibilitas produk induk pada tabel products | Hanya seller_id pemilik produk induk yang dapat menambah atau memperbarui baris ketika produk belum berstatus reserved atau sold | Menjamin setiap foto di tabel terhubung ke objek valid milik penjual di Storage |
| favorites | Hanya user_id pemilik baris yang dapat membaca daftar favorit miliknya | Hanya user_id pemilik yang dapat INSERT dan DELETE baris miliknya | Constraint unik (user_id, listing_id) mencegah entri ganda |
| conversations & messages | Hanya buyer_id atau seller_id di percakapan terkait yang dapat membaca baris percakapan dan pesan | Peserta percakapan dapat mengirim pesan selama tidak ada catatan blokir aktif di tabel blocks antara kedua akun | Constraint unik (conversation_id, client_request_id) mencegah pesan ganda akibat ulang kirim |
| offers & cod_agreements | Hanya buyer_id dan seller_id transaksi terkait yang dapat membaca detail titik temu dan harga kesepakatan | Tawaran baru ditolak jika status produk bukan available, dan penerimaan tawaran berjalan lewat RPC PostgreSQL bertipe SECURITY DEFINER dengan pengecekan auth.uid() | Fungsi RPC mengunci baris products dengan SELECT FOR UPDATE agar dua klik paralel menghasilkan paling banyak satu cod_agreements aktif |
| blocks & reports | Pelapor atau pemblokir membaca catatannya sendiri, sedangkan Admin membaca seluruh tabel reports untuk moderasi | Pengguna terautentikasi dapat membuat laporan dan blokir, dan hanya Admin yang dapat memperbarui status dan resolution pada reports | Pelapor tidak dapat melihat laporan milik pengguna lain |
| deletion_requests | Pemilik akun membaca permintaan miliknya, sedangkan Admin membaca antrean untuk pemrosesan | Pemilik akun dapat membuat satu permintaan berstatus pending, dan Admin memperbarui status penyelesaian | Indeks unik parsial pada (user_id) WHERE status = pending memastikan pengiriman ulang tidak membuat baris ganda |

### Kontrak RPC Atomik untuk TRX-2

Ketika penjual menerima salah satu tawaran di ruang chat, SellerViewModel tidak melakukan tiga kueri terpisah dari perangkat Android. Aplikasi memanggil satu fungsi RPC PostgreSQL bernama accept_offer_and_lock_listing(p_offer_id uuid) agar status tawaran, status produk, penolakan tawaran pesaing, dan pembuatan baris cod_agreements selesai dalam satu transaksi atomik.

```sql
CREATE OR REPLACE FUNCTION public.accept_offer_and_lock_listing(p_offer_id uuid)
RETURNS uuid
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
  v_offer public.offers%ROWTYPE;
  v_product public.products%ROWTYPE;
  v_agreement_id uuid;
BEGIN
  SELECT * INTO v_offer FROM public.offers WHERE offer_id = p_offer_id FOR UPDATE;
  IF NOT FOUND OR v_offer.status <> 'pending' THEN
    RAISE EXCEPTION 'Tawaran sudah tidak aktif';
  END IF;

  SELECT * INTO v_product FROM public.products WHERE listing_id = v_offer.listing_id FOR UPDATE;
  IF v_product.seller_id <> auth.uid() THEN
    RAISE EXCEPTION 'Hanya penjual yang dapat menerima tawaran';
  END IF;
  IF v_product.availability_status <> 'available' THEN
    RAISE EXCEPTION 'Pakaian sudah tidak tersedia untuk kesepakatan baru';
  END IF;

  UPDATE public.offers SET status = 'accepted' WHERE offer_id = p_offer_id;
  UPDATE public.offers
    SET status = 'superseded'
    WHERE listing_id = v_offer.listing_id AND offer_id <> p_offer_id AND status = 'pending';

  UPDATE public.products SET availability_status = 'reserved' WHERE listing_id = v_offer.listing_id;

  INSERT INTO public.cod_agreements (
    offer_id, listing_id, buyer_id, seller_id, agreed_price_idr, meeting_at, meeting_place, status
  )
  SELECT
    v_offer.offer_id, v_offer.listing_id, c.buyer_id, c.seller_id,
    v_offer.amount_idr, v_offer.meeting_at, v_offer.meeting_place, 'active'
  FROM public.conversations c
  WHERE c.conversation_id = v_offer.conversation_id
  RETURNING agreement_id INTO v_agreement_id;

  RETURN v_agreement_id;
END;
$$;
```

## Konfigurasi Bucket Supabase Storage

Seluruh foto pakaian disimpan pada bucket bernama listing-photos, sedangkan foto profil opsional memakai bucket avatars. Akses baca publik pada listing-photos diperbolehkan untuk menampilkan katalog ke pengunjung, sedangkan izin tulis dibatasi agar penjual hanya bisa mengunggah dan menghapus objek di bawah folder identitas miliknya sendiri.

```text
listing-photos/
  listings/{seller_user_id}/{listing_id}/
    front_{uuid}.jpg
    back_{uuid}.jpg
    detail_{uuid}.jpg
    defect_{uuid}.jpg

avatars/
  profiles/{user_id}/avatar.jpg
```

Pada SellerViewModel, keempat slot foto dikelola sebagai daftar state terpisah berisikan photoRole, localUri, uploadState (Idle, Uploading, Uploaded, Failed), dan remoteObjectPath. Apabila satu unggahan gagal karena koneksi kampus terputus, penjual cukup menekan tombol Coba Lagi pada slot tersebut tanpa mengunggah ulang tiga foto lain yang sudah berstatus Uploaded.

## Pengikatan Tema dan Komponen Jetpack Compose

Token warna dan tipografi dari DESIGN.md diterjemahkan langsung menjadi objek tema Kotlin agar tampilan aplikasi Android sama persis dengan prototipe FigCraft.

```kotlin
package id.ac.ub.preluv.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object PreLuvColors {
    val Background = Color(0xFFF7F4ED)
    val Surface = Color(0xFFFFFFFF)
    val GarmentStage = Color(0xFFECE5D6)
    val TextPrimary = Color(0xFF202821)
    val TextSecondary = Color(0xFF505C52)
    val ActionPrimary = Color(0xFF24533D)
    val ActionSelectedBg = Color(0xFFE1EFE4)
    val InkDark = Color(0xFF1E2B24)
    val CampusAmber = Color(0xFFE8B96A)
    val BorderSubtle = Color(0xFFD7DDD3)
    val BorderControl = Color(0xFF717F74)
    val StatusAvailableBg = Color(0xFFE1EFE4)
    val StatusAvailableFg = Color(0xFF24533D)
    val StatusReservedBg = Color(0xFFFFF0CE)
    val StatusReservedFg = Color(0xFF714A18)
    val StatusErrorBg = Color(0xFFFCE6E1)
    val StatusErrorFg = Color(0xFF842E26)
    val StatusClosedBg = Color(0xFFE9EDE8)
    val StatusClosedFg = Color(0xFF4C574F)
}

object PreLuvSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val ScreenMargin = 16.dp
    val Lg = 20.dp
    val Xl = 24.dp
    val Xxl = 32.dp
    val Section = 40.dp
    val MinTouchTarget = 48.dp
}

object PreLuvRadius {
    val Small = 8.dp
    val Card = 12.dp
    val Sheet = 20.dp
}

// Gunakan AlloVariable.ttf pada API 26+ dengan setelan ROND=50 atau fallback OTF statis
object PreLuvTypography {
    val Display = TextStyle(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold)
    val ScreenTitle = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold)
    val Price = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
    val SectionTitle = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold)
    val Body = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal)
    val Control = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
    val Meta = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
    val Caption = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
}
```

### Pengikatan Daftar Compose ke ViewModel per Modul

Setiap daftar dinamis di Jetpack Compose wajib memasang parameter key unik agar pembaruan status atau unggahan tidak mengulang perenderan seluruh baris.

| Layar / Fitur | Modul | ViewModel & StateFlow | Komponen Daftar Compose | Tabel Sumber & Aksi |
| --- | --- | --- | --- | --- |
| Jelajah Katalog | Modul 2 (Anggota 2) | BuyerViewModel.catalogState | LazyVerticalGrid dengan 2 kolom pada 360 dp atau 1 kolom saat lebar < 340 dp atau fontScale >= 1.3f, key = { it.listingId } | Read products + listing_photos (cover) |
| Daftar Favorit & Riwayat | Modul 2 (Anggota 2) | BuyerViewModel.favoritesState | LazyColumn dengan penanda lencana Terjual bila status berubah, key = { it.favoriteId } | Create, Read, Delete favorites |
| Ruang Chat & Tawaran | Modul 1 & 2 | BuyerViewModel / SellerViewModel | LazyColumn terbalik untuk pesan dan OfferCard inline dengan tombol Kirim Ulang untuk pesan gagal | Create dan Read messages serta offers |
| Produk Saya & Tawaran Masuk | Modul 1 (Anggota 1) | SellerViewModel.myListingsState | LazyColumn dengan tab Tersedia, Dipesan, Draf, Terjual serta baris tawaran masuk, key = { it.listingId } | Create, Read, Update products, listing_measurements, listing_photos |
| Kelola Kategori Admin | Modul 3 (Kak Kevin) | AdminViewModel.categoriesState | LazyColumn menampilkan kategori aktif dan nonaktif dengan tombol Nonaktifkan, key = { it.categoryId } | Create, Read, Update categories |
| Antrean Moderasi Produk & Laporan | Modul 3 (Kak Kevin) | AdminViewModel.moderationState | LazyColumn menampilkan foto bukti, harga, kondisi, alasan laporan, serta tombol Setujui atau Tolak dengan moderation_note | Read dan Update products serta reports |
