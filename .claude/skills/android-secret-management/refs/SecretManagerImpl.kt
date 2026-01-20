package com.example.app.secret

/**
 * Implementation of SecretManager using NDK native library.
 */
class SecretManagerImpl(
    private val nativeProvider: NativeSecretProvider = NativeSecretBridge
) : SecretManager {

    override fun getStaticSecret(key: StaticSecretKey): String = when (key) {
        StaticSecretKey.API_KEY -> nativeProvider.getApiKey()
        StaticSecretKey.API_SECRET -> nativeProvider.getApiSecret()
    }
}
