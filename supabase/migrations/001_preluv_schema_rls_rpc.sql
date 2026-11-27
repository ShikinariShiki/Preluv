-- PreLuv PAM - Core PostgreSQL Schema, RLS, Storage, Triggers, and Atomic RPC
-- Aligns with PRD.md and docs/supabase-compose-contract.md

CREATE SCHEMA IF NOT EXISTS private;

REVOKE ALL ON SCHEMA private FROM PUBLIC;
GRANT USAGE ON SCHEMA private TO authenticated;

-- ---------------------------------------------------------------------------
-- 1. Core Tables (12 logical entities across 13 contract tables + public directory)
-- ---------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS public.profiles (
    user_id uuid PRIMARY KEY REFERENCES auth.users (id) ON DELETE CASCADE,
    display_name text NOT NULL DEFAULT '',
    phone text,
    home_district_code text,
    avatar_url text,
    role text NOT NULL DEFAULT 'user' CHECK (role IN ('user', 'admin')),
    email_verified_at timestamptz,
    account_status text NOT NULL DEFAULT 'active'
        CHECK (account_status IN ('active', 'suspended', 'pending_deletion', 'deleted')),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

-- Public-safe projection synced from public.profiles so public_profiles view
-- uses security_invoker = true without exposing phone, role, or email_verified_at.
CREATE TABLE IF NOT EXISTS public.profile_directory (
    user_id uuid PRIMARY KEY REFERENCES public.profiles (user_id) ON DELETE CASCADE,
    display_name text NOT NULL DEFAULT '',
    home_district_code text,
    avatar_url text,
    account_status text NOT NULL DEFAULT 'active'
        CHECK (account_status IN ('active', 'suspended', 'pending_deletion', 'deleted')),
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.categories (
    category_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name text NOT NULL UNIQUE,
    parent_id uuid REFERENCES public.categories (category_id) ON DELETE RESTRICT,
    label text NOT NULL,
    description text NOT NULL DEFAULT '',
    is_active boolean NOT NULL DEFAULT true,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.products (
    listing_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    seller_id uuid NOT NULL REFERENCES public.profiles (user_id) ON DELETE CASCADE,
    category_id uuid NOT NULL REFERENCES public.categories (category_id) ON DELETE RESTRICT,
    title text NOT NULL CHECK (char_length(trim(title)) > 0),
    description text NOT NULL DEFAULT '',
    price_idr integer NOT NULL CHECK (price_idr > 0),
    district_code text NOT NULL,
    size_label text NOT NULL,
    size_filter_code text NOT NULL,
    condition_code text NOT NULL,
    defect_description text NOT NULL DEFAULT '',
    availability_status text NOT NULL DEFAULT 'draft'
        CHECK (availability_status IN ('draft', 'available', 'reserved', 'sold', 'archived')),
    moderation_status text NOT NULL DEFAULT 'pending'
        CHECK (moderation_status IN ('pending', 'approved', 'rejected', 'hidden')),
    moderation_note text,
    swap_enabled boolean NOT NULL DEFAULT false,
    client_request_id uuid,
    published_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT products_seller_client_req_unique UNIQUE (seller_id, client_request_id)
);

CREATE TABLE IF NOT EXISTS public.listing_measurements (
    measurement_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    listing_id uuid NOT NULL REFERENCES public.products (listing_id) ON DELETE CASCADE,
    measurement_type text NOT NULL
        CHECK (measurement_type IN ('chest_width', 'top_length', 'waist_circ', 'bottom_length')),
    value_cm numeric(6, 2) NOT NULL CHECK (value_cm > 0),
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT listing_measurements_listing_type_unique UNIQUE (listing_id, measurement_type)
);

CREATE TABLE IF NOT EXISTS public.listing_photos (
    photo_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    listing_id uuid NOT NULL REFERENCES public.products (listing_id) ON DELETE CASCADE,
    object_path text NOT NULL,
    photo_role text NOT NULL CHECK (photo_role IN ('front', 'back', 'detail', 'defect')),
    sort_order integer NOT NULL DEFAULT 0,
    is_cover boolean NOT NULL DEFAULT false,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT listing_photos_listing_role_unique UNIQUE (listing_id, photo_role)
);

CREATE TABLE IF NOT EXISTS public.favorites (
    favorite_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL REFERENCES public.profiles (user_id) ON DELETE CASCADE,
    listing_id uuid NOT NULL REFERENCES public.products (listing_id) ON DELETE CASCADE,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT favorites_user_listing_unique UNIQUE (user_id, listing_id)
);

CREATE TABLE IF NOT EXISTS public.conversations (
    conversation_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    listing_id uuid NOT NULL REFERENCES public.products (listing_id) ON DELETE CASCADE,
    buyer_id uuid NOT NULL REFERENCES public.profiles (user_id) ON DELETE CASCADE,
    seller_id uuid NOT NULL REFERENCES public.profiles (user_id) ON DELETE CASCADE,
    updated_at timestamptz NOT NULL DEFAULT now(),
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT conversations_listing_buyer_unique UNIQUE (listing_id, buyer_id),
    CONSTRAINT conversations_distinct_parties CHECK (buyer_id <> seller_id)
);

CREATE TABLE IF NOT EXISTS public.messages (
    message_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    conversation_id uuid NOT NULL REFERENCES public.conversations (conversation_id) ON DELETE CASCADE,
    sender_id uuid NOT NULL REFERENCES public.profiles (user_id) ON DELETE CASCADE,
    client_request_id uuid NOT NULL,
    body text NOT NULL CHECK (char_length(trim(body)) > 0),
    sent_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT messages_conversation_client_req_unique UNIQUE (conversation_id, client_request_id)
);

CREATE TABLE IF NOT EXISTS public.offers (
    offer_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    conversation_id uuid NOT NULL REFERENCES public.conversations (conversation_id) ON DELETE CASCADE,
    listing_id uuid NOT NULL REFERENCES public.products (listing_id) ON DELETE CASCADE,
    proposed_by uuid NOT NULL REFERENCES public.profiles (user_id) ON DELETE CASCADE,
    amount_idr integer NOT NULL CHECK (amount_idr > 0),
    meeting_at timestamptz NOT NULL,
    meeting_place text NOT NULL CHECK (char_length(trim(meeting_place)) > 0),
    status text NOT NULL DEFAULT 'pending'
        CHECK (status IN ('pending', 'accepted', 'rejected', 'cancelled', 'superseded', 'completed')),
    supersedes_offer_id uuid REFERENCES public.offers (offer_id) ON DELETE SET NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.cod_agreements (
    agreement_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    offer_id uuid NOT NULL UNIQUE REFERENCES public.offers (offer_id) ON DELETE RESTRICT,
    listing_id uuid NOT NULL REFERENCES public.products (listing_id) ON DELETE RESTRICT,
    buyer_id uuid NOT NULL REFERENCES public.profiles (user_id) ON DELETE RESTRICT,
    seller_id uuid NOT NULL REFERENCES public.profiles (user_id) ON DELETE RESTRICT,
    agreed_price_idr integer NOT NULL CHECK (agreed_price_idr > 0),
    meeting_at timestamptz NOT NULL,
    meeting_place text NOT NULL CHECK (char_length(trim(meeting_place)) > 0),
    status text NOT NULL DEFAULT 'active'
        CHECK (status IN ('active', 'overdue', 'completed', 'cancelled')),
    completed_at timestamptz,
    cancelled_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT cod_agreements_distinct_parties CHECK (buyer_id <> seller_id)
);

CREATE TABLE IF NOT EXISTS public.blocks (
    block_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    blocker_id uuid NOT NULL REFERENCES public.profiles (user_id) ON DELETE CASCADE,
    blocked_id uuid NOT NULL REFERENCES public.profiles (user_id) ON DELETE CASCADE,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT blocks_blocker_blocked_unique UNIQUE (blocker_id, blocked_id),
    CONSTRAINT blocks_no_self CHECK (blocker_id <> blocked_id)
);

CREATE TABLE IF NOT EXISTS public.reports (
    report_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    reporter_id uuid NOT NULL REFERENCES public.profiles (user_id) ON DELETE CASCADE,
    target_type text NOT NULL CHECK (target_type IN ('listing', 'account')),
    target_id uuid NOT NULL,
    reason_code text NOT NULL CHECK (char_length(trim(reason_code)) > 0),
    notes text NOT NULL DEFAULT '',
    status text NOT NULL DEFAULT 'open'
        CHECK (status IN ('open', 'reviewed', 'resolved', 'dismissed')),
    resolution text,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.deletion_requests (
    request_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL REFERENCES public.profiles (user_id) ON DELETE CASCADE,
    status text NOT NULL DEFAULT 'pending'
        CHECK (status IN ('pending', 'processing', 'completed')),
    impact_snapshot jsonb NOT NULL DEFAULT '{}'::jsonb,
    requested_at timestamptz NOT NULL DEFAULT now(),
    resolved_at timestamptz
);

-- ---------------------------------------------------------------------------
-- 2. Partial Unique Indexes and Foreign Key / Query Performance Indexes
-- ---------------------------------------------------------------------------

CREATE UNIQUE INDEX IF NOT EXISTS deletion_requests_one_pending_per_user_idx
    ON public.deletion_requests (user_id)
    WHERE status = 'pending';

CREATE UNIQUE INDEX IF NOT EXISTS cod_agreements_one_active_per_listing_idx
    ON public.cod_agreements (listing_id)
    WHERE status IN ('active', 'overdue');

CREATE INDEX IF NOT EXISTS categories_parent_id_idx ON public.categories (parent_id);
CREATE INDEX IF NOT EXISTS products_seller_id_idx ON public.products (seller_id);
CREATE INDEX IF NOT EXISTS products_category_id_idx ON public.products (category_id);
CREATE INDEX IF NOT EXISTS products_public_catalog_idx
    ON public.products (district_code, price_idr, created_at DESC)
    WHERE availability_status = 'available' AND moderation_status = 'approved';
CREATE INDEX IF NOT EXISTS listing_measurements_listing_id_idx ON public.listing_measurements (listing_id);
CREATE INDEX IF NOT EXISTS listing_photos_listing_id_idx ON public.listing_photos (listing_id);
CREATE INDEX IF NOT EXISTS favorites_listing_id_idx ON public.favorites (listing_id);
CREATE INDEX IF NOT EXISTS conversations_buyer_id_idx ON public.conversations (buyer_id);
CREATE INDEX IF NOT EXISTS conversations_seller_id_idx ON public.conversations (seller_id);
CREATE INDEX IF NOT EXISTS messages_sender_id_idx ON public.messages (sender_id);
CREATE INDEX IF NOT EXISTS messages_conversation_sent_at_idx ON public.messages (conversation_id, sent_at DESC);
CREATE INDEX IF NOT EXISTS offers_conversation_id_idx ON public.offers (conversation_id);
CREATE INDEX IF NOT EXISTS offers_listing_id_idx ON public.offers (listing_id);
CREATE INDEX IF NOT EXISTS offers_proposed_by_idx ON public.offers (proposed_by);
CREATE INDEX IF NOT EXISTS offers_supersedes_offer_id_idx ON public.offers (supersedes_offer_id);
CREATE INDEX IF NOT EXISTS cod_agreements_buyer_id_idx ON public.cod_agreements (buyer_id);
CREATE INDEX IF NOT EXISTS cod_agreements_seller_id_idx ON public.cod_agreements (seller_id);
CREATE INDEX IF NOT EXISTS blocks_blocked_id_idx ON public.blocks (blocked_id);
CREATE INDEX IF NOT EXISTS reports_reporter_id_idx ON public.reports (reporter_id);
CREATE INDEX IF NOT EXISTS reports_status_created_idx ON public.reports (status, created_at DESC);

-- ---------------------------------------------------------------------------
-- 3. Public Safe Profile View (SECURITY INVOKER)
-- ---------------------------------------------------------------------------

CREATE OR REPLACE VIEW public.public_profiles
WITH (security_invoker = true) AS
SELECT
    pd.user_id,
    pd.display_name,
    pd.home_district_code,
    pd.avatar_url,
    pd.created_at
FROM public.profile_directory pd
WHERE pd.account_status = 'active';

-- ---------------------------------------------------------------------------
-- 4. Private Security Helper Functions (Unexposed Schema)
-- ---------------------------------------------------------------------------

CREATE OR REPLACE FUNCTION private.is_admin()
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public
AS $$
    SELECT EXISTS (
        SELECT 1
        FROM public.profiles p
        WHERE p.user_id = (SELECT auth.uid())
          AND p.role = 'admin'
          AND p.account_status = 'active'
    );
$$;

CREATE OR REPLACE FUNCTION private.has_active_block(p_user_a uuid, p_user_b uuid)
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public
AS $$
    SELECT EXISTS (
        SELECT 1
        FROM public.blocks b
        WHERE (b.blocker_id = p_user_a AND b.blocked_id = p_user_b)
           OR (b.blocker_id = p_user_b AND b.blocked_id = p_user_a)
    );
$$;

REVOKE ALL ON FUNCTION private.is_admin() FROM PUBLIC;
GRANT EXECUTE ON FUNCTION private.is_admin() TO authenticated;

REVOKE ALL ON FUNCTION private.has_active_block(uuid, uuid) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION private.has_active_block(uuid, uuid) TO authenticated;

-- ---------------------------------------------------------------------------
-- 5. Triggers for Auth Sync, Integrity Locks, and State Transitions
-- ---------------------------------------------------------------------------

CREATE OR REPLACE FUNCTION private.set_updated_at()
RETURNS trigger
LANGUAGE plpgsql
SET search_path = public
AS $$
BEGIN
    NEW.updated_at := now();
    RETURN NEW;
END;
$$;

CREATE OR REPLACE FUNCTION private.handle_new_user()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
    v_display_name text;
BEGIN
    v_display_name := COALESCE(
        NULLIF(trim(NEW.raw_user_meta_data ->> 'display_name'), ''),
        NULLIF(trim(NEW.raw_user_meta_data ->> 'full_name'), ''),
        NULLIF(split_part(COALESCE(NEW.email, ''), '@', 1), ''),
        'Pengguna PreLuv'
    );

    INSERT INTO public.profiles (user_id, display_name, email_verified_at)
    VALUES (NEW.id, v_display_name, NEW.email_confirmed_at)
    ON CONFLICT (user_id) DO NOTHING;

    RETURN NEW;
END;
$$;

CREATE OR REPLACE FUNCTION private.sync_profile_directory()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
BEGIN
    INSERT INTO public.profile_directory (
        user_id, display_name, home_district_code, avatar_url, account_status, created_at
    )
    VALUES (
        NEW.user_id, NEW.display_name, NEW.home_district_code, NEW.avatar_url, NEW.account_status, NEW.created_at
    )
    ON CONFLICT (user_id) DO UPDATE SET
        display_name = EXCLUDED.display_name,
        home_district_code = EXCLUDED.home_district_code,
        avatar_url = EXCLUDED.avatar_url,
        account_status = EXCLUDED.account_status;

    RETURN NEW;
END;
$$;

-- Guard against non-admin role/status privilege escalation on public.profiles
CREATE OR REPLACE FUNCTION private.guard_profile_update()
RETURNS trigger
LANGUAGE plpgsql
SET search_path = public
AS $$
BEGIN
    IF current_user IN ('authenticated', 'anon') AND NOT private.is_admin() THEN
        IF NEW.role IS DISTINCT FROM OLD.role THEN
            RAISE EXCEPTION 'Tidak diizinkan mengubah role profil dari klien';
        END IF;
        IF NEW.account_status IS DISTINCT FROM OLD.account_status THEN
            RAISE EXCEPTION 'Tidak diizinkan mengubah account_status dari klien';
        END IF;
        IF NEW.email_verified_at IS DISTINCT FROM OLD.email_verified_at THEN
            RAISE EXCEPTION 'Tidak diizinkan mengubah email_verified_at dari klien';
        END IF;
    END IF;
    NEW.updated_at := now();
    RETURN NEW;
END;
$$;

-- Guard against seller edits/archiving while products.availability_status = 'reserved'
-- and protect moderation columns from non-admin mutation.
CREATE OR REPLACE FUNCTION private.guard_product_update()
RETURNS trigger
LANGUAGE plpgsql
SET search_path = public
AS $$
BEGIN
    IF current_user IN ('authenticated', 'anon') AND NOT private.is_admin() THEN
        IF NEW.seller_id IS DISTINCT FROM OLD.seller_id THEN
            RAISE EXCEPTION 'Pemilik listing tidak dapat diubah';
        END IF;

        IF (NEW.moderation_status IS DISTINCT FROM OLD.moderation_status)
           OR (NEW.moderation_note IS DISTINCT FROM OLD.moderation_note) THEN
            -- Allow only seller resubmitting a rejected listing back to pending
            IF NOT (OLD.moderation_status = 'rejected'
                    AND NEW.moderation_status = 'pending'
                    AND NEW.moderation_note IS NULL) THEN
                RAISE EXCEPTION 'Status moderasi hanya dapat diubah oleh admin';
            END IF;
        END IF;

        IF OLD.availability_status = 'reserved' THEN
            IF NEW.price_idr IS DISTINCT FROM OLD.price_idr
               OR NEW.size_label IS DISTINCT FROM OLD.size_label
               OR NEW.size_filter_code IS DISTINCT FROM OLD.size_filter_code
               OR NEW.condition_code IS DISTINCT FROM OLD.condition_code
               OR NEW.title IS DISTINCT FROM OLD.title
               OR NEW.description IS DISTINCT FROM OLD.description
               OR NEW.category_id IS DISTINCT FROM OLD.category_id
               OR NEW.district_code IS DISTINCT FROM OLD.district_code
               OR NEW.defect_description IS DISTINCT FROM OLD.defect_description
               OR NEW.swap_enabled IS DISTINCT FROM OLD.swap_enabled
               OR NEW.availability_status IN ('archived', 'draft') THEN
                RAISE EXCEPTION 'Listing berstatus reserved tidak dapat diubah atau diarsipkan saat kesepakatan COD aktif';
            END IF;
        END IF;

        IF OLD.availability_status = 'sold' AND NEW.availability_status IS DISTINCT FROM OLD.availability_status THEN
            RAISE EXCEPTION 'Listing terjual tidak dapat dibuka kembali';
        END IF;
    END IF;

    IF NEW.availability_status = 'available' AND OLD.availability_status = 'draft' AND NEW.published_at IS NULL THEN
        NEW.published_at := now();
    END IF;

    NEW.updated_at := now();
    RETURN NEW;
END;
$$;

CREATE OR REPLACE FUNCTION private.prepare_conversation_insert()
RETURNS trigger
LANGUAGE plpgsql
SET search_path = public
AS $$
DECLARE
    v_seller_id uuid;
BEGIN
    SELECT p.seller_id INTO v_seller_id
    FROM public.products p
    WHERE p.listing_id = NEW.listing_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Listing tidak ditemukan';
    END IF;

    NEW.seller_id := v_seller_id;
    RETURN NEW;
END;
$$;

CREATE OR REPLACE FUNCTION private.touch_conversation_on_message()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
BEGIN
    UPDATE public.conversations
    SET updated_at = now()
    WHERE conversation_id = NEW.conversation_id;
    RETURN NEW;
END;
$$;

CREATE OR REPLACE FUNCTION private.guard_offer_changes()
RETURNS trigger
LANGUAGE plpgsql
SET search_path = public
AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        IF NEW.supersedes_offer_id IS NOT NULL THEN
            UPDATE public.offers
            SET status = 'superseded'
            WHERE offer_id = NEW.supersedes_offer_id
              AND conversation_id = NEW.conversation_id
              AND status = 'pending';
        END IF;
        RETURN NEW;
    END IF;

    IF TG_OP = 'UPDATE' AND current_user IN ('authenticated', 'anon') THEN
        IF NEW.status = 'accepted' AND OLD.status <> 'accepted' THEN
            RAISE EXCEPTION 'Gunakan RPC accept_offer_and_lock_listing untuk menerima tawaran';
        END IF;
        IF OLD.status <> 'pending' AND NEW.status IS DISTINCT FROM OLD.status THEN
            RAISE EXCEPTION 'Tawaran yang sudah tidak pending tidak dapat diubah';
        END IF;
    END IF;

    RETURN NEW;
END;
$$;

CREATE OR REPLACE FUNCTION private.sync_cod_agreement_state()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
BEGIN
    IF NEW.status = 'completed' AND OLD.status IS DISTINCT FROM 'completed' THEN
        IF NEW.completed_at IS NULL THEN
            NEW.completed_at := now();
        END IF;
        UPDATE public.products
        SET availability_status = 'sold', updated_at = now()
        WHERE listing_id = NEW.listing_id;

        UPDATE public.offers
        SET status = 'completed'
        WHERE offer_id = NEW.offer_id;
    ELSIF NEW.status = 'cancelled' AND OLD.status IS DISTINCT FROM 'cancelled' THEN
        IF NEW.cancelled_at IS NULL THEN
            NEW.cancelled_at := now();
        END IF;
        UPDATE public.products
        SET availability_status = 'available', updated_at = now()
        WHERE listing_id = NEW.listing_id
          AND availability_status = 'reserved';

        UPDATE public.offers
        SET status = 'cancelled'
        WHERE offer_id = NEW.offer_id;
    END IF;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
CREATE TRIGGER on_auth_user_created
    AFTER INSERT ON auth.users
    FOR EACH ROW EXECUTE FUNCTION private.handle_new_user();

DROP TRIGGER IF EXISTS trg_profiles_sync_directory ON public.profiles;
CREATE TRIGGER trg_profiles_sync_directory
    AFTER INSERT OR UPDATE OF display_name, home_district_code, avatar_url, account_status
    ON public.profiles
    FOR EACH ROW EXECUTE FUNCTION private.sync_profile_directory();

DROP TRIGGER IF EXISTS trg_profiles_guard_update ON public.profiles;
CREATE TRIGGER trg_profiles_guard_update
    BEFORE UPDATE ON public.profiles
    FOR EACH ROW EXECUTE FUNCTION private.guard_profile_update();

DROP TRIGGER IF EXISTS trg_categories_updated_at ON public.categories;
CREATE TRIGGER trg_categories_updated_at
    BEFORE UPDATE ON public.categories
    FOR EACH ROW EXECUTE FUNCTION private.set_updated_at();

DROP TRIGGER IF EXISTS trg_products_guard_update ON public.products;
CREATE TRIGGER trg_products_guard_update
    BEFORE UPDATE ON public.products
    FOR EACH ROW EXECUTE FUNCTION private.guard_product_update();

DROP TRIGGER IF EXISTS trg_conversations_prepare ON public.conversations;
CREATE TRIGGER trg_conversations_prepare
    BEFORE INSERT ON public.conversations
    FOR EACH ROW EXECUTE FUNCTION private.prepare_conversation_insert();

DROP TRIGGER IF EXISTS trg_messages_touch_conversation ON public.messages;
CREATE TRIGGER trg_messages_touch_conversation
    AFTER INSERT ON public.messages
    FOR EACH ROW EXECUTE FUNCTION private.touch_conversation_on_message();

DROP TRIGGER IF EXISTS trg_offers_guard_insert ON public.offers;
CREATE TRIGGER trg_offers_guard_insert
    BEFORE INSERT ON public.offers
    FOR EACH ROW EXECUTE FUNCTION private.guard_offer_changes();

DROP TRIGGER IF EXISTS trg_offers_guard_update ON public.offers;
CREATE TRIGGER trg_offers_guard_update
    BEFORE UPDATE ON public.offers
    FOR EACH ROW EXECUTE FUNCTION private.guard_offer_changes();

DROP TRIGGER IF EXISTS trg_cod_agreements_sync ON public.cod_agreements;
CREATE TRIGGER trg_cod_agreements_sync
    BEFORE UPDATE ON public.cod_agreements
    FOR EACH ROW EXECUTE FUNCTION private.sync_cod_agreement_state();

DROP TRIGGER IF EXISTS trg_reports_updated_at ON public.reports;
CREATE TRIGGER trg_reports_updated_at
    BEFORE UPDATE ON public.reports
    FOR EACH ROW EXECUTE FUNCTION private.set_updated_at();

-- ---------------------------------------------------------------------------
-- 6. Atomic TRX-2 RPC (SECURITY DEFINER)
-- ---------------------------------------------------------------------------

CREATE OR REPLACE FUNCTION public.accept_offer_and_lock_listing(p_offer_id uuid)
RETURNS uuid
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
    v_caller uuid := auth.uid();
    v_offer public.offers%ROWTYPE;
    v_product public.products%ROWTYPE;
    v_conversation public.conversations%ROWTYPE;
    v_agreement_id uuid;
BEGIN
    IF v_caller IS NULL THEN
        RAISE EXCEPTION 'Autentikasi diperlukan untuk menerima tawaran';
    END IF;

    SELECT * INTO v_offer
    FROM public.offers
    WHERE offer_id = p_offer_id
    FOR UPDATE;

    IF NOT FOUND OR v_offer.status <> 'pending' THEN
        RAISE EXCEPTION 'Tawaran sudah tidak aktif';
    END IF;

    SELECT * INTO v_product
    FROM public.products
    WHERE listing_id = v_offer.listing_id
    FOR UPDATE;

    IF NOT FOUND OR v_product.seller_id <> v_caller THEN
        RAISE EXCEPTION 'Hanya penjual yang dapat menerima tawaran';
    END IF;

    IF v_product.availability_status <> 'available' OR v_product.moderation_status <> 'approved' THEN
        RAISE EXCEPTION 'Pakaian sudah tidak tersedia untuk kesepakatan baru';
    END IF;

    SELECT * INTO v_conversation
    FROM public.conversations
    WHERE conversation_id = v_offer.conversation_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Percakapan tawaran tidak ditemukan';
    END IF;

    IF private.has_active_block(v_conversation.buyer_id, v_conversation.seller_id) THEN
        RAISE EXCEPTION 'Kesepakatan tidak dapat dibuat karena ada pemblokiran akun';
    END IF;

    UPDATE public.offers
    SET status = 'accepted'
    WHERE offer_id = p_offer_id;

    UPDATE public.offers
    SET status = 'superseded'
    WHERE listing_id = v_offer.listing_id
      AND offer_id <> p_offer_id
      AND status = 'pending';

    UPDATE public.products
    SET availability_status = 'reserved',
        updated_at = now()
    WHERE listing_id = v_offer.listing_id;

    INSERT INTO public.cod_agreements (
        offer_id, listing_id, buyer_id, seller_id,
        agreed_price_idr, meeting_at, meeting_place, status
    )
    VALUES (
        v_offer.offer_id, v_offer.listing_id, v_conversation.buyer_id, v_conversation.seller_id,
        v_offer.amount_idr, v_offer.meeting_at, v_offer.meeting_place, 'active'
    )
    RETURNING agreement_id INTO v_agreement_id;

    RETURN v_agreement_id;
END;
$$;

REVOKE ALL ON FUNCTION public.accept_offer_and_lock_listing(uuid) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION public.accept_offer_and_lock_listing(uuid) TO authenticated;

-- ---------------------------------------------------------------------------
-- 7. Grants and Row Level Security (RLS)
-- ---------------------------------------------------------------------------

GRANT USAGE ON SCHEMA public TO anon, authenticated;

GRANT SELECT ON public.public_profiles TO anon, authenticated;
GRANT SELECT ON public.profile_directory TO anon, authenticated;
GRANT SELECT ON public.categories TO anon, authenticated;
GRANT SELECT ON public.products TO anon, authenticated;
GRANT SELECT ON public.listing_measurements TO anon, authenticated;
GRANT SELECT ON public.listing_photos TO anon, authenticated;

GRANT SELECT, INSERT, UPDATE ON public.profiles TO authenticated;
GRANT INSERT, UPDATE ON public.categories TO authenticated;
GRANT INSERT, UPDATE, DELETE ON public.products TO authenticated;
GRANT INSERT, UPDATE, DELETE ON public.listing_measurements TO authenticated;
GRANT INSERT, UPDATE, DELETE ON public.listing_photos TO authenticated;
GRANT SELECT, INSERT, DELETE ON public.favorites TO authenticated;
GRANT SELECT, INSERT ON public.conversations TO authenticated;
GRANT SELECT, INSERT ON public.messages TO authenticated;
GRANT SELECT, INSERT, UPDATE ON public.offers TO authenticated;
GRANT SELECT, UPDATE ON public.cod_agreements TO authenticated;
GRANT SELECT, INSERT, DELETE ON public.blocks TO authenticated;
GRANT SELECT, INSERT, UPDATE ON public.reports TO authenticated;
GRANT SELECT, INSERT, UPDATE ON public.deletion_requests TO authenticated;

ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.profile_directory ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.categories ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.products ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.listing_measurements ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.listing_photos ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.favorites ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.conversations ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.messages ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.offers ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.cod_agreements ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.blocks ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.reports ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.deletion_requests ENABLE ROW LEVEL SECURITY;

-- profiles
CREATE POLICY "profiles_select_owner_or_admin"
    ON public.profiles FOR SELECT
    TO authenticated
    USING ((SELECT auth.uid()) = user_id OR private.is_admin());

CREATE POLICY "profiles_insert_owner"
    ON public.profiles FOR INSERT
    TO authenticated
    WITH CHECK ((SELECT auth.uid()) = user_id AND role = 'user' AND account_status = 'active');

CREATE POLICY "profiles_update_owner_or_admin"
    ON public.profiles FOR UPDATE
    TO authenticated
    USING ((SELECT auth.uid()) = user_id OR private.is_admin())
    WITH CHECK ((SELECT auth.uid()) = user_id OR private.is_admin());

-- profile_directory (public safe projection)
CREATE POLICY "profile_directory_select_active"
    ON public.profile_directory FOR SELECT
    TO anon, authenticated
    USING (account_status = 'active');

-- categories (soft-deactivate via is_active = false, no DELETE policy)
CREATE POLICY "categories_select_anon_active"
    ON public.categories FOR SELECT
    TO anon
    USING (is_active = true);

CREATE POLICY "categories_select_authenticated"
    ON public.categories FOR SELECT
    TO authenticated
    USING (is_active = true OR private.is_admin());

CREATE POLICY "categories_insert_admin"
    ON public.categories FOR INSERT
    TO authenticated
    WITH CHECK (private.is_admin());

CREATE POLICY "categories_update_admin"
    ON public.categories FOR UPDATE
    TO authenticated
    USING (private.is_admin())
    WITH CHECK (private.is_admin());

-- products
CREATE POLICY "products_select_anon_public"
    ON public.products FOR SELECT
    TO anon
    USING (availability_status = 'available' AND moderation_status = 'approved');

CREATE POLICY "products_select_authenticated"
    ON public.products FOR SELECT
    TO authenticated
    USING (
        (availability_status = 'available' AND moderation_status = 'approved')
        OR seller_id = (SELECT auth.uid())
        OR private.is_admin()
        OR EXISTS (
            SELECT 1 FROM public.favorites f
            WHERE f.listing_id = products.listing_id AND f.user_id = (SELECT auth.uid())
        )
        OR EXISTS (
            SELECT 1 FROM public.conversations c
            WHERE c.listing_id = products.listing_id
              AND (c.buyer_id = (SELECT auth.uid()) OR c.seller_id = (SELECT auth.uid()))
        )
    );

CREATE POLICY "products_insert_seller"
    ON public.products FOR INSERT
    TO authenticated
    WITH CHECK (
        seller_id = (SELECT auth.uid())
        AND availability_status IN ('draft', 'available')
        AND moderation_status = 'pending'
        AND moderation_note IS NULL
    );

CREATE POLICY "products_update_seller_or_admin"
    ON public.products FOR UPDATE
    TO authenticated
    USING (seller_id = (SELECT auth.uid()) OR private.is_admin())
    WITH CHECK (seller_id = (SELECT auth.uid()) OR private.is_admin());

CREATE POLICY "products_delete_draft_seller"
    ON public.products FOR DELETE
    TO authenticated
    USING (seller_id = (SELECT auth.uid()) AND availability_status = 'draft');

-- listing_measurements
CREATE POLICY "listing_measurements_select_anon"
    ON public.listing_measurements FOR SELECT
    TO anon
    USING (
        EXISTS (
            SELECT 1 FROM public.products p
            WHERE p.listing_id = listing_measurements.listing_id
              AND p.availability_status = 'available'
              AND p.moderation_status = 'approved'
        )
    );

CREATE POLICY "listing_measurements_select_authenticated"
    ON public.listing_measurements FOR SELECT
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM public.products p
            WHERE p.listing_id = listing_measurements.listing_id
              AND (
                  (p.availability_status = 'available' AND p.moderation_status = 'approved')
                  OR p.seller_id = (SELECT auth.uid())
                  OR private.is_admin()
                  OR EXISTS (
                      SELECT 1 FROM public.conversations c
                      WHERE c.listing_id = p.listing_id
                        AND (c.buyer_id = (SELECT auth.uid()) OR c.seller_id = (SELECT auth.uid()))
                  )
              )
        )
    );

CREATE POLICY "listing_measurements_insert_seller"
    ON public.listing_measurements FOR INSERT
    TO authenticated
    WITH CHECK (
        EXISTS (
            SELECT 1 FROM public.products p
            WHERE p.listing_id = listing_measurements.listing_id
              AND p.seller_id = (SELECT auth.uid())
              AND p.availability_status NOT IN ('reserved', 'sold')
        )
    );

CREATE POLICY "listing_measurements_update_seller"
    ON public.listing_measurements FOR UPDATE
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM public.products p
            WHERE p.listing_id = listing_measurements.listing_id
              AND p.seller_id = (SELECT auth.uid())
              AND p.availability_status NOT IN ('reserved', 'sold')
        )
    )
    WITH CHECK (
        EXISTS (
            SELECT 1 FROM public.products p
            WHERE p.listing_id = listing_measurements.listing_id
              AND p.seller_id = (SELECT auth.uid())
              AND p.availability_status NOT IN ('reserved', 'sold')
        )
    );

CREATE POLICY "listing_measurements_delete_seller"
    ON public.listing_measurements FOR DELETE
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM public.products p
            WHERE p.listing_id = listing_measurements.listing_id
              AND p.seller_id = (SELECT auth.uid())
              AND p.availability_status NOT IN ('reserved', 'sold')
        )
    );

