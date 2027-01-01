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

# check FILE TEXT: stops when TEXT, what a tool printed about FILE, lacks our certificate.
# TEXT is complete before the search: in a pipe, grep -q can end first, and pipefail then reports a good file as bad.
check() {
  if ! grep -qi "$CERTIFICATE" <<< "${2//:/}"; then
    echo "::error::$1 is signed with the wrong key"
    exit 1
  fi
}

for kind in full small; do
  name="MyTrainer3D-$VERSION"
  if [ "$kind" = small ]; then name="$name-small"; fi
  "$tools/apksigner" sign --ks "$key" --ks-key-alias mytrainer3d --ks-pass env:SIGNING_PASSWORD --v4-signing-enabled false \
    --out "signed/$name.apk" "unsigned/apk/$kind/release/app-$kind-release-unsigned.apk"
  printed=$("$tools/apksigner" verify --print-certs "signed/$name.apk")
  check "$name.apk" "$printed"
done

bundle="signed/MyTrainer3D-$VERSION-play.aab"
jarsigner -keystore "$key" -storepass:env SIGNING_PASSWORD -sigalg SHA256withRSA -digestalg SHA-256 \
  -signedjar "$bundle" unsigned/bundle/playRelease/app-play-release.aab mytrainer3d > /dev/null
printed=$(keytool -printcert -jarfile "$bundle")
check "$bundle" "$printed"
