# IGCS secure backend implementation

## Current state

The public site is a static GitHub Pages app. GitHub Pages serves files; it does not run a private application server or host a database. A browser-only database or a password written into JavaScript is not safe for parent or child records.

The old browser-local enquiry storage and shared demo admin code have been removed from the public app. The enquiry form is visibly marked as a preview and cannot be submitted. Do not collect real child information until the backend is deployed and verified.

## Required production architecture

Use a managed PostgreSQL database and managed authentication service. Keep all privileged operations server-side. The public browser must never receive database admin credentials, service-role keys, or administrator secrets.

### Accounts and roles

- Parent/guardian: can create and manage their own household and child profiles, and view their own enquiries.
- Tutor: no child records by default; access only to explicitly assigned learners and minimum information needed for teaching.
- School administrator: can review and manage enquiries, programmes, tutor profiles, and account access.
- Server: validates every request and enforces role and record ownership.

Require verified email or phone authentication, secure sessions, password reset, rate limiting, and an audit trail for administrator actions. Never use a shared demo PIN.

### Suggested database tables

- profiles: auth user ID, display name, verified contact, role, created timestamp.
- children: parent user ID, child display name, date-of-birth or age only if necessary, learning stage, created timestamp.
- programmes: title, description, age guidance, availability, active flag.
- tutor_profiles: verified staff profile, qualifications, subjects, approved public biography, active flag.
- enquiries: parent user ID when authenticated, contact details, programme ID, message, status, created timestamp.
- audit_events: actor, action, target record, timestamp, safe metadata.

Use foreign keys, constraints, timestamps, and row-level security. Parent access must be limited to their own records. Tutor and admin access must be checked on the server, not by hiding buttons in the browser.

## Parent enquiry flow

1. Validate the form on the server.
2. Require guardian consent and collect only information necessary to respond.
3. Store the enquiry in the database with status new.
4. Notify the school through a configured private notification channel.
5. Show the parent a receipt/reference number, not other families' information.
6. Allow authorised staff to update status and record an audit event.

## Administrator dashboard

The dashboard must authenticate the user before loading any records. It should provide:
- Enquiry list with search and status filters.
- Enquiry detail and status updates.
- Programme management.
- Verified tutor profile management.
- Role and access management restricted to authorised administrators.
- CSV export only for authorised users, with audit logging.

## Deployment dependencies

This repository currently uses GitHub Pages, which cannot host the required server endpoints. Production activation requires a managed backend provider, database and authentication provisioning, environment secrets, domain/CORS configuration, and a successful deployment. Those external resources must be provisioned under the school's own account. Never paste secret keys into GitHub source files or chat.

## Launch safety checklist

- [ ] School-owned backend and database provisioned.
- [ ] Authentication and role-based access configured.
- [ ] Row-level security tests pass for parent, tutor and admin roles.
- [ ] Enquiry API validates consent and input server-side.
- [ ] Privacy notice, retention period, deletion process and guardian consent approved by IGCS.
- [ ] Admin MFA and audit logging enabled.
- [ ] Backup and recovery tested.
- [ ] End-to-end tests pass on the live HTTPS domain.
