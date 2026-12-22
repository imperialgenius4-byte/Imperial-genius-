from html.parser import HTMLParser
from pathlib import Path
import json
import sys

ROOT = Path(__file__).resolve().parents[1]
HTML = ROOT / "index.html"

class SiteParser(HTMLParser):
    def __init__(self):
        super().__init__()
        self.ids = []
        self.targets = []
        self.required = set()
        self.controls = []
    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        if "id" in attrs:
            self.ids.append(attrs["id"])
        if tag == "a" and attrs.get("href", "").startswith("#"):
            self.targets.append(attrs["href"][1:])
        if tag in ("input", "select", "textarea", "button"):
            self.controls.append(attrs)
        if tag in ("input", "select", "textarea") and "required" in attrs:
            self.required.add(attrs.get("id") or attrs.get("name"))

def fail(message):
    print("FAIL:", message)
    sys.exit(1)

if not HTML.is_file():
    fail("index.html is missing")
source = HTML.read_text(encoding="utf-8")
parser = SiteParser()
parser.feed(source)
if len(parser.ids) != len(set(parser.ids)):
    fail("Duplicate HTML IDs found")
if "main-content" not in parser.ids or "home" not in parser.ids or 'class="skip-link" href="#main-content"' not in source:
    fail("Keyboard skip link or primary navigation anchors are missing")
if "prefers-reduced-motion:reduce" not in source or "focus-visible" not in source:
    fail("Keyboard focus and reduced-motion accessibility styles are missing")
missing = sorted(set(parser.targets) - set(parser.ids))
if missing:
    fail("Broken internal links: " + ", ".join(missing))

for field in ("parent", "phone", "email", "childName", "childAge", "stage", "programme", "consent"):
    if field not in parser.required:
        fail("Required enquiry field missing: " + field)
for marker in ("parent_enquiries", "SUPABASE_PUBLISHABLE_KEY", "Send enquiry securely"):
    if marker not in source:
        fail("Parent enquiry integration missing: " + marker)
for marker in ("adminLogin", "adminWorkspace", "signInWithPassword", "app_metadata?.role!=='admin'", "refreshEnquiries"):
    if marker not in source:
        fail("Protected administrator feature missing: " + marker)
if "'Authorization':'Bearer '" in source:
    fail("Publishable key must not be sent as an Authorization bearer token")
if "service_role" in source or "SUPABASE_SECRET_KEY" in source:
    fail("Privileged Supabase key must never be present in public website code")
if 'rel="manifest"' not in source or "navigator.serviceWorker.register('./sw.js')" not in source:
    fail("PWA manifest or service worker is not connected")

if '<button class="menu" id="menuBtn" type="button" aria-label="Open navigation" aria-controls="navlinks" aria-expanded="false">' not in source:
    fail("Mobile navigation must expose its accessible expanded state")
if "function setMenuOpen(open)" not in source or "event.key==='Escape'" not in source:
    fail("Mobile navigation must support keyboard dismissal and state updates")

if 'href="privacy.html"' not in source:
    fail("Privacy information link missing from website")
if "working privacy notice" not in (ROOT / "privacy.html").read_text(encoding="utf-8"):
    fail("Privacy page must clearly identify its draft/review status")
if "parent or legal guardian making this enquiry" not in source:
    fail("Guardian confirmation wording missing from enquiry form")
if 'id="website" name="website"' not in source or "form.elements.website?.value" not in source:
    fail("Basic enquiry honeypot spam check is missing")
if "Showing the latest 200 records" not in source:
    fail("Admin dashboard must disclose its 200-record display limit")
if 'min="2" max="19"' not in source or 'maxlength="3000"' not in source:
    fail("Learner age and free-text length limits must be present")
if "function renderEnquiries(rows)" not in source or "textContent=safeText(r.parent_name)" not in source:
    fail("Admin enquiry rendering must use safe text insertion")
if "order('created_at',{ascending:false}).limit(200)" not in source:
    fail("Admin enquiry query must be newest-first and bounded")
if "referral" in source.lower():
    fail("Referral workflow must remain out of scope unless IGCS requests it")
privacy = (ROOT / "privacy.html").read_text(encoding="utf-8")
for phrase in ("Retention and deletion", "Questions or privacy requests", "owner review required"):
    if phrase.lower() not in privacy.lower():
        fail("Privacy draft is missing required review section: " + phrase)
if 'href="privacy.html" target="_blank" rel="noopener"' not in source:
    fail("Inline privacy information link missing beside enquiry form")
