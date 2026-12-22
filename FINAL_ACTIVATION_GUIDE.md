# IGCS final activation checklist

## Deployment — complete

The IGCS website is published on GitHub Pages:

https://imperialgenius4-byte.github.io/Imperial-genius-/

Latest verified GitHub Actions on 22 December 2026: website deployment run #81, Android APK build run #27, and quality checks run #124. All three completed successfully.

## Remaining owner-controlled activation

The following items require decisions or credentials controlled by IGCS. They are intentionally not fabricated or bypassed.

### 1. Create the first IGCS administrator account

Open the IGCS Supabase Auth users page:

https://supabase.com/dashboard/project/dywutidgzmwgwigeisxp/auth/users

1. Open **Authentication → Users** and create an account using an email address controlled by IGCS.
2. Set a strong, unique password and complete any required email verification.
3. Open that user and edit **App Metadata** (not User Metadata) to include: `{"role":"admin"}`.
4. Save, then sign in through the website's **Admin** section.

The dashboard checks the server-controlled app metadata role. Database row-level security independently applies the same admin-role check. Never place the role in User Metadata, and never put a service-role/secret key or administrator password in the public website or repository.

### 2. Approve the privacy notice before collecting family information

The website's `privacy.html` is a working draft, not a final legal policy. IGCS must approve:
- the official legal/operating name and monitored contact channel;
- the lawful basis and purpose for processing parent and child enquiry data;
- the retention period and secure deletion process;
- how correction/deletion requests are handled;
- the final guardian-authorisation and consent wording.

**Safety setting:** Parent enquiry submission is disabled in the website and at the Supabase database layer. Anonymous and ordinary authenticated roles cannot insert enquiry records. This prevents collection of children's and parents' personal information prematurely. Do not restore INSERT permission or enable the form before the owner approves the policy and safeguarding controls.

### 3. Complete the live operational test after activation

Once the administrator exists, the privacy notice is approved, and safeguarding/retention/contact arrangements are documented:
- prepare and review a separate database migration to restore only the required enquiry INSERT access under an explicit RLS policy, then enable the enquiry form and rerun repository quality checks;
- submit one test enquiry using test contact details;
- verify the record appears in Supabase and the admin dashboard;
- change its status and verify the update persists;
- confirm an ordinary signed-in user cannot read or update enquiries;
- sign out and verify the dashboard returns to its sign-in screen;
- replace generic tutor descriptions with verified, IGCS-approved tutor details.

## Verified technical position (22 December 2026)

- Public website deployment: successful; live URL above.
- Latest deployment workflow: run #81 — success.
- Latest Android build: run #27 — success; debug APK artifact `IGCS-Android-APK` is available from [the Android build run](https://github.com/imperialgenius4-byte/Imperial-genius-/actions/runs/51102433437). This is a debug install build, not a signed production release.
- Latest automated quality checks: run #124 — success.
- Supabase project `dywutidgzmwgwigeisxp`: ACTIVE_HEALTHY.
- Parent enquiry table: row-level security enabled.
- Public role: no INSERT permission; public enquiry intake is closed.
- Ordinary authenticated role: no INSERT permission.
- Admin read/update: restricted by row-level security to authenticated users with server-controlled `app_metadata.role = admin`.
- Current database counts: zero enquiries and zero Auth users.
- Latest Supabase project audit: project healthy; security/performance/health checks completed with no warning findings.
- The admin dashboard is implemented but cannot be fully sign-in tested until the first real IGCS administrator is created.
- No real live enquiry test has been performed because the enquiry form remains deliberately disabled pending privacy approval.

## Future website updates

Changes pushed to the `main` branch automatically trigger the deployment workflow. To manually republish, open the repository's Actions tab, choose **Deploy IGCS app to GitHub Pages**, select **Run workflow** on `main`, and confirm the run succeeds.

## Android production release

The native Android app has a separate signed-release workflow at `.github/workflows/android-release.yml`. It requires the IGCS owner to create and securely back up the signing keystore and configure the four protected repository Actions secrets documented in `android/README.md`. Until those secrets exist, only the installable debug APK can be built. Never commit a keystore or signing password.
