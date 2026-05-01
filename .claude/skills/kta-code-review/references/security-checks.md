# Security Checks

## Hardcoded Credentials (Critical)

Patterns to flag:
```kotlin
// BAD: Hardcoded secrets
val API_KEY = "sk-xxx"
val password = "mysecret"
val token = "eyJ..."
private const val SECRET = "..."

// GOOD: External config
val apiKey = BuildConfig.API_KEY
val token = keystore.getToken()
```

Detection: String literals matching patterns `api_key|secret|password|token|credential|auth` (case insensitive).

## Insecure Storage (Critical)

Flag SharedPreferences for sensitive data:
```kotlin
// BAD: Sensitive in SharedPrefs
prefs.putString("auth_token", token)
prefs.putString("user_password", pwd)

// GOOD: Use Android Keystore
val encryptedPrefs = EncryptedSharedPreferences.create(...)
keyStore.setEntry("key", secretKey, protection)
```

## Missing Input Validation (Major)

Unsanitized user input in:
```kotlin
// BAD: SQL injection vector
db.rawQuery("SELECT * FROM users WHERE name = '$userInput'")

// BAD: Path traversal
File(baseDir, userInput).readText()

// GOOD: Parameterized
db.query("users", null, "name = ?", arrayOf(userInput))
```

## Insecure Communication (Major)

```kotlin
// BAD: HTTP endpoints
"http://api.example.com"
retrofit.baseUrl("http://...")

// BAD: Disabled cert validation
.hostnameVerifier { _, _ -> true }
trustAllCerts()

// GOOD: HTTPS only
"https://api.example.com"
```

## Debug Flags (Major)

```kotlin
// BAD: Debug in production
android:debuggable="true"
Log.d(TAG, "Token: $authToken")

// GOOD: Build-variant controlled
if (BuildConfig.DEBUG) { Log.d(...) }
```

## Weak Cryptography (Major)

```kotlin
// BAD: Weak algorithms
MessageDigest.getInstance("MD5")
MessageDigest.getInstance("SHA1")
Cipher.getInstance("AES/ECB/...")

// GOOD: Strong algorithms
MessageDigest.getInstance("SHA-256")
Cipher.getInstance("AES/GCM/NoPadding")
```

## Logging Sensitive Data (Minor)

```kotlin
// BAD: Leaking PII/credentials
Log.d(TAG, "User: $email, Token: $token")
Timber.d("Password: $password")

// GOOD: Redacted logging
Log.d(TAG, "User authenticated: ${user.id}")
```