-- listing_photos (enforces owner Storage path listings/<uid>/<listing_id>/...)
CREATE POLICY "listing_photos_select_anon"
    ON public.listing_photos FOR SELECT
    TO anon
    USING (
        EXISTS (
            SELECT 1 FROM public.products p
            WHERE p.listing_id = listing_photos.listing_id
              AND p.availability_status = 'available'
              AND p.moderation_status = 'approved'
        )
    );

CREATE POLICY "listing_photos_select_authenticated"
    ON public.listing_photos FOR SELECT
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM public.products p
            WHERE p.listing_id = listing_photos.listing_id
              AND (
                  (p.availability_status = 'available' AND p.moderation_status = 'approved')
                  OR p.seller_id = (SELECT auth.uid())
                  OR private.is_admin()
                  OR EXISTS (
                      SELECT 1 FROM public.favorites f
                      WHERE f.listing_id = p.listing_id AND f.user_id = (SELECT auth.uid())
                  )
                  OR EXISTS (
                      SELECT 1 FROM public.conversations c
                      WHERE c.listing_id = p.listing_id
                        AND (c.buyer_id = (SELECT auth.uid()) OR c.seller_id = (SELECT auth.uid()))
                  )
              )
        )
    );

CREATE POLICY "listing_photos_insert_seller"
    ON public.listing_photos FOR INSERT
    TO authenticated
    WITH CHECK (
        object_path LIKE ('listings/' || (SELECT auth.uid())::text || '/' || listing_id::text || '/%')
        AND EXISTS (
            SELECT 1 FROM public.products p
            WHERE p.listing_id = listing_photos.listing_id
              AND p.seller_id = (SELECT auth.uid())
              AND p.availability_status NOT IN ('reserved', 'sold')
        )
    );

