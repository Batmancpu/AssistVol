#!/usr/bin/env bash
# From repository root, with the verified candidate extracted outside this repo.
# Arguments: candidate run ID, unsigned APK, local PKCS12 keystore, password file
set -euo pipefail
[[ $1 =~ ^[0-9]+$ ]]
source_apk=$(realpath "$2")
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
apksigner sign --ks "$3" --ks-key-alias assistvol --ks-pass "file:$4" --v4-signing-enabled false --out "$work/AssistVol.apk" "$source_apk"
apksigner verify --verbose --print-certs "$work/AssistVol.apk"
mkdir -p release
cp "$source_apk" "$work/unsigned.apk"
git -C "$work" init -q
git -C "$work" add unsigned.apk
cp "$work/AssistVol.apk" "$work/unsigned.apk"
git -C "$work" diff --binary -- unsigned.apk >release/signature.patch
echo "$1" >release/run
(cd "$work" && sha256sum AssistVol.apk) >release/AssistVol.apk.sha256
