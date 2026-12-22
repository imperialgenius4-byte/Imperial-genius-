# IGCS — Imperial Genius Child School

**Where Every Child Becomes a Genius.**

IGCS is an online tutoring service. This repository contains two distinct client experiences:

1. **Native Android app** — Kotlin and Jetpack Compose, with its own Android application package (`com.igcs.mobile`). Build and installation instructions: [android/README.md](android/README.md) and [ANDROID_APP_INSTALLATION.md](ANDROID_APP_INSTALLATION.md).
2. **Website / Progressive Web App** — a responsive web experience with an installable PWA shell, published separately through GitHub Pages.

The native Android app is not just a wrapper around the website.

## Current features

- Online tutoring overview and learning programme descriptions.
- Native Android home, programme, IGCSE guide, existing-account sign-in, account and privacy screens.
- Supabase Auth password sign-in in the native app.
- Website administrator dashboard with enquiry list, status counts, refresh and status updates.
- Parent/guardian enquiry form, deliberately disabled pending owner privacy and safeguarding approval.
- Draft privacy information page.
- Native IGCSE study planner with editable subject/topic tasks, a seven-day rotation, completion progress and private on-device persistence.
- PWA manifest, SVG icon and offline shell caching.
- GitHub Actions quality, website deployment and Android build workflows.

## Backend connection and safety

The production Supabase project is configured at `dywutidgzmwgwigeisxp`. Client applications use a Supabase publishable key only; no service-role or secret key is included in public client code.

The `parent_enquiries` table has row-level security. Public and ordinary authenticated users currently cannot insert enquiries. Authenticated administrators with server-controlled `app_metadata.role = admin` can read and update enquiries. Public intake remains disabled until IGCS approves its privacy notice, contact channel, retention/deletion process and safeguarding arrangements.

## Administrator activation still required

The study planner currently stores student topics and completion on the Android device; parent progress sharing is not yet enabled. The dashboard is implemented, but no administrator account is currently provisioned in Supabase Auth. The IGCS owner must create an account using an IGCS-controlled email and assign `{"role":"admin"}` in **App Metadata**, never User Metadata. Do not share passwords or secret keys in this repository or chat.

## Android build and release

The Android workflow produces an installable debug APK for testing. A signed production APK and Android App Bundle require the IGCS owner's private signing keystore and four protected GitHub Actions secrets. See [android/README.md](android/README.md). Do not distribute the debug APK as a production release.

## Website deployment

The website is published at:

https://imperialgenius4-byte.github.io/Imperial-genius-/

The repository includes a manually triggered GitHub Pages workflow at `.github/workflows/deploy.yml`. Changes to the main branch may also trigger configured deployment and quality workflows.

## Quality checks

Run:

```bash
python tests/smoke_test.py
```

See [FINAL_ACTIVATION_GUIDE.md](FINAL_ACTIVATION_GUIDE.md) for activation steps and [OPERATIONS_RUNBOOK.md](OPERATIONS_RUNBOOK.md) for operational safeguards.

## School information still to confirm

IGCS must approve actual contact details, verified tutor identities and qualifications, programme availability, age guidance, the final privacy notice, retention period and guardian authorisation wording. No physical school address, staff identity or contact detail is invented. Referral workflows are out of scope unless IGCS explicitly requests them.