CREATE POLICY "listing_photos_update_seller"
    ON public.listing_photos FOR UPDATE
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM public.products p
            WHERE p.listing_id = listing_photos.listing_id
              AND p.seller_id = (SELECT auth.uid())
              AND p.availability_status NOT IN ('reserved', 'sold')
        )
    )
    WITH CHECK (
        object_path LIKE ('listings/' || (SELECT auth.uid())::text || '/' || listing_id::text || '/%')
        AND EXISTS (
            SELECT 1 FROM public.products p
            WHERE p.listing_id = listing_photos.listing_id
              AND p.seller_id = (SELECT auth.uid())
              AND p.availability_status NOT IN ('reserved', 'sold')
        )
    );

CREATE POLICY "listing_photos_delete_seller"
    ON public.listing_photos FOR DELETE
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM public.products p
            WHERE p.listing_id = listing_photos.listing_id
              AND p.seller_id = (SELECT auth.uid())
              AND p.availability_status NOT IN ('reserved', 'sold')
        )
    );

-- favorites
CREATE POLICY "favorites_select_owner"
    ON public.favorites FOR SELECT
    TO authenticated
    USING ((SELECT auth.uid()) = user_id);

CREATE POLICY "favorites_insert_owner"
    ON public.favorites FOR INSERT
    TO authenticated
    WITH CHECK ((SELECT auth.uid()) = user_id);

