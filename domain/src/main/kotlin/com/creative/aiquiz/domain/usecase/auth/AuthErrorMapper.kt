package com.creative.aiquiz.domain.usecase.auth

fun mapAuthError(e: Throwable): String {
    val message = e.message.orEmpty().lowercase()
    return when {
        "invalid" in message && ("credentials" in message || "password" in message || "login" in message) ->
            "Invalid email or password"
        "email" in message && ("already" in message || "registered" in message || "exists" in message) ->
            "Email already registered"
        "not confirmed" in message || "email_not_confirmed" in message ->
            "Please verify your email first"
        "otp" in message && ("expired" in message || "invalid" in message) ->
            "Invalid or expired code. Try again"
        "token" in message && ("expired" in message || "invalid" in message || "not found" in message) ->
            "Invalid or expired code. Try again"
        "rate" in message || "too many" in message ->
            "Too many attempts. Try again later"
        "network" in message || "timeout" in message || "connect" in message ->
            "Network error. Check connection"
        else -> "Something went wrong. Try again"
    }
}
