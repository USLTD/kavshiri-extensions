#!/usr/bin/env bash
set -euo pipefail
export PATH="$ANDROID_HOME/build-tools/$(ls -1 "$ANDROID_HOME/build-tools" | sort -V | tail -1):$PATH"
out="$RUNNER_TEMP/catalog"
mkdir -p "$out/apk"
touch "$out/.nojekyll"
key="$RUNNER_TEMP/extension-signing.p12"
trap 'rm -f "$key"' EXIT
export CHANNEL=release
if [[ -z "$KEYSTORE$KS_PASS$KEY_ALIAS$KEY_PASS" ]]; then
  export CHANNEL=development
  export KS_PASS="$(openssl rand -hex 24)"
  export KEY_PASS="$KS_PASS" KEY_ALIAS=development
  keytool -genkeypair -alias "$KEY_ALIAS" -keystore "$key" -storetype PKCS12 \
    -storepass:env KS_PASS -keyalg RSA -keysize 3072 -validity 3650 -dname "CN=Kavshiri development $GITHUB_RUN_ID"
else
  : "${KEYSTORE:?}" "${KS_PASS:?}" "${KEY_ALIAS:?}" "${KEY_PASS:?}"
  printf %s "$KEYSTORE" | base64 --decode > "$key"
fi
unset KEYSTORE
apk="$out/apk/tbilisi-$GITHUB_RUN_NUMBER.apk"
apksigner sign --ks "$key" --ks-pass env:KS_PASS --key-pass env:KEY_PASS --ks-key-alias "$KEY_ALIAS" --v4-signing-enabled false --out "$apk" unsigned/tbilisi-release-unsigned.apk
apksigner verify --verbose --print-certs "$apk" | tee "$RUNNER_TEMP/cert"
aapt2 dump badging "$apk" > "$RUNNER_TEMP/badging"
python3 ci/index.py
(cd "$out" && sha256sum index.json apk/*.apk > SHA256SUMS.txt && sha256sum -c SHA256SUMS.txt)
