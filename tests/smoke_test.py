from html.parser import HTMLParser
from pathlib import Path
import json
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
HTML = ROOT / "index.html"

class SiteParser(HTMLParser):
    def __init__(self):
        super().__init__()
        self.ids = []
        self.targets = []
        self.required = set()
        self.forms = 0
        self.labels = []
    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        if "id" in attrs:
            self.ids.append(attrs["id"])
        if tag == "a" and attrs.get("href", "").startswith("#"):
            self.targets.append(attrs["href"][1:])
        if tag == "input" and "required" in attrs:
            self.required.add(attrs.get("id") or attrs.get("name"))
        if tag == "select" and "required" in attrs:
            self.required.add(attrs.get("id") or attrs.get("name"))
        if tag == "form":
            self.forms += 1

def fail(message):
    print("FAIL:", message)
    sys.exit(1)

if not HTML.is_file():
    fail("index.html is missing")

source = HTML.read_text(encoding="utf-8")
parser = SiteParser()
parser.feed(source)

if len(parser.ids) != len(set(parser.ids)):
    fail("Duplicate HTML id attributes found")

missing = sorted(set(parser.targets) - set(parser.ids))
if missing:
    fail("Internal links point to missing sections: " + ", ".join(missing))

for field in ("parent", "phone", "child", "age", "programme", "consent"):
    if not re.search(r'id=["\\']' + re.escape(field) + r'["\\'][^>]*required|<input[^>]*required[^>]*id=["\\']' + re.escape(field) + r'["\\']|<select[^>]*required[^>]*id=["\\']' + re.escape(field) + r'["\\']', source):
        fail("Required enquiry field missing: " + field)

if 'rel="manifest"' not in source:
    fail("Web app manifest is not linked")
if "navigator.serviceWorker.register('./sw.js')" not in source:
    fail("Service worker registration is missing")

manifest_path = ROOT / "manifest.webmanifest"
try:
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
except Exception as exc:
    fail("Manifest is not valid JSON: " + str(exc))

for asset in ("index.html", "manifest.webmanifest", "icon.svg", "sw.js"):
    if not (ROOT / asset).is_file():
        fail("Required app asset is missing: " + asset)

if not manifest.get("name") or not manifest.get("start_url"):
    fail("Manifest name or start_url is missing")

print("PASS: HTML IDs are unique")
print("PASS: all internal section links resolve")
print("PASS: required enquiry fields are present")
print("PASS: PWA manifest and service worker are connected")
print("PASS: all required app assets exist")
