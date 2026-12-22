# Installing the IGCS Android app

IGCS has a **native Android application** built with Kotlin and Jetpack Compose. It is separate from the website and is not merely a website shortcut.

## Install the current test build

The available APK is a **debug/test build**, not a signed production release.

1. Open the IGCS GitHub repository: https://github.com/imperialgenius4-byte/Imperial-genius-
2. Open **Actions**.
3. Select the successful Android build workflow run.
4. Under **Artifacts**, download `IGCS-Android-APK`.
5. Extract the downloaded ZIP file on your Android phone.
6. Open the extracted APK file and follow Android's prompts. If Android asks, allow your browser or file manager to install apps from that source.
7. After installation, open **IGCS** from your app list.

Only install the APK downloaded from the official IGCS repository. Android may display a warning because this is a debug build. Do not distribute this test APK as the public production release.

## What the native app currently supports

- IGCS home and online-tutoring introduction.
- About IGCS, its official motto, and online tutoring model.
- Early years, primary, and secondary/exam-preparation programme descriptions.
- Learning Hub with six IGCSE-style practice questions, explanations, progress tracking and a score.
- Weekly seven-day study planner with an interactive checklist, progress indicator and private on-device saving that survives app restarts.
- Common Questions covering online lessons, programme stages and family-service safeguards.
- Existing-family-account sign-in through Supabase Auth, email validation, account screen and remote sign-out.
- Privacy preparation notice and launch safeguards.

New family registration, learner profiles, parent enquiries, tutor operations and administrator operations are not activated. The app must not collect children's information until IGCS approves its privacy and safeguarding arrangements.

## Production release

A signed production APK and Android App Bundle require the IGCS owner's private signing keystore and four protected GitHub Actions secrets. See [android/README.md](android/README.md) for the exact names and secure setup instructions. The signing key must never be committed to the repository or shared in chat.

## Optional website installation

The website can also be installed separately as a Progressive Web App (PWA) from Chrome. That creates a website-based home-screen app; it is **not** the native Android APK described above. The PWA's offline fallback does not submit or queue enquiries.
