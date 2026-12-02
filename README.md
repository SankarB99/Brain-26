# Brain Reasoning Master

A simple Android reasoning puzzle game prepared for AndroidForge / GitHub Actions.

## Build with AndroidForge
1. Upload this project ZIP to the AndroidForge web UI.
2. Start the build and wait for the GitHub Actions workflow to finish.
3. Download the APK artifact and install it on your Android phone.

## Ads
This project uses Google's official **test** AdMob App ID and test ad-unit IDs for banner, interstitial, and rewarded ads. Test ads are for development only and do not earn revenue.
Before release:
- Create/register the app in your AdMob account.
- Replace the test App ID in `app/src/main/AndroidManifest.xml`.
- Replace the three test ad unit IDs in `MainActivity.java` with your own IDs.
- Complete required privacy/consent and store-policy checks.
- Use test ads during development; never click your own live ads.

Official guides:
- https://developers.google.com/admob/android/quick-start
- https://developers.google.com/admob/android/banner
- https://developers.google.com/admob/android/interstitial
- https://developers.google.com/admob/android/rewarded

## Notes
- Package: `com.brainreasoning.master`
- Minimum Android: 7.0 (API 24)
- The game is playable offline; ads need internet access.
- This is a starter game with sample questions. Expand the question bank before public release.