CREATE POLICY "favorites_delete_owner"
    ON public.favorites FOR DELETE
    TO authenticated
    USING ((SELECT auth.uid()) = user_id);

-- conversations
CREATE POLICY "conversations_select_participant"
    ON public.conversations FOR SELECT
    TO authenticated
    USING ((SELECT auth.uid()) IN (buyer_id, seller_id));

CREATE POLICY "conversations_insert_buyer"
    ON public.conversations FOR INSERT
    TO authenticated
    WITH CHECK (
        buyer_id = (SELECT auth.uid())
        AND EXISTS (
            SELECT 1 FROM public.products p
            WHERE p.listing_id = conversations.listing_id
              AND p.seller_id = conversations.seller_id
              AND p.seller_id <> (SELECT auth.uid())
              AND p.availability_status = 'available'
              AND p.moderation_status = 'approved'
              AND NOT private.has_active_block((SELECT auth.uid()), p.seller_id)
        )
    );

-- messages (blocks prevent new messages between participants)
CREATE POLICY "messages_select_participant"
    ON public.messages FOR SELECT
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM public.conversations c
            WHERE c.conversation_id = messages.conversation_id
              AND (SELECT auth.uid()) IN (c.buyer_id, c.seller_id)
        )
    );

CREATE POLICY "messages_insert_participant_unblocked"
    ON public.messages FOR INSERT
    TO authenticated
    WITH CHECK (
        sender_id = (SELECT auth.uid())
        AND EXISTS (
            SELECT 1 FROM public.conversations c
            WHERE c.conversation_id = messages.conversation_id
              AND (SELECT auth.uid()) IN (c.buyer_id, c.seller_id)
              AND NOT private.has_active_block(c.buyer_id, c.seller_id)
        )
    );

