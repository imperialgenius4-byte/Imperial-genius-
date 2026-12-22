# Installing the IGCS app on Android

IGCS is delivered as a Progressive Web App (PWA). Once the owner has enabled GitHub Pages and the live site is available over HTTPS:

1. Open the official IGCS website in Chrome on Android.
2. Open Chrome's three-dot menu.
3. Choose **Install app** or **Add to Home screen** (the wording depends on the Chrome version).
4. Confirm the installation.
5. Open the IGCS icon from the phone's home screen.

If Chrome does not offer installation, first confirm that the live website is using HTTPS and that the web app manifest, icon and service worker load successfully. The browser may require another visit before showing its install option.

The PWA currently provides the website shell and basic offline fallback. Parent enquiries still require an internet connection; an offline submission is not queued or sent later. Do not tell parents an enquiry was submitted unless the form displays its successful receipt confirmation.

For updates, reopen the app while connected to the internet. The service worker checks for updated site files and activates the current app shell.
