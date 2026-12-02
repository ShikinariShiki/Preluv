-- PreLuv PAM - Idempotent Realistic Malang Demo Catalog Seed
-- Run in Supabase SQL Editor after migrations 001 and 002.
-- Populates active clothing categories, demo Malang campus sellers, and 6 approved listings
-- with real measurements and clothing photography URLs across all 5 Malang districts.

-- 1. Ensure active clothing categories exist
INSERT INTO public.categories (name, parent_id, label, description, is_active)
VALUES
    ('atasan', NULL, 'Atasan', 'Kaos, blus, tunik, dan atasan kasual', true),
    ('kemeja', NULL, 'Kemeja', 'Kemeja lengan panjang, lengan pendek, dan flanel', true),
    ('jaket_luaran', NULL, 'Jaket & Luaran', 'Jaket, kardigan, blazer, dan hoodie', true),
    ('bawahan', NULL, 'Bawahan', 'Celana panjang, rok, culotte, dan celana pendek', true),
    ('rajut', NULL, 'Rajut', 'Sweater rajut, vest rajut, dan knitwear', true)
ON CONFLICT (name) DO UPDATE SET
    label = EXCLUDED.label,
    description = EXCLUDED.description,
    is_active = EXCLUDED.is_active;

-- 2. Seed deterministic demo campus seller accounts (idempotent)
INSERT INTO auth.users (
    id,
    instance_id,
    aud,
    role,
    email,
    encrypted_password,
    email_confirmed_at,
    confirmation_token,
    recovery_token,
    email_change_token_new,
    email_change,
    raw_app_meta_data,
    raw_user_meta_data,
    created_at,
    updated_at
)
VALUES
    (
        '11111111-1111-4111-8111-111111111101',
        '00000000-0000-0000-0000-000000000000',
        'authenticated',
        'authenticated',
        'rizqi.demo@preluv.ub.ac.id',
        '$2a$10$7EqJtq98hPqEX7fNZaFWoO5m2g9x4v2d3l2r1y7M9s7z7x8c9v0b2',
        now(),
        '',
        '',
        '',
        '',
        '{"provider":"email","providers":["email"]}'::jsonb,
        '{"display_name":"Rizqi Pratama","preferred_mode":"seller"}'::jsonb,
        now(),
        now()
    ),
    (
        '11111111-1111-4111-8111-111111111102',
        '00000000-0000-0000-0000-000000000000',
        'authenticated',
        'authenticated',
        'dimas.demo@preluv.ub.ac.id',
        '$2a$10$7EqJtq98hPqEX7fNZaFWoO5m2g9x4v2d3l2r1y7M9s7z7x8c9v0b2',
        now(),
        '',
        '',
        '',
        '',
        '{"provider":"email","providers":["email"]}'::jsonb,
        '{"display_name":"Dimas Saputra","preferred_mode":"both"}'::jsonb,
        now(),
        now()
    ),
    (
        '11111111-1111-4111-8111-111111111103',
        '00000000-0000-0000-0000-000000000000',
        'authenticated',
        'authenticated',
        'rina.demo@preluv.ub.ac.id',
        '$2a$10$7EqJtq98hPqEX7fNZaFWoO5m2g9x4v2d3l2r1y7M9s7z7x8c9v0b2',
        now(),
        '',
        '',
        '',
        '',
        '{"provider":"email","providers":["email"]}'::jsonb,
        '{"display_name":"Rina Kartika","preferred_mode":"both"}'::jsonb,
        now(),
        now()
    ),
    (
        '11111111-1111-4111-8111-111111111104',
        '00000000-0000-0000-0000-000000000000',
        'authenticated',
        'authenticated',
        'fajar.demo@preluv.ub.ac.id',
        '$2a$10$7EqJtq98hPqEX7fNZaFWoO5m2g9x4v2d3l2r1y7M9s7z7x8c9v0b2',
        now(),
        '',
        '',
        '',
        '',
        '{"provider":"email","providers":["email"]}'::jsonb,
        '{"display_name":"Fajar Nugroho","preferred_mode":"seller"}'::jsonb,
        now(),
        now()
    ),
    (
        '11111111-1111-4111-8111-111111111105',
        '00000000-0000-0000-0000-000000000000',
        'authenticated',
        'authenticated',
        'nadia.demo@preluv.ub.ac.id',
        '$2a$10$7EqJtq98hPqEX7fNZaFWoO5m2g9x4v2d3l2r1y7M9s7z7x8c9v0b2',
        now(),
        '',
        '',
        '',
        '',
        '{"provider":"email","providers":["email"]}'::jsonb,
        '{"display_name":"Nadia Putri","preferred_mode":"both"}'::jsonb,
        now(),
        now()
    )
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.profiles (user_id, display_name, home_district_code, role, email_verified_at, account_status, preferred_mode)
VALUES
    ('11111111-1111-4111-8111-111111111101', 'Rizqi Pratama', 'lowokwaru', 'user', now(), 'active', 'seller'),
    ('11111111-1111-4111-8111-111111111102', 'Dimas Saputra', 'sukun', 'user', now(), 'active', 'both'),
    ('11111111-1111-4111-8111-111111111103', 'Rina Kartika', 'lowokwaru', 'user', now(), 'active', 'both'),
    ('11111111-1111-4111-8111-111111111104', 'Fajar Nugroho', 'blimbing', 'user', now(), 'active', 'seller'),
    ('11111111-1111-4111-8111-111111111105', 'Nadia Putri', 'klojen', 'user', now(), 'active', 'both')
