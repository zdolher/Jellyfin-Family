#!/usr/bin/env bash
# Run interactively in Debian. Never send the key or password to CI.
set -euo pipefail
umask 077
for tool in apksigner keytool gh; do
  command -v "$tool" >/dev/null || { echo "Missing $tool (Debian packages: apksigner openjdk-21-jre-headless gh)"; exit 1; }
done
repo=zdolher/Jellyfin-Family
sha=$(git rev-parse HEAD)
run=$(gh run list -R "$repo" --commit "$sha" --json databaseId,workflowName,conclusion --jq '[.[] | select(.workflowName=="Family APK" and .conclusion=="success")][0].databaseId // empty')
[[ "$run" =~ ^[0-9]+$ ]] || { echo "No successful Family APK for $sha"; exit 1; }
dest="$HOME/Jellyfin-builds/$run"
mkdir -p "$dest"
key="$HOME/.config/jellyfin-family/release.p12"
mkdir -p "$(dirname "$key")"
if [[ ! -e "$key" ]]; then
  echo "For the first release only. If a key already exists elsewhere, restore it instead."
  read -rp "Type CREATE to generate a new permanent key: " answer
  [[ "$answer" == CREATE ]] || exit 1
  keytool -genkeypair -storetype PKCS12 -keystore "$key" -alias family -keyalg RSA -keysize 3072 -validity 12000 -dname "CN=Jellyfin Family"
fi
gh run download "$run" -R "$repo" -n build-artifacts -D "$dest"
shopt -s nullglob
apk=("$dest"/*-unsigned.apk)
[[ ${#apk[@]} == 1 ]] || exit 1
out="$dest/Jellyfin-Family-0.2.0.apk"
apksigner sign --ks "$key" --ks-key-alias family --out "$out" "${apk[0]}"
apksigner verify --verbose --print-certs "$out"
sha256sum "$out"
echo "Back up $key privately. Do not commit it."
