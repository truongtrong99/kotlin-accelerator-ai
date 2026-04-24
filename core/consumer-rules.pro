# Consumer rules for :core module

# Keep dispatchers and use case interfaces
-keep class com.creative.aiquiz.core.dispatchers.** { *; }
-keep class com.creative.aiquiz.core.usecase.** { *; }
-keep class com.creative.aiquiz.core.util.** { *; }

# Koin DI - Keep module functions
-keep class com.creative.aiquiz.core.di.** { *; }

# Navigation route data objects (kotlinx.serialization)
-keep class com.creative.aiquiz.core.navigation.** { *; }
