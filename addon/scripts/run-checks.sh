#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
CLASSES="$ROOT/core/build/classes/java/main"
OUT="$ROOT/build/profiles-checks"
mkdir -p "$OUT"

if [[ ! -d "$CLASSES" ]]; then
  echo "Missing compiled addon classes at $CLASSES" >&2
  exit 1
fi

mapfile -t CHECKS < <(find "$ROOT/scripts" -maxdepth 1 -name '*Check.java' | sort)
if [[ ${#CHECKS[@]} -eq 0 ]]; then
  echo "No addon check scripts found" >&2
  exit 1
fi

javac --release 21 -cp "$CLASSES" -d "$OUT" "${CHECKS[@]}"

for src in "${CHECKS[@]}"; do
  name="$(basename "$src" .java)"
  java -cp "$OUT:$CLASSES" "$name"
done

python3 - "$ROOT" <<'PY'
import hashlib
import sys
from pathlib import Path

root = Path(sys.argv[1])
repo = root.parent
# SHA-256 of the fa70e5a GUI assets. CI checkouts are shallow, so the check
# cannot rely on git history being present.
expected = {
    "assets/logo.png": "fd83c49a8f3f63bbb770f44ac4bcb095db394377624996c81657ffcff06881c7",
    "addon/core/src/main/resources/assets/profiles/textures/icon.png": "fd83c49a8f3f63bbb770f44ac4bcb095db394377624996c81657ffcff06881c7",
    "addon/core/src/main/resources/assets/profiles/textures/gui/frame_default_gray.png": "7bc9660d43a38b4e644d181c5b9616550b94105249e56f7d5f08f2c8e8e32598",
    "addon/core/src/main/resources/assets/profiles/textures/gui/frame_mossy_forest.png": "a46cc45a6dfed12be81ede050045bd1bbaaef26814839c60dc3e694924a3f104",
    "addon/core/src/main/resources/assets/profiles/textures/gui/frame_honey_oak.png": "3668726884767c4d452ab36ac53e59228a4509f217fcbe0bf00aa29e9801c8f8",
    "addon/core/src/main/resources/assets/profiles/textures/gui/icon_coins.png": "306ede822a1ae328235db6fdd73f04c33bd95df4e9ac0a709d61e496d2375360",
    "addon/core/src/main/resources/assets/profiles/textures/gui/icon_streak.png": "4bb3b7f79f736c3bec93f5c320079c5a5d152aa09d8b4f2300c666ee318e6261",
    "addon/core/src/main/resources/assets/profiles/textures/gui/icon_rep.png": "4097e2267106b140134f66c23370a9eba3a25e4a6b2a2be98d80adfaf11bb4f6",
    "addon/core/src/main/resources/assets/profiles/textures/gui/icon_edit.png": "b19ec69d0278de6d368a1d687309e6a68373991c24dc1ecde158814555e8d5e6",
    "addon/core/src/main/resources/assets/profiles/textures/gui/icon_rank_owner.png": "94d34a7ddb63f5f60fdc8d66ee87bd8538ea5102cdd9eaa147035f898fff8c7d",
    "addon/core/src/main/resources/assets/profiles/textures/gui/icon_rank_member.png": "92b495f248a2cabedb4ac39bd7ccd1524b0706ca02c7b9ef6520e6228db2d1d9",
}
for rel, digest in expected.items():
    current = hashlib.sha256((repo / rel).read_bytes()).hexdigest()
    if current != digest:
        raise SystemExit(f"{rel} does not match the restored fa70e5a asset ({current[:12]})")
print("TextureRestoreCheck ok")
PY