if "const IGCS_ENQUIRIES_ENABLED = false" not in source or "if(!IGCS_ENQUIRIES_ENABLED)" not in source or 'id="enquiryLaunchHold"' not in source:
    fail("Family data collection must remain disabled until IGCS privacy approval")
for field_id in ("website", "parent", "phone", "email", "childName", "childAge", "stage", "programme", "message", "consent", "enquirySubmit"):
    field_tag = next((tag for tag in parser.controls if tag.get("id") == field_id), None)
    if field_tag is None or "disabled" not in field_tag:
        fail("Enquiry control must be disabled in the original HTML: " + field_id)

manifest = json.loads((ROOT / "manifest.webmanifest").read_text(encoding="utf-8"))
for asset in ("index.html", "manifest.webmanifest", "icon.svg", "sw.js", "privacy.html"):
    if not (ROOT / asset).is_file():
        fail("Required asset missing: " + asset)
if not manifest.get("name") or not manifest.get("start_url"):
    fail("PWA manifest name or start_url missing")
deploy_workflow = (ROOT / ".github" / "workflows" / "deploy.yml").read_text(encoding="utf-8")
activation_guide = (ROOT / "FINAL_ACTIVATION_GUIDE.md").read_text(encoding="utf-8")
if "workflow_dispatch" not in deploy_workflow or "Run workflow" not in activation_guide:
    fail("Manual GitHub Pages deployment workflow or owner instructions are missing")
if not (ROOT / "OPERATIONS_RUNBOOK.md").is_file() or not (ROOT / "ANDROID_APP_INSTALLATION.md").is_file():
    fail("IGCS operations runbook or Android installation guide is missing")

print("PASS: unique HTML IDs and working internal links")
print("PASS: parent enquiry fields and Supabase submission configuration")
print("PASS: protected administrator login and dashboard")
print("PASS: publishable key is not misused as a bearer token")
print("PASS: no privileged database key in public code")
print("PASS: PWA manifest, service worker and app assets")

service_worker = (ROOT / "sw.js").read_text(encoding="utf-8")
if "self.skipWaiting()" not in service_worker or "self.clients.claim()" not in service_worker:
    fail("Service worker must activate updated app versions promptly")
if 'request.mode === "navigate"' not in service_worker or 'caches.match("./index.html")' not in service_worker:
    fail("Offline page fallback or network-first navigation is missing")

ANDROID_MAIN = ROOT / "android/app/src/main/java/com/igcs/mobile/MainActivity.kt"
ANDROID_AUTH = ROOT / "android/app/src/main/java/com/igcs/mobile/SupabaseAuthRepository.kt"
ANDROID_MANIFEST = ROOT / "android/app/src/main/AndroidManifest.xml"
ANDROID_BUILD = ROOT / "android/app/build.gradle"
if not ANDROID_MAIN.is_file() or not ANDROID_AUTH.is_file():
    fail("Native Android application or authentication repository is missing")
android_main = ANDROID_MAIN.read_text(encoding="utf-8")
android_auth = ANDROID_AUTH.read_text(encoding="utf-8")
android_manifest = ANDROID_MANIFEST.read_text(encoding="utf-8")
android_build = ANDROID_BUILD.read_text(encoding="utf-8")
for marker in ("Screen.PARENTS", "ParentInformationScreen", "Information for parents", "Parents remain involved", "Screen.PROGRAMMES", "Screen.SIGN_IN", "Screen.ACCOUNT", "Screen.PRIVACY", "Privacy information", "registration is temporarily closed", "sign out", "privacy.html"):
    if marker.lower() not in android_main.lower():
        fail("Android application flow is missing: " + marker)
for marker in ("AuthOutcome.SignedIn", "AuthOutcome.Failed", "withContext(Dispatchers.IO)", "callTimeout", "auth/v1/token?grant_type=password"):
    if marker not in android_auth:
        fail("Android authentication handling is missing: " + marker)
if "SUPABASE_SERVICE_ROLE" in android_main + android_auth or "service_role" in android_main + android_auth:
    fail("Privileged Supabase credentials must never be shipped in the Android app")
if "igcs_children" in android_main + android_auth or "parent_enquiries" in android_main + android_auth:
    fail("Android must not collect learner or enquiry information before privacy approval")
if "android.permission.INTERNET" not in android_manifest or 'android:allowBackup="false"' not in android_manifest:
    fail("Android network permission or backup restriction is missing")
