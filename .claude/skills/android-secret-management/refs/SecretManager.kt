package com.example.app.secret

interface SecretManager {
    fun getStaticSecret(key: StaticSecretKey): String
}
