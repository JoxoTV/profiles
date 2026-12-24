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
import subprocess
import sys
from pathlib import Path

root = Path(sys.argv[1])
repo = root.parent
files = [
    "assets/logo.png",
    "addon/core/src/main/resources/assets/profiles/textures/icon.png",
    "addon/core/src/main/resources/assets/profiles/textures/gui/frame_default_gray.png",
    "addon/core/src/main/resources/assets/profiles/textures/gui/frame_mossy_forest.png",
    "addon/core/src/main/resources/assets/profiles/textures/gui/frame_honey_oak.png",
    "addon/core/src/main/resources/assets/profiles/textures/gui/icon_coins.png",
    "addon/core/src/main/resources/assets/profiles/textures/gui/icon_streak.png",
    "addon/core/src/main/resources/assets/profiles/textures/gui/icon_rep.png",
    "addon/core/src/main/resources/assets/profiles/textures/gui/icon_edit.png",
    "addon/core/src/main/resources/assets/profiles/textures/gui/icon_rank_owner.png",
    "addon/core/src/main/resources/assets/profiles/textures/gui/icon_rank_member.png",
]
for rel in files:
    current = (repo / rel).read_bytes()
    expected = subprocess.check_output(["git", "-C", str(repo), "show", f"fa70e5a:{rel}"])
    if current != expected:
        raise SystemExit(f"{rel} does not match fa70e5a ({hashlib.sha256(current).hexdigest()[:12]})")
print("TextureRestoreCheck ok")
PY
