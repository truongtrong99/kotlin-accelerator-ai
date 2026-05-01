# Consumer rules for :core module

# Keep dispatchers and use case interfaces
-keep class com.creative.kta.core.dispatchers.** { *; }
-keep class com.creative.kta.core.usecase.** { *; }
-keep class com.creative.kta.core.util.** { *; }

# Koin DI - Keep module functions
-keep class com.creative.kta.core.di.** { *; }

# Navigation route data objects (kotlinx.serialization)
-keep class com.creative.kta.core.navigation.** { *; }
