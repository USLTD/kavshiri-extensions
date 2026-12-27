import hashlib, html, json, os, pathlib, re, zipfile
from xml.etree import ElementTree as ET

tmp = pathlib.Path(os.environ["RUNNER_TEMP"])
root = tmp / "catalog"
apk, = (root / "apk").glob("*.apk")
info = dict(re.findall(r"(\w+)='([^']*)'", (tmp / "badging").read_text().splitlines()[0]))
cert = re.search(r"certificate SHA-256 digest: ([0-9a-f]{64})", (tmp / "cert").read_text()).group(1)
android = "{http://schemas.android.com/apk/res/android}"
meta = {node.get(android+"name"): node.get(android+"value") for node in
        ET.parse("tbilisi/src/main/AndroidManifest.xml").findall("application/meta-data")}
assert info["name"] == "ge.usltd.kavshiri.extension.tbilisi"
assert int(info["versionCode"]) == int(os.environ["GITHUB_RUN_NUMBER"])
assert 0 < apk.stat().st_size <= 8 * 1024 * 1024
with zipfile.ZipFile(apk) as z:
    assert "AndroidManifest.xml" in z.namelist()
    assert b"Lge/usltd/kavshiri/extension/tbilisi/Tbilisi;" in z.read("classes.dex")

entry = dict(package=info["name"], versionName=info["versionName"], versionCode=int(info["versionCode"]),
             name=meta["kavshiri.ssid"], host=meta["kavshiri.host"], api=int(meta["kavshiri.api"]),
             file="apk/" + apk.name, size=apk.stat().st_size, sha256=hashlib.sha256(apk.read_bytes()).hexdigest(),
             signer=cert, channel=os.environ["CHANNEL"])
(root / "index.json").write_text(json.dumps(dict(schema=1, revision=os.environ["GITHUB_SHA"], extensions=[entry]), indent=2)+"\n")
(root / "index.html").write_text(f"""<!doctype html><html lang="en"><meta name="viewport" content="width=device-width,initial-scale=1">
<meta charset="utf-8"><title>Kavshiri Extensions</title>
<style>body{{max-width:38rem;margin:auto;padding:1rem;background:#0b1017;color:#eff5fc;font:16px/1.5 system-ui}}article{{border-block:1px solid #2b394b;padding-block:1rem}}a{{color:#56aeff}}code{{overflow-wrap:anywhere;color:#9eadbf}}span{{color:#42c8a4}}</style>
<h1>Kavshiri Extensions</h1><article><strong>{html.escape(entry['name'])}</strong> · <span>{entry['versionName']} · {entry['channel']}</span>
<p>{entry['host']} · API {entry['api']} · {entry['size']//1024} KiB</p>
<p><a href="{entry['file']}" download>Download extension APK</a></p><code>{entry['sha256']}</code></article>
<p>Open Kavshiri → Extensions → Import APK. Review the publisher, install privately and enable the extension.</p>
<a href="index.json">Catalog</a> · <a href="SHA256SUMS.txt">Checksums</a> · <a href="https://github.com/USLTD/kavshiri-extensions">Source</a></html>""")
