package com.example.core.licensing

/**
 * Supabase Backend Architecture & Edge Function Security Configuration for Shift Negar (شیفت‌نگار).
 *
 * Connected Project:
 * - Project Name: shiftneghar
 * - Project ID: vbusaborijfjpzmybhrv
 * - Base URL: https://vbusaborijfjpzmybhrv.supabase.co
 * - REST API: https://vbusaborijfjpzmybhrv.supabase.co/rest/v1/
 *
 * Security Principles:
 * - NEVER place service_role key inside APK.
 * - Anonymous Auth session JWT token is used for authenticating Edge Function calls.
 * - All sensitive trial creation, timestamp setting, and purchase verification logic is executed
 *   exclusively on server-side Edge Functions with service_role context.
 * - Row Level Security (RLS) enforces strict per-user data isolation (`auth.uid() = user_id`).
 *
 * Database Schema (PostgreSQL / Supabase):
 * ```sql
 * CREATE TABLE public.trial_records (
 *     id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
 *     user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
 *     installation_id TEXT NOT NULL,
 *     trial_started_at TIMESTAMPTZ,
 *     trial_expires_at TIMESTAMPTZ,
 *     last_server_check_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
 *     purchase_status TEXT NOT NULL DEFAULT 'TRIAL_PENDING_SYNC', -- 'TRIAL_PENDING_SYNC', 'TRIAL', 'EXPIRED', 'PRO'
 *     purchase_store TEXT,                                        -- 'CAFE_BAZAAR', 'MYKET'
 *     purchase_token TEXT,
 *     app_version TEXT,
 *     created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
 *     updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
 *     CONSTRAINT unique_user_trial UNIQUE (user_id)
 * );
 *
 * -- Enable Row Level Security (RLS)
 * ALTER TABLE public.trial_records ENABLE ROW LEVEL SECURITY;

 * -- 1. Secure SELECT Policy: Authenticated users can ONLY SELECT their own record
 * CREATE POLICY "Users can only read their own trial record"
 * ON public.trial_records FOR SELECT
 * TO authenticated
 * USING (auth.uid() = user_id);

 * -- 2. Direct INSERT, UPDATE, DELETE permissions are DENIED for client roles.
 * -- Mutations MUST be executed via Edge Functions with server-side validation.
 * ```
 */
object SupabaseBackendConfig {

    /** Project ID */
    const val PROJECT_ID = "vbusaborijfjpzmybhrv"

    /** Base Supabase Project URL */
    const val SUPABASE_PROJECT_URL = "https://vbusaborijfjpzmybhrv.supabase.co"

    /** REST Data API Base URL */
    const val SUPABASE_REST_URL = "https://vbusaborijfjpzmybhrv.supabase.co/rest/v1/"

    /** Auth Endpoint */
    const val ENDPOINT_ANON_SIGNUP = "$SUPABASE_PROJECT_URL/auth/v1/signup"

    /**
     * Edge Function Endpoints:
     */
    const val ENDPOINT_REGISTER_TRIAL = "$SUPABASE_PROJECT_URL/functions/v1/register_trial"
    const val ENDPOINT_GET_LICENSE_STATUS = "$SUPABASE_PROJECT_URL/functions/v1/get_license_status"
    const val ENDPOINT_VERIFY_PURCHASE = "$SUPABASE_PROJECT_URL/functions/v1/verify_purchase"
}
