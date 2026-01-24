# Consumer rules for :core module
# Keep dispatchers and use case interfaces accessible
-keep class com.creative.aiquiz.core.dispatchers.** { *; }
-keep class com.creative.aiquiz.core.usecase.** { *; }
-keep class com.creative.aiquiz.core.util.** { *; }

# Koin DI - Keep module functions
-keep class com.creative.aiquiz.core.di.** { *; }
-keepclassmembers class com.creative.aiquiz.core.di.CoreModuleKt {
    public <methods>;
}
