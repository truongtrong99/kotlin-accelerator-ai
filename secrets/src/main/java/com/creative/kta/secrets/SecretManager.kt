package com.creative.kta.secrets

interface SecretManager {

    fun getStaticSecret(key: StaticSecretKey): String
}
