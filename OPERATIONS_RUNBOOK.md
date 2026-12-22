# IGCS operations and launch runbook

This guide is for the authorised IGCS owner and administrators. IGCS is an online tutoring service; it does not operate from a public physical school address.

## Before accepting real enquiries

- Approve the final privacy notice and guardian-consent wording.
- Confirm the legal operating name and a monitored contact channel for privacy requests.
- Decide and document a retention period and deletion/correction procedure.
- Confirm which staff may access parent enquiries and train them to keep learner information confidential.
- Replace generic tutor cards only with staff names, qualifications and subject details that IGCS has verified.
- Confirm actual programmes, age guidance, lesson delivery, scheduling and availability.
- Create the first administrator account using an IGCS-controlled email. Set `app_metadata.role` to `admin` in Supabase Auth; never use user-editable `user_metadata` for access control.

## Enquiry handling after formal activation

**Current state: intake is closed.** The public form is disabled and the database currently denies both anonymous and ordinary authenticated inserts. Do not ask families to submit real details or promise that an enquiry has been received.

After the IGCS owner approves the privacy notice and safeguarding process, and the owner explicitly authorises reopening intake, run the complete activation and security tests first. Then:

1. An authorised administrator signs in through the Admin section.
2. Review new enquiries and contact the parent/guardian using the details they supplied.
3. Update the enquiry status only when the team has actually taken that step.
4. Keep messages professional and relevant to arranging tutoring.
5. Do not copy learner information into public documents, chat groups or personal accounts.
6. Sign out on shared devices and protect the administrator email account with a unique password and multi-factor authentication where available.

## Security boundaries

- The public site contains only the Supabase publishable key. Never add a service-role or secret key to HTML, JavaScript, GitHub Pages or a public repository.
- Database row-level security is the enforcement boundary. Current state: anonymous and ordinary authenticated users cannot insert enquiries; only authenticated users with server-controlled `app_metadata.role = admin` may read/update existing records. Do not restore public INSERT permission until formal owner approval and a reviewed activation migration.
- Never grant administrator status to a parent, tutor or ordinary user merely to help them log in.
- The hidden form honeypot is only a basic bot deterrent. It is not rate limiting, identity verification or a substitute for server-side abuse controls.
- The administrator dashboard currently displays the latest 200 enquiries. Older records remain in the database but are not displayed in this initial dashboard view.

## Test procedure

Use dummy details only until the privacy notice and operational process are approved. While intake is closed, verify that anonymous and ordinary authenticated INSERT attempts are denied; do not create a real family enquiry.

- Submit a valid test enquiry and verify that the form reports success only after the database returns a successful response.
- Confirm the record appears for an authorised administrator.
- Change its status and refresh to verify the update persists.
- Confirm an ordinary authenticated account cannot read or update enquiry records.
- Confirm signing out hides the workspace.
- Test the form on a phone and desktop, including invalid email, missing required fields and offline/network failure.
- Confirm the privacy page and contact route are visible and usable.

## If something goes wrong

- If the form reports an error, do not tell a parent the enquiry was received. Ask them to retry only after checking connectivity and the service.
- If an administrator account may be compromised, revoke its sessions/disable the account in Supabase Auth, rotate its password, review access and notify the IGCS owner.
- If information is exposed to an unauthorised person, restrict access immediately, preserve relevant logs, inform the IGCS owner and follow the applicable legal/data-breach response obligations.
- Do not delete records ad hoc to resolve an incident; follow the approved retention and deletion procedure.

## Launch sign-off

The IGCS owner must approve the privacy notice, contact channel, retention/deletion policy, programme details and tutor profiles. The owner must enable GitHub Pages and provision the first administrator. After those actions, complete the live end-to-end tests above before announcing the service.