-- offers
CREATE POLICY "offers_select_participant"
    ON public.offers FOR SELECT
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM public.conversations c
            WHERE c.conversation_id = offers.conversation_id
              AND (SELECT auth.uid()) IN (c.buyer_id, c.seller_id)
        )
    );

CREATE POLICY "offers_insert_participant_available"
    ON public.offers FOR INSERT
    TO authenticated
    WITH CHECK (
        proposed_by = (SELECT auth.uid())
        AND status = 'pending'
        AND EXISTS (
            SELECT 1
            FROM public.conversations c
            JOIN public.products p ON p.listing_id = c.listing_id
            WHERE c.conversation_id = offers.conversation_id
              AND c.listing_id = offers.listing_id
              AND (SELECT auth.uid()) IN (c.buyer_id, c.seller_id)
              AND p.availability_status = 'available'
              AND p.moderation_status = 'approved'
              AND NOT private.has_active_block(c.buyer_id, c.seller_id)
        )
    );

CREATE POLICY "offers_update_participant_status"
    ON public.offers FOR UPDATE
    TO authenticated
    USING (
        status = 'pending'
        AND EXISTS (
            SELECT 1 FROM public.conversations c
            WHERE c.conversation_id = offers.conversation_id
              AND (SELECT auth.uid()) IN (c.buyer_id, c.seller_id)
        )
    )
    WITH CHECK (
        status IN ('rejected', 'cancelled')
        AND EXISTS (
            SELECT 1 FROM public.conversations c
            WHERE c.conversation_id = offers.conversation_id
              AND (SELECT auth.uid()) IN (c.buyer_id, c.seller_id)
        )
    );

