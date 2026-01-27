-- ============================================================================
-- AI Quiz - Supabase Database Setup Script
-- ============================================================================
-- Version: 1.0.0
-- Date: 2026-01-27
-- Description: Idempotent script to setup complete database schema for AI Quiz
-- Usage: Run in Supabase SQL Editor or copy sections as needed
--
-- This script creates:
--   - 2 Tables: users, settings
--   - 2 Functions: handle_new_user, update_updated_at_column
--   - 3 Triggers: auth sync, timestamp updates
--   - 5 RLS Policies: user data isolation
--   - 1 Materialized View: leaderboard (top 1000)
--   - 1 Cron Job: daily leaderboard refresh
-- ============================================================================

-- ============================================================================
-- SECTION 1: EXTENSIONS
-- ============================================================================

-- Enable UUID generation (usually pre-installed on Supabase)
CREATE EXTENSION IF NOT EXISTS "uuid-ossp" WITH SCHEMA extensions;

-- ============================================================================
-- SECTION 2: TABLES
-- ============================================================================

-- Users table: Stores user profile data linked to auth.users
CREATE TABLE IF NOT EXISTS public.users (
    id UUID PRIMARY KEY DEFAULT extensions.uuid_generate_v4(),
    auth_uuid UUID NOT NULL UNIQUE REFERENCES auth.users(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    avatar_url TEXT,
    level BIGINT NOT NULL DEFAULT 1,
    current_exp BIGINT NOT NULL DEFAULT 0,
    total_games_played BIGINT NOT NULL DEFAULT 0,
    total_question_count BIGINT NOT NULL DEFAULT 0,
    total_money_won BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Add comment for documentation
COMMENT ON TABLE public.users IS 'User profiles linked to auth.users via auth_uuid';

-- Settings table: Stores user preferences as JSON
CREATE TABLE IF NOT EXISTS public.settings (
    id UUID PRIMARY KEY DEFAULT extensions.uuid_generate_v4(),
    user_id UUID NOT NULL UNIQUE REFERENCES public.users(id) ON DELETE CASCADE,
    settings_json JSONB NOT NULL DEFAULT '{}'::jsonb,
    last_sync_timestamp TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

COMMENT ON TABLE public.settings IS 'User settings stored as JSONB, one row per user';

-- ============================================================================
-- SECTION 3: FUNCTIONS
-- ============================================================================

-- Function: Auto-update updated_at column on any row update
-- Security: DEFINER + search_path prevents injection attacks
CREATE OR REPLACE FUNCTION public.update_updated_at_column()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = 'public'
AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$;

COMMENT ON FUNCTION public.update_updated_at_column() IS 'Trigger function to auto-update updated_at timestamp';

-- Function: Handle new user signup (creates public.users record from auth.users)
-- Called by trigger on auth.users INSERT
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = 'public'
AS $$
BEGIN
    INSERT INTO public.users (auth_uuid, name, avatar_url)
    VALUES (
        NEW.id,
        -- Fallback chain: full_name → name → email prefix
        COALESCE(
            NEW.raw_user_meta_data->>'full_name',
            NEW.raw_user_meta_data->>'name',
            split_part(NEW.email, '@', 1)
        ),
        -- Fallback chain: avatar_url → picture → generated avatar
        COALESCE(
            NEW.raw_user_meta_data->>'avatar_url',
            NEW.raw_user_meta_data->>'picture',
            'https://api.dicebear.com/7.x/avataaars/svg?seed=' || NEW.id::text
        )
    );
    RETURN NEW;
END;
$$;

COMMENT ON FUNCTION public.handle_new_user() IS 'Creates public.users profile when auth.users signup occurs';

-- Function: Refresh leaderboard materialized view
-- Can be called manually or via pg_cron
CREATE OR REPLACE FUNCTION public.refresh_leaderboard()
RETURNS void
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = 'public'
AS $$
BEGIN
    REFRESH MATERIALIZED VIEW CONCURRENTLY public.leaderboard;
END;
$$;

COMMENT ON FUNCTION public.refresh_leaderboard() IS 'Refreshes leaderboard materialized view concurrently';

-- ============================================================================
-- SECTION 4: TRIGGERS
-- ============================================================================

-- Trigger: Auto-update users.updated_at on row update
DROP TRIGGER IF EXISTS update_users_updated_at ON public.users;
CREATE TRIGGER update_users_updated_at
    BEFORE UPDATE ON public.users
    FOR EACH ROW
    EXECUTE FUNCTION public.update_updated_at_column();

-- Trigger: Auto-update settings.updated_at on row update
DROP TRIGGER IF EXISTS update_settings_updated_at ON public.settings;
CREATE TRIGGER update_settings_updated_at
    BEFORE UPDATE ON public.settings
    FOR EACH ROW
    EXECUTE FUNCTION public.update_updated_at_column();

-- Trigger: Create public.users profile when auth.users signup occurs
DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
CREATE TRIGGER on_auth_user_created
    AFTER INSERT ON auth.users
    FOR EACH ROW
    EXECUTE FUNCTION public.handle_new_user();

-- ============================================================================
-- SECTION 5: ROW LEVEL SECURITY (RLS)
-- ============================================================================

-- Enable RLS on all tables
ALTER TABLE public.users ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.settings ENABLE ROW LEVEL SECURITY;

-- ----------------------------------------
-- Users table policies
-- ----------------------------------------

-- SELECT: Users can only view their own profile
DROP POLICY IF EXISTS "Users can view their own profile" ON public.users;
CREATE POLICY "Users can view their own profile"
    ON public.users FOR SELECT
    USING (auth_uuid = (SELECT auth.uid()));

-- INSERT: Users can only insert their own profile (triggered by auth)
DROP POLICY IF EXISTS "Users can insert their own profile" ON public.users;
CREATE POLICY "Users can insert their own profile"
    ON public.users FOR INSERT
    WITH CHECK (auth_uuid = (SELECT auth.uid()));

-- UPDATE: Users can only update their own profile
DROP POLICY IF EXISTS "Users can update their own profile" ON public.users;
CREATE POLICY "Users can update their own profile"
    ON public.users FOR UPDATE
    USING (auth_uuid = (SELECT auth.uid()))
    WITH CHECK (auth_uuid = (SELECT auth.uid()));

-- DELETE: Users can only delete their own profile
DROP POLICY IF EXISTS "Users can delete their own profile" ON public.users;
CREATE POLICY "Users can delete their own profile"
    ON public.users FOR DELETE
    USING (auth_uuid = (SELECT auth.uid()));

-- ----------------------------------------
-- Settings table policies
-- ----------------------------------------

-- ALL: Users can only access settings for their own user record
DROP POLICY IF EXISTS "settings_own_data" ON public.settings;
CREATE POLICY "settings_own_data"
    ON public.settings FOR ALL
    USING (user_id IN (
        SELECT id FROM public.users WHERE auth_uuid = (SELECT auth.uid())
    ))
    WITH CHECK (user_id IN (
        SELECT id FROM public.users WHERE auth_uuid = (SELECT auth.uid())
    ));

-- ============================================================================
-- SECTION 6: MATERIALIZED VIEW (Leaderboard)
-- ============================================================================

-- Drop existing view if it exists (mat views don't support IF NOT EXISTS)
DROP MATERIALIZED VIEW IF EXISTS public.leaderboard;

-- Create leaderboard: Top 1000 users by money won
CREATE MATERIALIZED VIEW public.leaderboard AS
SELECT
    ROW_NUMBER() OVER (ORDER BY total_money_won DESC, level DESC, id) AS rank,
    id,
    name,
    avatar_url,
    level,
    total_money_won,
    total_games_played
FROM public.users
WHERE total_money_won > 0
ORDER BY total_money_won DESC, level DESC, id
LIMIT 1000;

COMMENT ON MATERIALIZED VIEW public.leaderboard IS 'Top 1000 users by total_money_won, refreshed daily';

-- Create indexes for fast lookups
CREATE UNIQUE INDEX IF NOT EXISTS leaderboard_rank_idx ON public.leaderboard (rank);
CREATE INDEX IF NOT EXISTS leaderboard_id_idx ON public.leaderboard (id);

-- ============================================================================
-- SECTION 7: GRANTS & PERMISSIONS (Security Fix)
-- ============================================================================

-- Revoke anonymous access to leaderboard (security fix for materialized_view_in_api)
REVOKE SELECT ON public.leaderboard FROM anon;

-- Grant authenticated users read access to leaderboard
GRANT SELECT ON public.leaderboard TO authenticated;

-- Grant service_role full access for refresh operations
GRANT ALL ON public.leaderboard TO service_role;

-- ============================================================================
-- SECTION 8: CRON JOB (Daily Leaderboard Refresh)
-- ============================================================================

-- Enable pg_cron extension (requires Supabase Pro plan or self-hosted)
-- Note: This may fail on free tier - that's okay, manual refresh still works
DO $$
BEGIN
    -- Try to enable pg_cron
    CREATE EXTENSION IF NOT EXISTS pg_cron WITH SCHEMA extensions;

    -- Unschedule existing job if it exists
    PERFORM cron.unschedule('refresh-leaderboard-daily')
    WHERE EXISTS (SELECT 1 FROM cron.job WHERE jobname = 'refresh-leaderboard-daily');

    -- Schedule daily refresh at midnight UTC
    PERFORM cron.schedule(
        'refresh-leaderboard-daily',
        '0 0 * * *',
        'SELECT public.refresh_leaderboard()'
    );

    RAISE NOTICE 'pg_cron job scheduled: refresh-leaderboard-daily at midnight UTC';
EXCEPTION
    WHEN OTHERS THEN
        RAISE NOTICE 'pg_cron not available (free tier?). Leaderboard must be refreshed manually via: SELECT public.refresh_leaderboard()';
END;
$$;

-- ============================================================================
-- VERIFICATION QUERIES (Optional - Run to verify setup)
-- ============================================================================

-- Uncomment to verify:
-- SELECT * FROM pg_tables WHERE schemaname = 'public';
-- SELECT * FROM pg_policies WHERE schemaname = 'public';
-- SELECT * FROM pg_matviews WHERE schemaname = 'public';
-- SELECT proname, prosecdef FROM pg_proc WHERE pronamespace = 'public'::regnamespace;

-- ============================================================================
-- END OF SETUP SCRIPT
-- ============================================================================
