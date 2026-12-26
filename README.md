# Auto Ads Manager

Native Android app built with Kotlin and Jetpack Compose.

## Features
- Dashboard with points and daily ad count
- Foreground-only workflow toggle; no hidden/background ad launching
- In-app Giga.pub Website Ad Slot Hash configuration
- Optional Telegram Mini App Project ID field (not used by Android WebView flow)
- Approved HTTPS website origin setting
- Daily ad limit and local points-per-ad setting
- Ad activity history
- Supabase email sign-in and provider settings sync
- Local settings and activity persistence

## Giga.pub setup
1. Add and verify your website/domain in Giga.pub Publisher Portal and wait for approval.
2. Create a Website Monetization ad unit and copy its slot hash.
3. In the app Settings, paste the Website Ad Slot Hash.
4. Enter the approved HTTPS website origin and save.
5. Test using Giga.pub's permitted test setup before live traffic.

The Telegram Mini App Project ID is not a replacement for a Website Monetization slot hash. Giga.pub must permit the WebView/domain setup for ads to serve.

## Reward note
Points in this release are local demonstration points only. They are not cash, cannot be withdrawn, and are not backed by server-side reward verification. A browser callback is not secure proof of a reward. Do not promise cash or redeemable rewards until a trusted server-side verification flow is implemented and approved by the ad provider.

The workflow is foreground-only and user initiated. It does not auto-open ads, click ads, bypass provider close controls, or run ads invisibly.

## Backend isolation
The app is configured only for the dedicated Supabase project named auto-ads-manager. It does not connect to other Supabase projects. Only a publishable key is included; service-role credentials are never embedded.

## Build
GitHub Actions builds a debug APK on pushes to main or through Actions > Build Auto Ads APK > Run workflow. Download the AutoAdsManager-debug-apk artifact from the completed run.
