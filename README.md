# Auto Ads Manager

Native Android app foundation for configuring and managing compliant ad-network integrations.

## Current status
Phase 1 — Android app foundation
- Kotlin + Jetpack Compose
- Android Studio Gradle project
- Initial dashboard UI
- Foreground-only workflow toggle (configuration preview only)

## Important ad behaviour
The app will only integrate ad formats and SDK controls permitted by each provider. It cannot force-close third-party ads or inject arbitrary network scripts as native SDK code. Ad requests, display, dismissal, and frequency controls must follow the provider's policies and technical API.

## Build
Open this repository in Android Studio, allow Gradle sync, then run the app configuration on an Android device.

- Application ID: com.shmasud52.autoads
- Minimum Android: 8.0 (API 26)
- Target SDK: 35
- JDK: 17

## Planned phases
1. Android foundation
2. Provider configuration and secure backend
3. Provider-specific ad adapters
4. Workflow scheduling and analytics
5. Device testing and release build

Supabase credentials and ad-network secrets must never be committed to this repository.
