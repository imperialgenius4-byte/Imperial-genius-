# IGCS backend and data protection

## Implemented

- Supabase project: `dywutidgzmwgwigeisxp`.
- Public `parent_enquiries` table with row-level security enabled.
- Public visitors can submit rows only when status is `new`.
- Authenticated administrator SELECT and UPDATE policies require the JWT claim `app_metadata.role = admin`.
- Anonymous database grants are restricted to INSERT. Authenticated grants are limited to INSERT, SELECT and UPDATE.
- The public website uses a publishable key only; privileged service-role and secret keys are not present in browser code.
- Website includes parent enquiry submission and a Supabase Auth administrator dashboard with enquiry listing and status updates.

## Administrator account activation

The dashboard intentionally has no public administrator sign-up. A school-owned administrator account must be created through the Supabase Auth administration interface. Then a trusted project owner must set the account's server-controlled `app_metadata` role to `admin`. Never let a user assign their own role through `user_metadata` or a public form. After the account is provisioned, test sign-in and confirm the database policy allows that admin to read/update while ordinary authenticated users cannot.

No administrator email or password has been hard-coded into this repository.

- Database validation constraints enforce the enquiry age range, field lengths and allowed status values.

## Launch verification still required

1. Test a real parent enquiry through the published HTTPS website and verify the row appears in Supabase.
2. Provision the school administrator account and verify dashboard sign-in.
3. Verify an ordinary authenticated account cannot read or update enquiry records.
4. Test status updates and sign-out.
5. Confirm privacy notice, guardian consent, data retention, deletion process and authorised staff access with IGCS.
6. Confirm tutor names, qualifications, contact information and programme details supplied by the school.

## Security notes

- Never place a Supabase service-role or secret key in frontend files, GitHub source, public issue comments or chat.
- Keep the admin role in server-controlled app metadata.
- Keep RLS enabled; hiding dashboard elements is not an access-control mechanism.
- The dashboard is a staff workflow, not a substitute for a complete parent/child account portal, tutor assignment system, or school management platform.
