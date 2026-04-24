# Consumer rules for :domain module

# Keep use cases and managers (Koin creates via reflection)
-keep class com.creative.aiquiz.domain.usecase.** { *; }
-keep class com.creative.aiquiz.domain.manager.** { *; }

# Koin DI - Keep module functions
-keep class com.creative.aiquiz.domain.di.** { *; }
