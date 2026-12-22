from pathlib import Path
import re
import shutil
import subprocess
import tempfile

source = (Path(__file__).resolve().parents[1] / "index.html").read_text(encoding="utf-8")
scripts = [match.groupdict() for match in re.finditer(r"<script(?P<attrs>[^>]*)>(?P<body>[\s\S]*?)</script>", source, re.IGNORECASE)]
if not scripts:
    raise SystemExit("FAIL: no inline JavaScript found")
node = shutil.which("node")
if not node:
    raise SystemExit("FAIL: Node.js is required for JavaScript syntax checks")
checked = 0
with tempfile.TemporaryDirectory() as temp:
    for index, script in enumerate(scripts):
        body = script["body"].strip()
        if not body:
            continue
        is_module = 'type="module"' in script["attrs"].lower()
        path = Path(temp) / ("script_" + str(index) + (".mjs" if is_module else ".js"))
        path.write_text(body, encoding="utf-8")
        result = subprocess.run([node, "--check", str(path)], capture_output=True, text=True)
        if result.returncode:
            print(result.stdout)
            print(result.stderr)
            raise SystemExit("FAIL: JavaScript syntax error in inline script " + str(index))
        checked += 1
print("PASS: JavaScript syntax checks (" + str(checked) + " scripts)")
service_worker = Path(__file__).resolve().parents[1] / "sw.js"
result = subprocess.run([node, "--check", str(service_worker)], capture_output=True, text=True)
if result.returncode:
    print(result.stdout)
    print(result.stderr)
    raise SystemExit("FAIL: JavaScript syntax error in service worker")
print("PASS: service worker JavaScript syntax")
