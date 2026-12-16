#!/usr/bin/env bash
# One-time alternative for a maintainer who wants to generate the release identity locally.
# Run this on your own computer with gh and openssl installed. Never commit this output.
set -euo pipefail
set +x
umask 077
repo=NathanManier/SideHome-M5
[[ "$(gh api user --jq .login)" == NathanManier ]] || { echo "Use the fork owner's GitHub account." >&2; exit 1; }
names=$(gh secret list --repo "$repo" --json name --jq '.[].name')
if grep -qx M5_SIGNING_PEM <<< "$names"; then
  echo "The release identity already exists. Refusing to replace it." >&2
  exit 1
fi
if [[ -n "$(gh release list --repo "$repo" --limit 1 --json tagName --jq '.[].tagName')" ]]; then
  echo "A release exists. Recover its original signing identity instead." >&2
  exit 1
fi
dir="$HOME/.config/sidehome-m5"
mkdir -p "$dir"
pem="$dir/signing.pem"
if [[ ! -e "$pem" ]]; then
  temp=$(mktemp -d "$dir/key.XXXXXXXX")
  trap 'rm -rf "$temp"' EXIT
  openssl req -x509 -newkey rsa:3072 -sha256 -days 12000 -nodes \
    -subj '/CN=SideHome M5/' -keyout "$temp/key" -out "$temp/cert"
  cat "$temp/key" "$temp/cert" > "$temp/pair"
  ln "$temp/pair" "$pem"
fi
openssl x509 -in "$pem" -noout -sha256 -fingerprint
echo "Keep a secure private backup of $pem for future releases."
gh secret set M5_SIGNING_PEM --repo "$repo" < "$pem"
gh workflow run m5.yml --repo "$repo" --ref master
