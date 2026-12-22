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
