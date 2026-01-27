/**
 * Shared JaCoCo Configuration
 *
 * Single source of truth for JaCoCo version and exclusion patterns.
 * Import in both jacoco-convention.gradle.kts and jacoco-aggregation.gradle.kts
 */

extra["jacocoVersion"] = "0.8.12"

extra["jacocoExclusions"] = listOf(
    // Android generated
    "**/R.class",
    "**/R$*.class",
    "**/BuildConfig.*",
    "**/Manifest*.*",
    "**/*BuildConfig*.*",
    "android/**/*.*",

    // Test classes
    "**/*Test*.*",

    // DI (Dagger/Hilt/Koin)
    "**/di/**",
    "**/*Module*.*",
    "**/*_Factory*.*",
    "**/*\$ViewInjector*.*",
    "**/*\$ViewBinder*.*",
    "**/*_MembersInjector.class",
    "**/Dagger*Component*.*",
    "**/*Module_*Factory.class",
    "**/di/module/*",
    "**/*Dagger*.*",
    "**/*Hilt*.*",
    "**/hilt_aggregated_deps/*",
    "**/*_HiltModules*",
    "**/*_Impl*.*",

    // Lambda classes
    "**/Lambda$*.class",
    "**/Lambda.class",
    "**/*Lambda.class",
    "**/*Lambda*.class",

    // Kotlin-generated (synthetic methods)
    "**/*\$DefaultImpls*.*",
    "**/*\$Companion*.*",
    "**/*\$WhenMappings*.*",
    "**/*\$Creator*.*",
    "**/*\$inlined$*.*",
    "**/*\$sam$*.*",

    // Kotlin coroutines (suspend function state machines)
    "**/*\$suspendImpl*.*",
    "**/*\$\$inlined*.*",
    "**/continuation/**",

    // Compose UI layer excluded - 100% Compose UI per architecture
    "**/ui/**",
    "**/*Screen*.*",
    "**/*Route*.*",
    "**/*Preview*.*",
    "**/component/**",
    "**/theme/**",
    "**/popup/**",
    "**/dialog/**",
    "**/screen/**",
    "**/*Activity*.*",
    "**/*Fragment*.*",
    "**/*App*.*",

    // Jetpack Compose generated
    "**/*ComposableSingletons*.*",
    "**/ComposableLambda*.*",
    "**/*\$Composable*.*",
    "**/*Kt\$*.*",
    "**/*\$stableprop*.*",
    "**/*\$lambda*.*",

    // Interfaces, abstract base classes, simple delegators
    "**/usecase/UseCase.*",
    "**/usecase/FlowUseCase.*",
    "**/dispatchers/QzDispatchers.*",
    "**/dispatchers/QzDispatchersImpl.*",
    "**/navigation/FeatureNavigationRegistrar.*",
    "**/navigation/FeatureNavigationCallbacks.*",
    "**/navigation/FeatureNavigationProvider.*",
    "**/di/FeatureModuleInitializer.*",
    "**/*NavigationProvider.*"
)
