# ========== Crash Reporting ==========
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ========== Kotlin Serialization ==========
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep ALL project @Serializable classes and generated serializers
-keep,includedescriptorclasses class com.creative.aiquiz.**$$serializer { *; }
-keepclassmembers class com.creative.aiquiz.** {
    *** Companion;
}
-keepclasseswithmembers class com.creative.aiquiz.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# ========== Ktor ==========
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**

# SLF4J (Ktor logging dependency)
-dontwarn org.slf4j.**

# ========== Supabase ==========
-keep class io.github.jan.supabase.** { *; }
-dontwarn io.github.jan.supabase.**

# ========== Koin ==========
-keep class org.koin.** { *; }
-dontwarn org.koin.**

# ========== DRE-KT ==========
-keep class dev.drekt.** { *; }
-dontwarn dev.drekt.**

# ========== Credentials API ==========
-if class androidx.credentials.CredentialManager
-keep class androidx.credentials.playservices.** { *; }

# ========== Feature Module Discovery (Class.forName reflection) ==========
-keep class com.creative.aiquiz.feature.game.di.GameFeatureInitializer { *; }
-keep class com.creative.aiquiz.feature.menu.di.MenuFeatureInitializer { *; }
-keep class com.creative.aiquiz.feature.paywall.di.PaywallFeatureInitializer { *; }
-keep class com.creative.aiquiz.feature.game.navigation.GameNavigationProvider { *; }
-keep class com.creative.aiquiz.feature.menu.navigation.MenuNavigationProvider { *; }
-keep class com.creative.aiquiz.feature.paywall.navigation.PaywallNavigationProvider { *; }

# ========== Multiplatform Settings ==========
-dontwarn com.russhwolf.settings.**
