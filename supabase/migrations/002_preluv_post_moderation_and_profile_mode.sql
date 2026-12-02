-- PreLuv PAM - Migration 002: Post-Moderation Catalog Visibility & Profile Mode Preference
-- Enables immediate catalog visibility for seller-published listings (post-moderation)
-- while keeping admin reject/hide controls intact, and adds profiles.preferred_mode.

-- ---------------------------------------------------------------------------
-- 1. Profile Preferred Mode (buyer | seller | both)
-- ---------------------------------------------------------------------------

ALTER TABLE public.profiles
    ADD COLUMN IF NOT EXISTS preferred_mode text NOT NULL DEFAULT 'both';

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'profiles_preferred_mode_check'
          AND conrelid = 'public.profiles'::regclass
    ) THEN
        ALTER TABLE public.profiles
            ADD CONSTRAINT profiles_preferred_mode_check
            CHECK (preferred_mode IN ('buyer', 'seller', 'both'));
    END IF;
END $$;

CREATE OR REPLACE FUNCTION private.handle_new_user()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
    v_display_name text;
    v_preferred_mode text;
BEGIN
    v_display_name := COALESCE(
        NULLIF(trim(NEW.raw_user_meta_data ->> 'display_name'), ''),
        NULLIF(trim(NEW.raw_user_meta_data ->> 'full_name'), ''),
        NULLIF(split_part(COALESCE(NEW.email, ''), '@', 1), ''),
        'Pengguna PreLuv'
    );

    v_preferred_mode := COALESCE(
        NULLIF(lower(trim(NEW.raw_user_meta_data ->> 'preferred_mode')), ''),
        'both'
    );
    IF v_preferred_mode NOT IN ('buyer', 'seller', 'both') THEN
        v_preferred_mode := 'both';
    END IF;

    INSERT INTO public.profiles (user_id, display_name, email_verified_at, preferred_mode)
    VALUES (NEW.id, v_display_name, NEW.email_confirmed_at, v_preferred_mode)
    ON CONFLICT (user_id) DO NOTHING;

    RETURN NEW;
END;
$$;

-- ---------------------------------------------------------------------------
-- 2. Post-Moderation Triggers & RLS for public.products
-- ---------------------------------------------------------------------------

CREATE OR REPLACE FUNCTION private.prepare_product_insert()
RETURNS trigger
LANGUAGE plpgsql
SET search_path = public
AS $$
BEGIN
    IF NEW.availability_status = 'available' THEN
        IF NEW.moderation_status = 'pending' AND NEW.moderation_note IS NULL THEN
            NEW.moderation_status := 'approved';
        END IF;
        IF NEW.published_at IS NULL THEN
            NEW.published_at := now();
        END IF;
    END IF;

    NEW.updated_at := now();
    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_products_prepare_insert ON public.products;
CREATE TRIGGER trg_products_prepare_insert
    BEFORE INSERT ON public.products
    FOR EACH ROW EXECUTE FUNCTION private.prepare_product_insert();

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

        -- Auto-approve fresh drafts transitioning to available (post-moderation)
        IF OLD.availability_status = 'draft'
           AND NEW.availability_status = 'available'
           AND OLD.moderation_status IN ('pending', 'approved')
           AND NEW.moderation_status IN ('pending', 'approved')
           AND NEW.moderation_note IS NULL THEN
            NEW.moderation_status := 'approved';
        END IF;

        IF (NEW.moderation_status IS DISTINCT FROM OLD.moderation_status)
           OR (NEW.moderation_note IS DISTINCT FROM OLD.moderation_note) THEN
            -- Allow only:
            -- (a) fresh draft publish transitioning from pending -> approved
            -- (b) seller resubmitting a rejected listing back to pending for admin re-review
            IF NOT (
                (OLD.availability_status = 'draft'
                    AND NEW.availability_status = 'available'
                    AND OLD.moderation_status = 'pending'
                    AND NEW.moderation_status = 'approved'
                    AND NEW.moderation_note IS NULL)
                OR
                (OLD.moderation_status = 'rejected'
                    AND NEW.moderation_status = 'pending'
                    AND NEW.moderation_note IS NULL)
            ) THEN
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

DROP POLICY IF EXISTS "products_insert_seller" ON public.products;
CREATE POLICY "products_insert_seller"
    ON public.products FOR INSERT
    TO authenticated
    WITH CHECK (
        seller_id = (SELECT auth.uid())
        AND availability_status IN ('draft', 'available')
        AND (
            (availability_status = 'draft' AND moderation_status IN ('pending', 'approved'))
            OR (availability_status = 'available' AND moderation_status IN ('pending', 'approved'))
        )
        AND moderation_note IS NULL
    );

-- Backfill any seller-published listings waiting in initial pending state without admin rejection note
UPDATE public.products
SET moderation_status = 'approved',
    published_at = COALESCE(published_at, created_at, now()),
    updated_at = now()
WHERE availability_status = 'available'
  AND moderation_status = 'pending'
  AND moderation_note IS NULL;