-- cod_agreements
CREATE POLICY "cod_agreements_select_participant_or_admin"
    ON public.cod_agreements FOR SELECT
    TO authenticated
    USING ((SELECT auth.uid()) IN (buyer_id, seller_id) OR private.is_admin());

CREATE POLICY "cod_agreements_update_participant"
    ON public.cod_agreements FOR UPDATE
    TO authenticated
    USING ((SELECT auth.uid()) IN (buyer_id, seller_id))
    WITH CHECK ((SELECT auth.uid()) IN (buyer_id, seller_id));

-- blocks
CREATE POLICY "blocks_select_blocker_or_admin"
    ON public.blocks FOR SELECT
    TO authenticated
    USING (blocker_id = (SELECT auth.uid()) OR private.is_admin());

CREATE POLICY "blocks_insert_blocker"
    ON public.blocks FOR INSERT
    TO authenticated
    WITH CHECK (blocker_id = (SELECT auth.uid()) AND blocker_id <> blocked_id);

CREATE POLICY "blocks_delete_blocker"
    ON public.blocks FOR DELETE
    TO authenticated
    USING (blocker_id = (SELECT auth.uid()));

-- reports
CREATE POLICY "reports_select_reporter_or_admin"
    ON public.reports FOR SELECT
    TO authenticated
    USING (reporter_id = (SELECT auth.uid()) OR private.is_admin());