ON CONFLICT (user_id) DO UPDATE SET
    display_name = EXCLUDED.display_name,
    home_district_code = EXCLUDED.home_district_code,
    account_status = 'active';

-- 3. Seed 6 approved Malang campus listings across districts and categories
WITH cat AS (
    SELECT name, category_id FROM public.categories
)
INSERT INTO public.products (
    listing_id,
    seller_id,
    category_id,
    title,
    description,
    price_idr,
    district_code,
    size_label,
    size_filter_code,
    condition_code,
    defect_description,
    availability_status,
    moderation_status,
    swap_enabled,
    published_at
)
VALUES
    (
        '22222222-2222-4222-8222-222222222201',
        '11111111-1111-4111-8111-111111111101',
        (SELECT category_id FROM cat WHERE name = 'kemeja'),
        'Kemeja Flanel Kotak Navy',
        'Katun flanel tebal lembut, kancing lengkap, nyaman untuk kelas pagi di area UB.',
        45000,
        'lowokwaru',
        'M',
        'm',
        'Baik',
        'Warna manset kiri sedikit pudar halus karena cuci biasa.',
        'available',
        'approved',
        true,
        now() - interval '6 hours'
    ),
    (
        '22222222-2222-4222-8222-222222222202',
        '11111111-1111-4111-8111-111111111102',
        (SELECT category_id FROM cat WHERE name = 'jaket_luaran'),
        'Jaket Denim Washed Vintage',
        'Denim medium-weight dengan jahitan rapi, kancing logam lengkap dan kantong dalam luas.',
        85000,
        'sukun',
        'L',
        'l',
        'Baik',
        'Fading halus di bagian ujung lengan kiri.',
        'available',
        'approved',
        false,
        now() - interval '12 hours'
    ),
    (
        '22222222-2222-4222-8222-222222222203',
        '11111111-1111-4111-8111-111111111103',
        (SELECT category_id FROM cat WHERE name = 'rajut'),
        'Kardigan Rajut Oat Cream',
        'Rajut lembut hangat dan tidak gatal, cocok untuk ruangan ber-AC atau hujan sore di Malang.',
        65000,
        'lowokwaru',
        'Free Size',
        'free',
        'Seperti Baru',
        '',
        'available',
        'approved',
        true,
        now() - interval '18 hours'
    ),
    (
        '22222222-2222-4222-8222-222222222204',
        '11111111-1111-4111-8111-111111111104',
        (SELECT category_id FROM cat WHERE name = 'bawahan'),
        'Celana Chino Olive Straight',
        'Bahan katun twill stretch yang rapi dipakai kuliah atau praktikum, resleting lancar.',
        72000,
        'blimbing',
        '30',
        'm',
        'Baik',
        'Titik pudar kecil di bawah lutut kanan.',
        'available',
        'approved',
        true,
        now() - interval '1 day'
    ),
    (
        '22222222-2222-4222-8222-222222222205',
        '11111111-1111-4111-8111-111111111105',
        (SELECT category_id FROM cat WHERE name = 'atasan'),
        'Blus Linen Sage Minimalis',
        'Linen katun adem warna sage natural, baru dipakai dua kali, jahitan kerah masih kencang.',
        55000,
        'klojen',
        'S',
        's',
        'Seperti Baru',
        '',
        'available',
        'approved',
        false,
        now() - interval '2 days'
    ),
    (
        '22222222-2222-4222-8222-222222222206',
        '11111111-1111-4111-8111-111111111102',
        (SELECT category_id FROM cat WHERE name = 'jaket_luaran'),
        'Overshirt Corduroy Coklat Tua',
        'Corduroy halus nyaman dijadikan outer harian, kancing penuh tanpa robek.',
        92000,
        'kedungkandang',
        'XL',
        'xl',
        'Baik',
        '',
        'available',
        'approved',
        true,
        now() - interval '3 days'
    )
