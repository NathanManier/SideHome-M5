#!/usr/bin/env bash
# Takes a PKCS#8 key and its matching X.509 certificate in one multi-line Actions secret.
# Only runs on a clean runner, separate from the job that executes the Android build.
set -euo pipefail
umask 077
: "${M5_SIGNING_PEM:?Missing release signing identity}"
src=${1:?unsigned APK}
dest=${2:?output APK}
sdk=${ANDROID_HOME:?}/build-tools/36.0.0
keydir=$(mktemp -d)
trap 'rm -rf "$keydir"' EXIT
printf '%s\n' "$M5_SIGNING_PEM" > "$keydir/id.pem"
unset M5_SIGNING_PEM
openssl pkcs8 -topk8 -nocrypt -in "$keydir/id.pem" -outform DER -out "$keydir/release.pk8"
openssl x509 -in "$keydir/id.pem" -out "$keydir/release.crt"
"$sdk/zipalign" -f -P 16 4 "$src" "$keydir/aligned.apk"
"$sdk/apksigner" sign --key "$keydir/release.pk8" --cert "$keydir/release.crt" \
    --out "$dest" "$keydir/aligned.apk"
"$sdk/apksigner" verify --verbose --print-certs "$dest"
sha256sum "$dest" > "$dest.sha256"