CREATE POLICY "reports_insert_reporter"
    ON public.reports FOR INSERT
    TO authenticated
    WITH CHECK (
        reporter_id = (SELECT auth.uid())
        AND status = 'open'
        AND resolution IS NULL
    );

CREATE POLICY "reports_update_admin"
    ON public.reports FOR UPDATE
    TO authenticated
    USING (private.is_admin())
    WITH CHECK (private.is_admin());

-- deletion_requests
CREATE POLICY "deletion_requests_select_owner_or_admin"
    ON public.deletion_requests FOR SELECT
    TO authenticated
    USING (user_id = (SELECT auth.uid()) OR private.is_admin());

CREATE POLICY "deletion_requests_insert_owner"
    ON public.deletion_requests FOR INSERT
    TO authenticated
    WITH CHECK (
        user_id = (SELECT auth.uid())
        AND status = 'pending'
        AND resolved_at IS NULL
    );

CREATE POLICY "deletion_requests_update_admin"
    ON public.deletion_requests FOR UPDATE
    TO authenticated
    USING (private.is_admin())
    WITH CHECK (private.is_admin());

-- ---------------------------------------------------------------------------
-- 8. Storage Buckets and Owner-Folder Policies (INSERT + SELECT + UPDATE + DELETE)
-- ---------------------------------------------------------------------------

INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES
    ('listing-photos', 'listing-photos', true, 5242880, ARRAY['image/jpeg', 'image/png', 'image/webp']),
    ('avatars', 'avatars', true, 2097152, ARRAY['image/jpeg', 'image/png', 'image/webp'])
ON CONFLICT (id) DO UPDATE SET
    public = EXCLUDED.public,
    file_size_limit = EXCLUDED.file_size_limit,
    allowed_mime_types = EXCLUDED.allowed_mime_types;

CREATE POLICY "listing_photos_bucket_public_select"
    ON storage.objects FOR SELECT
    TO anon, authenticated
    USING (bucket_id = 'listing-photos');

CREATE POLICY "listing_photos_bucket_owner_insert"
    ON storage.objects FOR INSERT
    TO authenticated
    WITH CHECK (
        bucket_id = 'listing-photos'
        AND (storage.foldername(name))[1] = 'listings'
        AND (storage.foldername(name))[2] = (SELECT auth.uid())::text
    );

CREATE POLICY "listing_photos_bucket_owner_update"
    ON storage.objects FOR UPDATE
    TO authenticated
    USING (
        bucket_id = 'listing-photos'
        AND (storage.foldername(name))[1] = 'listings'
        AND (storage.foldername(name))[2] = (SELECT auth.uid())::text
    )
    WITH CHECK (
        bucket_id = 'listing-photos'
        AND (storage.foldername(name))[1] = 'listings'
        AND (storage.foldername(name))[2] = (SELECT auth.uid())::text
    );

CREATE POLICY "listing_photos_bucket_owner_delete"
    ON storage.objects FOR DELETE
    TO authenticated
    USING (
        bucket_id = 'listing-photos'
        AND (storage.foldername(name))[1] = 'listings'
        AND (storage.foldername(name))[2] = (SELECT auth.uid())::text
    );

CREATE POLICY "avatars_bucket_public_select"
    ON storage.objects FOR SELECT
    TO anon, authenticated
    USING (bucket_id = 'avatars');

CREATE POLICY "avatars_bucket_owner_insert"
    ON storage.objects FOR INSERT
    TO authenticated
    WITH CHECK (
        bucket_id = 'avatars'
        AND (storage.foldername(name))[1] = 'profiles'
        AND (storage.foldername(name))[2] = (SELECT auth.uid())::text
    );

CREATE POLICY "avatars_bucket_owner_update"
    ON storage.objects FOR UPDATE
    TO authenticated
    USING (
        bucket_id = 'avatars'
        AND (storage.foldername(name))[1] = 'profiles'
        AND (storage.foldername(name))[2] = (SELECT auth.uid())::text
    )
    WITH CHECK (
        bucket_id = 'avatars'
        AND (storage.foldername(name))[1] = 'profiles'
        AND (storage.foldername(name))[2] = (SELECT auth.uid())::text
    );

CREATE POLICY "avatars_bucket_owner_delete"
    ON storage.objects FOR DELETE
    TO authenticated
    USING (
        bucket_id = 'avatars'
        AND (storage.foldername(name))[1] = 'profiles'
        AND (storage.foldername(name))[2] = (SELECT auth.uid())::text
    );
