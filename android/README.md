# IGCS Android application

Native Android application built with Kotlin and Jetpack Compose.

## Build

From the `android` directory, run:

```sh
gradle --no-daemon assembleDebug
```

The GitHub Actions workflow builds the debug APK, generates `SHA256SUMS.txt`, and publishes both files as the `IGCS-Android-APK` workflow artifact. Verify a downloaded test APK with `sha256sum -c SHA256SUMS.txt` from the directory containing the APK. The artifact is a test-installable debug build, not a signed Play Store release. A separate manually triggered workflow, `.github/workflows/android-release.yml`, validates the restored private keystore, builds a signed APK and Android App Bundle, verifies both signatures, generates checksums, and publishes the release files after the owner configures the four protected signing secrets described below.

## Application identity

- Current app version: 1.0.6 (version code 7)

- Application ID: `com.igcs.mobile`
- Minimum Android version: API 23
- UI: Jetpack Compose and Material 3
- Backend: the existing IGCS Supabase project
- Authentication: Supabase Auth password sign-in over HTTPS
- Database key: public publishable key only; no service-role key is shipped in the app

## Available application screens

- IGCS home and service introduction
- About IGCS, its online tutoring model and official motto
- Early years, primary and secondary/exam-preparation programme descriptions
- Learning hub with study guidance, a six-question interactive practice quiz, progress indicator and percentage score
- Weekly study planner with a seven-day checklist saved privately on the device and retained after app restarts; users can reset it at any time
- Common questions covering the online tutoring model, programme stages, lesson arrangements and family-service safeguards
- Sign-in for an existing IGCS family account, including email-format validation
- Signed-in account screen and remote sign-out
- Privacy preparation notice and launch safeguards

Authentication is isolated in `SupabaseAuthRepository.kt`, uses bounded network timeouts, performs network work off the main thread, and returns explicit success/failure outcomes. The current access token remains in memory; users sign in again after restarting the app.

## Deliberate launch safeguards

The IGCS website privacy information is still a draft requiring owner review. Therefore the Android app does not open new family registration, learner-profile creation, enrolment, parent enquiries, tutor operations or administrator operations. It does not write child or family data. These features must remain disabled until IGCS approves its privacy notice, contact channel, retention/deletion process, safeguarding and consent requirements, and provisions trusted staff roles.

This is an operational safety gate, not a simulated feature. No administrator privilege is inferred from a client-side account field.

## Signed production release

The release workflow deliberately does not generate, invent or commit a signing key. The IGCS owner must create and securely back up the Android upload/release keystore, then add these **repository Actions secrets** in GitHub → Settings → Secrets and variables → Actions:

- `ANDROID_KEYSTORE_BASE64`: the keystore file encoded as one base64 string.
- `ANDROID_KEYSTORE_PASSWORD`: the keystore password.
- `ANDROID_KEY_ALIAS`: the key alias.
- `ANDROID_KEY_PASSWORD`: the key password.

Never commit the keystore, passwords, or decoded key to GitHub. Keep a secure offline backup: losing the signing key can prevent updates to an app distributed outside Google Play. After adding the secrets, run **Build signed IGCS Android release** from GitHub Actions. The workflow publishes both a signed APK and an Android App Bundle. This workflow has not been run because no signing credentials are configured in this project context.
