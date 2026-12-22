# IGCS online tutoring app

**Imperial Genius Child School — Where Every Child Becomes a Genius.**

A responsive, installable online tutoring website/app for IGCS with:
- Online tutoring overview, learning programmes and tutor information.
- Parent/guardian enquiry form integration (held disabled until the IGCS owner approves the privacy and contact details).
- Supabase Auth sign-in interface for IGCS administrators.
- Administrator enquiry list, status counts, refresh and status updates.
- Draft privacy information page linked from the website (school review required before launch).
- Progressive Web App manifest, SVG icon and offline shell caching.
- GitHub Actions quality checks and GitHub Pages deployment workflow.

## Backend connection

The production Supabase project is configured at `dywutidgzmwgwigeisxp`. The browser uses a Supabase publishable key only; no service-role or secret key is included in the public website.

The `parent_enquiries` table has row-level security. Anonymous visitors can insert new enquiries only. Authenticated administrators with `app_metadata.role = admin` can read and update enquiries. Database grants are restricted to the operations required by these policies.

## Administrator setup still required

The dashboard is implemented, but an authorised school administrator account must be provisioned in Supabase Auth and assigned the server-controlled app metadata role `admin`. Do not use user-editable profile metadata for this role. Do not share passwords or secret keys in this repository.

Until an administrator account is provisioned and the live website is tested, the dashboard and end-to-end enquiry flow are not considered launch-verified.

## Deployment

The repository includes a manually triggered GitHub Actions workflow at `.github/workflows/deploy.yml` to publish the static site to GitHub Pages. The parent enquiry form is intentionally disabled until privacy approval. The workflow requires GitHub Pages to be enabled for the repository and the workflow run to succeed. The published URL is shown in the repository's **Settings → Pages** and deployment environment.

## Quality checks

Run the smoke test with:

```bash
python tests/smoke_test.py
```

The automated check verifies internal links, required enquiry fields, the Supabase submission integration, protected admin interface markers, absence of privileged database keys, privacy page presence and PWA assets.

See [FINAL_ACTIVATION_GUIDE.md](FINAL_ACTIVATION_GUIDE.md) for the exact one-time GitHub Pages and administrator account setup steps. See [ANDROID_APP_INSTALLATION.md](ANDROID_APP_INSTALLATION.md) for installing the PWA on Android after publication.\n\n## School content to confirm

Named tutor profiles, verified qualifications, actual contact details, programme availability, age guidance, privacy notice, data retention period and guardian consent wording must be confirmed by IGCS before public launch. No staff identities or contact details are invented.


## Operations and launch preparation

See [OPERATIONS_RUNBOOK.md](OPERATIONS_RUNBOOK.md) for enquiry-handling practices, administrator security boundaries, incident response and live test steps. Use dummy data until the privacy notice and IGCS operational details are approved.

## School content to confirm

Named tutor profiles, verified qualifications, actual contact details, programme availability, age guidance, privacy notice, data retention period and guardian consent wording must be confirmed by IGCS before public launch. No staff identities or contact details are invented.
