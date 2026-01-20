package com.example.app.secret

/**
 * JNI bridge to native library for retrieving obfuscated secrets.
 */
object NativeSecretBridge : NativeSecretProvider {
    init {
        System.loadLibrary("app-secrets")  // Must match CMakeLists project name
    }

    external override fun getApiKey(): String
    external override fun getApiSecret(): String
}