ON CONFLICT (listing_id) DO UPDATE SET
    title = EXCLUDED.title,
    description = EXCLUDED.description,
    price_idr = EXCLUDED.price_idr,
    district_code = EXCLUDED.district_code,
    availability_status = 'available',
    moderation_status = 'approved';

-- 4. Seed garment measurements (cm)
INSERT INTO public.listing_measurements (listing_id, measurement_type, value_cm)
VALUES
    ('22222222-2222-4222-8222-222222222201', 'chest_width', 54.0),
    ('22222222-2222-4222-8222-222222222201', 'top_length', 70.0),
    ('22222222-2222-4222-8222-222222222202', 'chest_width', 58.0),
    ('22222222-2222-4222-8222-222222222202', 'top_length', 68.0),
    ('22222222-2222-4222-8222-222222222203', 'chest_width', 52.0),
    ('22222222-2222-4222-8222-222222222203', 'top_length', 62.0),
    ('22222222-2222-4222-8222-222222222204', 'waist_circ', 78.0),
    ('22222222-2222-4222-8222-222222222204', 'bottom_length', 96.0),
    ('22222222-2222-4222-8222-222222222205', 'chest_width', 47.0),
    ('22222222-2222-4222-8222-222222222205', 'top_length', 63.0),
    ('22222222-2222-4222-8222-222222222206', 'chest_width', 60.0),
    ('22222222-2222-4222-8222-222222222206', 'top_length', 73.0)
ON CONFLICT (listing_id, measurement_type) DO UPDATE SET
    value_cm = EXCLUDED.value_cm;

-- 5. Seed garment photo URLs (real clothing photographs)
INSERT INTO public.listing_photos (listing_id, object_path, photo_role, sort_order, is_cover)
VALUES
    ('22222222-2222-4222-8222-222222222201', 'https://images.unsplash.com/photo-1596755094514-f87e34085b2c?auto=format&fit=crop&w=800&q=80', 'front', 0, true),
    ('22222222-2222-4222-8222-222222222201', 'https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?auto=format&fit=crop&w=800&q=80', 'detail', 2, false),
    ('22222222-2222-4222-8222-222222222202', 'https://images.unsplash.com/photo-1576995853123-5a10305d93c0?auto=format&fit=crop&w=800&q=80', 'front', 0, true),
    ('22222222-2222-4222-8222-222222222202', 'https://images.unsplash.com/photo-1551537482-f2075a1d41f2?auto=format&fit=crop&w=800&q=80', 'detail', 2, false),
    ('22222222-2222-4222-8222-222222222203', 'https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?auto=format&fit=crop&w=800&q=80', 'front', 0, true),
    ('22222222-2222-4222-8222-222222222204', 'https://images.unsplash.com/photo-1473966968600-fa801b869a1a?auto=format&fit=crop&w=800&q=80', 'front', 0, true),
    ('22222222-2222-4222-8222-222222222205', 'https://images.unsplash.com/photo-1564257631407-4deb1f99d992?auto=format&fit=crop&w=800&q=80', 'front', 0, true),
    ('22222222-2222-4222-8222-222222222206', 'https://images.unsplash.com/photo-1591047139829-d91aecb6caea?auto=format&fit=crop&w=800&q=80', 'front', 0, true)
ON CONFLICT (listing_id, photo_role) DO UPDATE SET
    object_path = EXCLUDED.object_path,
    is_cover = EXCLUDED.is_cover;