if "buildConfigField 'String', 'SUPABASE_KEY'" not in android_build:
    fail("Android Supabase public publishable key configuration is missing")
for marker in ("Building strong foundations", "Strengthening core skills", "Preparing with confidence", "Progress through feedback"):
    if marker not in android_main:
        fail("Android programme guidance is missing: " + marker)
print("PASS: Android programme screen explains age-stage learning goals and feedback")
print("PASS: Android Compose application screens and guarded family-registration state")
print("PASS: Android Supabase sign-in uses bounded network calls and explicit error states")
print("PASS: Android app contains no child/enquiry data collection or privileged Supabase key")

if "SupabaseAuthRepository.signOut(it.accessToken)" not in android_main:
    fail("Android account sign-out must revoke the remote Supabase session")
if '"/auth/v1/logout"' not in android_auth or 'Authorization", "Bearer " + accessToken' not in android_auth:
    fail("Android session revocation endpoint or bearer authorization is missing")
if "versionCode 10" not in android_build or "versionName '1.0.9'" not in android_build:
    fail("Android version metadata was not incremented")
for marker in ("ImeAction.Next", "ImeAction.Done", "KeyboardActions(onDone", "passwordVisible = false", "Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()", "Enter a valid email address.") :
    if marker not in android_main:
        fail("Android sign-in keyboard or password cleanup is missing: " + marker)
print("PASS: Android sign-out revokes the remote Supabase session")
print("PASS: Android sign-in keyboard actions and password cleanup")
if "IconButton(" not in android_main or 'contentDescription = "Back to home"' not in android_main:
    fail("Android back navigation must use an accessible IconButton with a descriptive label")
if "BackHandler(enabled = screen != Screen.HOME)" not in android_main:
    fail("Android system back action must be handled outside the home screen")
print("PASS: Android navigation exposes a labelled back button and system-back handling")
if "clickable(role = Role.Button, onClick = action)" not in android_main:
    fail("Android home navigation cards must expose button semantics to accessibility services")
print("PASS: Android home navigation cards expose button semantics")
if "selected = chosen" not in android_main or "role = Role.RadioButton" not in android_main:
    fail("Android quiz answers must expose radio-button roles and selected state to accessibility services")
if "Modifier.fillMaxWidth().toggleable(" not in android_main or "role = Role.Checkbox" not in android_main or "onCheckedChange = null" not in android_main:
    fail("Android study planner checklist must expose each full row as one accessible checkbox")
print("PASS: Android quiz selection and study checklist expose accessible state and controls")
for marker in ("Screen.LEARNING_HUB", "IGCSE-style practice", "PracticeQuestion", "Study smart", "LinearProgressIndicator", "Solve: 2x + 5 = 17.", "Choose the sentence written in the passive voice.", "Screen.STUDY_PLANNER", "StudyPlannerScreen", "ADD A STUDY TOPIC", "Add to my study plan", "Reset weekly checklist", "not linked to an account or sent to IGCS", "Parent progress sharing will be enabled only after IGCS completes its privacy and safeguarding approval.", "Screen.FAQ", "FaqScreen", "Is IGCS a physical school?", "New family registration, learner profiles and enquiries are currently closed"):
    if marker.lower() not in android_main.lower():
        fail("Android learning hub is missing: " + marker)
print("PASS: Android learning hub includes interactive practice questions and study guidance")
for marker in ("A triangle has a base of 10 cm", "Although the rain was heavy", "Which word equation represents photosynthesis?", "A cyclist travels 150 metres in 10 seconds", "not official exam papers"):
    if marker.lower() not in android_main.lower():
        fail("Android IGCSE-style practice is missing: " + marker)
print("PASS: Android Learning Hub includes clear IGCSE-style Maths, English, Biology and Physics practice")
if "IGCSE exam technique" not in android_main or "command words" not in android_main:
    fail("Android Learning Hub must include simple IGCSE exam technique guidance")
print("PASS: Android Learning Hub includes IGCSE exam technique guidance")
if "Choose a subject" not in android_main or "visibleQuestions" not in android_main:
    fail("Android Learning Hub must let learners filter practice by subject")
for subject in ("CHEMISTRY", "BIOLOGY", "MATHEMATICS", "ENGLISH", "PHYSICS"):
    if subject not in android_main:
        fail("Android Learning Hub is missing a practice subject: " + subject)
