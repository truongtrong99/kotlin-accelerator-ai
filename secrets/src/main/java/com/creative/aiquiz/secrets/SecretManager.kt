package com.creative.aiquiz.secrets

interface SecretManager {

    fun getStaticSecret(key: StaticSecretKey): String
}
