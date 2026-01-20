package com.creative.aiquiz.secrets

/**
 * Implementation of SecretManager using NDK native library.
 */
class SecretManagerImpl(
    private val nativeProvider: NativeSecretProvider = NativeSecretBridge
) : SecretManager {

    override fun getStaticSecret(key: StaticSecretKey): String = when (key) {
        StaticSecretKey.GOOGLE_OAUTH_CLIENT_ID -> nativeProvider.getGoogleClientId()
        StaticSecretKey.SUPABASE_URL -> nativeProvider.getSupabaseUrl()
        StaticSecretKey.SUPABASE_ANON_KEY -> nativeProvider.getSupabaseKey()
    }
}
