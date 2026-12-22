# IGCS Android App

Native Android application built with Kotlin and Jetpack Compose.

Build with Android Studio or run `gradle --no-daemon assembleDebug`. GitHub Actions builds and uploads the debug APK as `IGCS-Android-APK`.

The app connects to the existing IGCS Supabase project using its public publishable key only. Parent authentication uses Supabase Auth REST endpoints. Learner records, enrolment, tutor/admin operations remain gated until approved schema, consent and role provisioning are complete.

Application ID: `com.igcs.mobile`
