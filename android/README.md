# IGCS Android application

Native Android application built with Kotlin and Jetpack Compose.

## Build

From the `android` directory, run:

```sh
gradle --no-daemon assembleDebug
```

The GitHub Actions workflow builds the debug APK and publishes it as the `IGCS-Android-APK` workflow artifact. The artifact is a test-installable debug build, not a signed Play Store release.

## Application identity

- Application ID: `com.igcs.mobile`
- Minimum Android version: API 23
- UI: Jetpack Compose and Material 3
- Backend: the existing IGCS Supabase project
- Authentication: Supabase Auth password sign-in over HTTPS
- Database key: public publishable key only; no service-role key is shipped in the app

## Available application screens

- IGCS home and service introduction
- Early years, primary and secondary/exam-preparation programme descriptions
- Sign-in for an existing IGCS family account
- Signed-in account screen and sign-out

Authentication is isolated in `SupabaseAuthRepository.kt`, uses bounded network timeouts, performs network work off the main thread, and returns explicit success/failure outcomes. The current access token remains in memory; users sign in again after restarting the app.

## Deliberate launch safeguards

The IGCS website privacy information is still a draft requiring owner review. Therefore the Android app does not open new family registration, learner-profile creation, enrolment, parent enquiries, tutor operations or administrator operations. It does not write child or family data. These features must remain disabled until IGCS approves its privacy notice, contact channel, retention/deletion process, safeguarding and consent requirements, and provisions trusted staff roles.

This is an operational safety gate, not a simulated feature. No administrator privilege is inferred from a client-side account field.
