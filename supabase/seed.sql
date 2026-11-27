-- PreLuv PAM - Idempotent Seed Script
-- Clothing-only active categories (PRD.md Non-Goal 1: no shoes, hats, bags, or accessories).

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

-- Admin promotion helper (run manually in Supabase SQL Editor after target user registers):
-- UPDATE public.profiles SET role = 'admin' WHERE user_id = '<USER_UUID_HERE>';
