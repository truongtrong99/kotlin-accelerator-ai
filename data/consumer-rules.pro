# Consumer rules for :data module
# Keep repository interfaces and service interfaces
-keep class com.creative.aiquiz.data.repo.** { *; }
-keep class com.creative.aiquiz.data.service.** { *; }
-keep class com.creative.aiquiz.data.local.** { *; }
-keep class com.creative.aiquiz.data.supabase.** { *; }

# Koin DI - Keep module functions
-keep class com.creative.aiquiz.data.di.** { *; }
-keepclassmembers class com.creative.aiquiz.data.di.DataModuleKt {
    public <methods>;
}

# Keep serializable data classes
-keepattributes *Annotation*
-keep class * implements kotlinx.serialization.KSerializer { *; }
