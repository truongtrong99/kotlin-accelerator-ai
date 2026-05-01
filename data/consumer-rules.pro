# Consumer rules for :data module
# Keep repository interfaces and service interfaces
-keep class com.creative.kta.data.repo.** { *; }
-keep class com.creative.kta.data.service.** { *; }
-keep class com.creative.kta.data.local.** { *; }
-keep class com.creative.kta.data.supabase.** { *; }

# Koin DI - Keep module functions
-keep class com.creative.kta.data.di.** { *; }
-keepclassmembers class com.creative.kta.data.di.DataModuleKt {
    public <methods>;
}

# Keep serializable data classes
-keepattributes *Annotation*
-keep class * implements kotlinx.serialization.KSerializer { *; }