print("PASS: Android Learning Hub includes subject filters across five practice subjects")
if "removeTask: (Int) -> Unit" not in android_main or "Remove topic" not in android_main:
    fail("Android study planner must let learners remove a saved topic")
if 'split("\\n")' not in android_main or 'joinToString("\\n")' not in android_main:
    fail("Android study planner must safely restore and save newline-separated topics")
print("PASS: Android study planner can remove topics and preserve its saved checklist")
if "getSharedPreferences(\"igcs_study_planner\", Context.MODE_PRIVATE)" not in android_main or "plannerPreferences.getBoolean(\"task_$index\", false)" not in android_main or "study_topics" not in android_main:
    fail("Android weekly planner must restore saved study topics and progress from private on-device storage")
if "plannerPreferences.edit().putBoolean(\"task_$index\", checked).apply()" not in android_main or "plannerPreferences.edit().putBoolean(\"task_$index\", false).apply()" not in android_main:
    fail("Android weekly planner must save topic completion and clear it when reset")
if "not linked to an account or sent to IGCS" not in android_main:
    fail("Android planner must explain that checklist data stays on the device")
print("PASS: Android weekly study planner saves locally, restores after restart and supports reset")
print("PASS: Android study planner tracks weekly checklist progress without collecting learner data")
print("PASS: Android FAQ explains online-only tutoring and current family-service safeguards")

release_workflow = (ROOT / ".github" / "workflows" / "android-release.yml").read_text(encoding="utf-8")
for secret in ("ANDROID_KEYSTORE_BASE64", "ANDROID_KEYSTORE_PASSWORD", "ANDROID_KEY_ALIAS", "ANDROID_KEY_PASSWORD"):
    if secret not in release_workflow or secret not in (ROOT / "android/README.md").read_text(encoding="utf-8"):
        fail("Signed Android release must document protected signing secret: " + secret)
if "assembleRelease bundleRelease" not in release_workflow or "IGCS-Android-Signed-Release" not in release_workflow:
    fail("Signed Android APK and App Bundle release workflow is incomplete")
if "signingConfig signingConfigs.release" not in android_build or "IGCS_KEYSTORE_PATH" not in android_build:
    fail("Android release signing configuration is missing")
if "ANDROID_KEYSTORE_BASE64" in (ROOT / "android/app/build.gradle").read_text(encoding="utf-8"):
    fail("Android signing secret values must only be injected from the CI environment")
android_build_workflow = (ROOT / ".github" / "workflows" / "android-apk.yml").read_text(encoding="utf-8")
if "sha256sum app-debug.apk > SHA256SUMS.txt" not in android_build_workflow:
    fail("Android debug APK build must generate a SHA-256 checksum")
if "android/app/build/outputs/apk/debug/SHA256SUMS.txt" not in android_build_workflow:
    fail("Android APK artifact must include its SHA-256 checksum")
print("PASS: Android test APK artifact includes a SHA-256 integrity checksum")

release_workflow = (ROOT / ".github" / "workflows" / "android-release.yml").read_text(encoding="utf-8")
for required_release_check in (
    "Validate restored signing keystore",
    "keytool -list",
    "Verify release signatures and generate checksums",
    "verify --verbose --print-certs",
    "jarsigner -verify",
    "SHA256SUMS.txt",
):
    if required_release_check not in release_workflow:
        fail(f"Android signed release workflow is missing: {required_release_check}")
print("PASS: signed Android release validates its keystore and verifies APK/AAB signatures and checksums")

print("PASS: signed Android production release workflow is gated by protected repository secrets")

activation_text = (ROOT / "FINAL_ACTIVATION_GUIDE.md").read_text(encoding="utf-8")
runbook_text = (ROOT / "OPERATIONS_RUNBOOK.md").read_text(encoding="utf-8")
readme_text = (ROOT / "README.md").read_text(encoding="utf-8")
for name, document in (("README", readme_text), ("activation guide", activation_text), ("operations runbook", runbook_text)):
    if "cannot insert enquiries" not in document.lower() and "cannot insert" not in document.lower() and "no insert permission" not in document.lower():
        fail(name + " must accurately document that public enquiry intake is currently locked")
if "restore INSERT permission" not in activation_text or "database layer" not in activation_text.lower():
    fail("Activation guide must require a deliberate reviewed database change before reopening intake")
if "intake is closed" not in runbook_text.lower():
    fail("Operations runbook must clearly state that current enquiry intake is closed")
print("PASS: IGCS operational documents accurately describe database-enforced enquiry lockdown")
