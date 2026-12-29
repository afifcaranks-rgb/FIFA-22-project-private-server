#!/usr/bin/env python3
"""Create a privacy-conscious static-analysis summary for an APK decompile."""
import re, json
from pathlib import Path
from urllib.parse import urlsplit

root = Path("analysis-work")
sources = root / "jadx" / "sources"
manifest = root / "apktool" / "AndroidManifest.xml"
report = Path("analysis-report")
report.mkdir(exist_ok=True)

url_re = re.compile(r"""https?://[A-Za-z0-9._~:/?#\[\]@!$&'()*+,;=%-]+""")
hosts = set()
paths = set()
libraries = set()
for f in sources.rglob("*.java") if sources.exists() else []:
    try: data = f.read_text(errors="ignore")
    except OSError: continue
    for raw in url_re.findall(data):
        try:
            u = urlsplit(raw.rstrip('\\"\\'.,);]'))
            if u.hostname:
                hosts.add(u.hostname.lower())
                if u.path and u.path != "/":
                    paths.add(u.hostname.lower() + u.path[:120])
        except ValueError: pass
    for name in ("okhttp", "retrofit", "volley", "graphql", "websocket", "firebase"):
        if name in data.lower(): libraries.add(name)

permissions, activities, services, receivers = [], [], [], []
if manifest.exists():
    text = manifest.read_text(errors="ignore")
    permissions = sorted(set(re.findall(r'<uses-permission[^>]+android:name="([^"]+)"', text)))
    for tag, target in (("activity", activities), ("service", services), ("receiver", receivers)):
        target.extend(sorted(set(re.findall(r'<'+tag+r'[^>]+android:name="([^"]+)"', text))))

result = {
  "scope": "static analysis only; no app execution, login, token collection, or server impersonation",
  "network_hosts": sorted(hosts),
  "url_paths_without_query_strings": sorted(paths),
  "network_or_backend_libraries_detected": sorted(libraries),
  "permissions": permissions,
  "activities": activities,
  "services": services,
  "receivers": receivers
}
(report / "summary.json").write_text(json.dumps(result, indent=2))
lines = ["FIFA MOBILE APK STATIC ANALYSIS", "", result["scope"], "",
         "NETWORK HOSTS:"] + ["- " + x for x in result["network_hosts"]]
lines += ["", "URL PATHS (query strings removed):"] + ["- " + x for x in result["url_paths_without_query_strings"]]
lines += ["", "NETWORK LIBRARIES:"] + ["- " + x for x in result["network_or_backend_libraries_detected"]]
for title, key in (("PERMISSIONS","permissions"),("ACTIVITIES","activities"),("SERVICES","services"),("RECEIVERS","receivers")):
    lines += ["", title + ":"] + ["- " + x for x in result[key]]
(report / "summary.txt").write_text("\n".join(lines) + "\n")
print("\n".join(lines))
