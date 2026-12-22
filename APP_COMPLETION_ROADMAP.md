# IGCS Android App Completion Roadmap

This roadmap tracks the existing native Kotlin/Jetpack Compose Android app in this repository. It does not replace the Android app with a website, Flutter project, or a new project.

## Current foundation
- Native Android app package: `com.igcs.mobile`
- Home, About, learning programmes, IGCSE guide, Learning Hub, basic local study planner, FAQs, privacy information, and existing-account sign-in screens.
- Existing Supabase project connected for authentication.
- Parent enquiries and learner registration remain closed until the privacy and safeguarding review is completed.
- No live-chat feature. Contact is through a normal owner enquiry/contact channel.
- IGCS is an online tutoring service, not a physical school.
- Do not add a referral programme unless the owner explicitly asks.

## Ten remaining delivery areas
1. **Parent/guardian registration and verification** — design and implement the guardian-first flow; keep activation blocked until privacy, lawful basis, consent wording, and safeguarding procedures are approved.
2. **Learner profiles** — secure child records linked to a verified guardian; collect only necessary information and enforce guardian ownership in database policies.
3. **Tutor profiles and management** — tutor biographies, subjects, availability, and approval controls.
4. **Parent and learner dashboards** — separate, role-appropriate views of account and learning information.
5. **Assignments, assessments, and progress** — assigned work, quiz results, feedback, topic strengths, and progress history.
6. **Lesson scheduling and timetables** — lesson requests, confirmed sessions, calendar views, and reminders.
7. **Payments and fee records** — transparent fee information, payment status, receipts, and secure provider integration; never store card details in the app database.
8. **Administrator dashboard and controls** — restricted staff operations, account approvals, tutor assignment, and audit history.
9. **Notifications and reminders** — opt-in lesson, assignment, and account notifications.
10. **Release readiness** — accessibility, device testing, security/RLS review, privacy and safeguarding sign-off, production signing, backup/monitoring checks, and store release preparation.

## Delivery rules
- Work on the existing native Android app and existing repository.
- Keep parent/guardian approval before child registration.
- Do not collect learner data while the required privacy and safeguarding work is unfinished.
- Never expose Supabase secret/service-role credentials in the Android app.
- Every database table exposed to clients must have reviewed Row Level Security policies.
- Do not claim a feature is complete until it is implemented and tested.
- Report what is built, what works, what remains, and any blocker after each substantial build stage.
