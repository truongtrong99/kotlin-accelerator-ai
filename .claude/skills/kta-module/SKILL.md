---
name: kta-module
description: Bootstrap a new Android dynamic feature module — Gradle module skeleton, build.gradle.kts, AndroidManifest.xml, base package structure. Stops short of app-level wiring; pair with `feature-wiring` to register the module into FeatureRegistry, FeatureNavigationRegistry, and Routes.kt. Use for new feature modules, modularization, feature flags, install-time / on-demand / conditional delivery setup.
---

# Android DFM Bootstrap

Create the Gradle skeleton for a new Android dynamic feature module. Wiring (DI/Nav registration in `:app`) is the responsibility of the `feature-wiring` skill — this skill stops at file scaffolding.

## When to Use

- Adding new feature modules to modularized Android apps
- Creating install-time, on-demand, or conditional delivery features
- Setting up the empty module ready for screens (via `compose-screen-scaffolder` or `design-doc-to-screen-importer`)

## Quick Reference

Module structure produced:
```
feature/{name}/
├── build.gradle.kts           # Plugin: android.dynamic.feature
├── src/main/
│   ├── AndroidManifest.xml    # dist:module delivery config
│   ├── kotlin/.../{name}/
│   │   ├── di/{Name}FeatureModule.kt
│   │   ├── navigation/{Name}NavigationProvider.kt
│   │   └── screen/{Name}Route.kt
│   └── res/values/strings.xml # title_{name} required
```

## Bootstrap Steps (this skill's scope)

1. **Read structure template**: `references/dfm-structure.md`
2. **Create module files**: Build script, manifest, DI module shell, navigation provider shell, route stub
3. **Register in app build**: Update `app/build.gradle.kts` `dynamicFeatures` set
4. **Register in settings**: Add `include(":feature:{name}")` to `settings.gradle.kts`

## Out of Scope (handled by `feature-wiring`)

- Adding initializer to `FeatureRegistry.KNOWN_FEATURE_INITIALIZERS`
- Adding nav provider to `FeatureNavigationRegistry.KNOWN_NAVIGATION_PROVIDERS`
- Adding `{Name}RouteData` to `core/navigation/Routes.kt`
- Updating `App.kt` discovery logic

## Key Patterns

- **DI shell**: implements `FeatureModuleInitializer` interface (Koin module declaration only — registration is wiring concern)
- **Nav shell**: implements `FeatureNavigationProvider` interface (provides routes — registration is wiring concern)
- **Build**: `implementation(project(":app"))` required in feature modules
- **Manifest**: Use `<dist:install-time />` for install-time delivery (default) or `<dist:on-demand />`

## Pipeline Position

```
android-dfm ──→ design-doc-to-screen-importer ──→ feature-wiring
(skeleton)      (screens populate the module)     (registers in :app)
```

## References

- [DFM Structure](references/dfm-structure.md) - Complete file templates
- [Delivery Options](references/delivery-options.md) - Install-time, on-demand, conditional
- See also: `feature-wiring` skill for app-level registration
