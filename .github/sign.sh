#!/usr/bin/env bash
# Signs the apps in unsigned/apk and the Play bundle in unsigned/bundle into signed/. Needs VERSION, SIGNING_KEY (the key file in base64) and SIGNING_PASSWORD.
set -euo pipefail
# Android refuses an update that is signed with another key, so every release must have this one.
CERTIFICATE=2cdb9a5542775b405b98122dd99fc4efe1334ed90b1ed9cdc547a7cd97002a65

if [ -z "${SIGNING_KEY:-}" ] || [ -z "${SIGNING_PASSWORD:-}" ]; then
  echo "::error::Add the repository secrets SIGNING_KEY and SIGNING_PASSWORD first"
  exit 1
fi
tools=$(find "$ANDROID_HOME/build-tools" -mindepth 1 -maxdepth 1 | sort -V | tail -1)
key=$(mktemp)
trap 'rm -f "$key"' EXIT
printf %s "$SIGNING_KEY" | base64 --decode > "$key"
mkdir -p signed
# The certificates are read in full before the search: grep -q stops at the first match, and with pipefail the cut-off program counts as a failure.
for kind in full small; do
  name="MyTrainer3D-$VERSION"
  if [ "$kind" = small ]; then name="$name-small"; fi
  "$tools/apksigner" sign --ks "$key" --ks-key-alias mytrainer3d --ks-pass env:SIGNING_PASSWORD --v4-signing-enabled false \
    --out "signed/$name.apk" "unsigned/apk/$kind/release/app-$kind-release-unsigned.apk"
  found=$("$tools/apksigner" verify --print-certs "signed/$name.apk")
  grep -q "certificate SHA-256 digest: $CERTIFICATE" <<< "$found" ||
    { echo "::error::$name.apk is signed with the wrong key"; exit 1; }
done

bundle="signed/MyTrainer3D-$VERSION-play.aab"
jarsigner -keystore "$key" -storepass:env SIGNING_PASSWORD -sigalg SHA256withRSA -digestalg SHA-256 \
  -signedjar "$bundle" unsigned/bundle/playRelease/app-play-release.aab mytrainer3d > /dev/null
found=$(keytool -printcert -jarfile "$bundle" | tr -d ':')
grep -qi "SHA256 *$CERTIFICATE" <<< "$found" ||
  { echo "::error::$bundle is signed with the wrong key"; exit 1; }
