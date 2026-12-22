# IGCS final activation checklist

The website code and Supabase database are prepared. Two account-level steps remain outside the connected tools' permissions.

## 1. Enable the GitHub Pages website

Open the repository Pages settings:

https://github.com/imperialgenius4-byte/Imperial-genius-/settings/pages

1. Open **Build and deployment**.
2. Set **Source** to **GitHub Actions**.
3. Save if GitHub presents a Save button.

The repository already contains a manually triggered GitHub Actions deployment workflow. After Pages is enabled, open the repository's **Actions** tab, select **Deploy IGCS app to GitHub Pages**, choose **Run workflow** on the `main` branch, and start the run. Confirm the workflow completes successfully. The live URL will appear in this settings page and in the deployment workflow.

**Privacy safeguard:** The parent enquiry form is deliberately disabled in the current website build until IGCS approves the privacy notice, monitored contact channel and retention/deletion process. Only after those items are approved should the owner change `IGCS_ENQUIRIES_ENABLED` to `true` in `index.html`, commit the change and rerun the quality checks.

## 2. Create the first IGCS administrator account

Open the IGCS Supabase project:

https://supabase.com/dashboard/project/dywutidgzmwgwigeisxp/auth/users

1. Open **Authentication → Users**.
2. Create the IGCS-controlled administrator account using an email address controlled by IGCS.
3. Use a strong unique password and complete any email verification required by the project.
4. Open the newly created user and edit the **App Metadata** (not User Metadata) to include this JSON property: `{"role":"admin"}`.
5. Save the change and sign in from the IGCS website's **Admin** section.

The dashboard checks the server-controlled app metadata role, and the database independently enforces that same role through row-level security. Do not add the role to User Metadata; users can edit that field themselves. Do not share the password or any secret key in chat or GitHub.

## 3. Review the privacy information page

The repository now includes `privacy.html`, linked from the website footer. It is explicitly a working draft, not a final legal policy. IGCS must confirm its legal operating name, monitored contact channel, lawful basis, retention period, correction/deletion process and final guardian-consent wording before the form is used with real family data.

## 4. Final real-world checks

- Submit one test enquiry through the live website using test contact details.
- Confirm the row appears in Supabase and in the administrator dashboard.
- Change the status and confirm it persists.
- Confirm an ordinary signed-in user cannot read or update enquiries.
- Sign out and confirm the dashboard returns to its sign-in screen.
- Replace generic tutor descriptions with IGCS-approved staff information.
- Add school-approved contact information, privacy notice, retention and deletion policy, and guardian consent wording before accepting real learner information.

## Current verified position

- Supabase project is active and healthy.
- Anonymous INSERT works with status `new`.
- Non-admin authenticated SELECT returns no enquiry rows.
- Simulated administrator claims can read and update an enquiry under RLS.
- Automated repository smoke tests pass on the last completed run; JavaScript syntax checks are included.
- The Pages deployment workflow is committed but cannot create the Pages site because GitHub's Actions token is not allowed to create that repository setting. Enable Pages manually using step 1.
- Supabase currently has no Auth users, so the dashboard cannot be fully sign-in tested until the first school administrator account is created.
