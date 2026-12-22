# IGCS App

**Imperial Genius Child School — Where Every Child Becomes a Genius.**

A responsive, installable static web-app starter for IGCS. It includes:

- School overview and learning programme sections.
- Tutor information area (verified staff profiles are intentionally not invented).
- Parent/guardian enquiry form with consent.
- A local demonstration dashboard and CSV export.
- A web app manifest, SVG icon, and basic offline shell cache.
- GitHub Actions deployment to GitHub Pages.

## Important current limitations

The enquiry form currently saves data only in the visitor browser. It does **not** send enquiries to the school, synchronize across devices, or provide secure parent/admin accounts. The dashboard demo code in index.html is not authentication and must not be used to protect real student information. Do not collect real children personal information until a secure backend, access control, privacy notice, retention policy, and appropriate consent process have been implemented.

Tutor cards are generic placeholders until the school supplies verified names, qualifications, subjects, and approved photos. Programme age ranges and availability must also be confirmed by IGCS before publication.

## Deploy with GitHub Pages

1. In the repository, open **Settings → Pages**.
2. Under **Build and deployment**, choose **GitHub Actions** as the source.
3. The workflow deploys automatically after a push to main (or can be started manually from Actions).
4. GitHub will show the published URL in the Pages settings and deployment run.

GitHub Pages hosting for a public repository is available at no charge under GitHub applicable plan limits. A custom domain is optional.

## Local preview

Open index.html in a browser, or serve the repository with any static web server. Service-worker offline support requires HTTPS or localhost.


Deployment workflow configuration was updated to enable GitHub Pages automatically when the repository permissions allow it.
