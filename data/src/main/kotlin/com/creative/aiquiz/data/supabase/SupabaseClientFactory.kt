package com.creative.aiquiz.data.supabase

import com.creative.aiquiz.secrets.SecretManager
import com.creative.aiquiz.secrets.StaticSecretKey
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClientFactory {

    fun create(secretManager: SecretManager): SupabaseClient {
        val supabaseUrl = secretManager.getStaticSecret(StaticSecretKey.SUPABASE_URL)
        val supabaseKey = secretManager.getStaticSecret(StaticSecretKey.SUPABASE_ANON_KEY)
        return createSupabaseClient(
            supabaseUrl = supabaseUrl,
            supabaseKey = supabaseKey
        ) {
            install(Auth)
            install(Postgrest)
        }
    }
}
