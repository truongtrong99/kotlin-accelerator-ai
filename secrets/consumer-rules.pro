# Consumer rules for secrets module
# Keep JNI methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep NativeSecretBridge class for JNI
-keep class com.creative.aiquiz.secrets.NativeSecretBridge { *; }
