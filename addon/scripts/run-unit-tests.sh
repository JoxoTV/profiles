#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SRC="$ROOT/core/src/main/java"
TEST="$ROOT/scripts/unit"
OUT="$ROOT/build/unit-tests"
JAVA_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}javac"
JAVA_RUN="${JAVA_HOME:+$JAVA_HOME/bin/}java"

rm -rf "$OUT"
mkdir -p "$OUT"

mapfile -t SOURCES < <(find \
  "$SRC/net/crossprofiles/core/client/BioSanitizer.java" \
  "$SRC/net/crossprofiles/core/client/CommentDate.java" \
  "$SRC/net/crossprofiles/core/client/CommentEconomy.java" \
  "$SRC/net/crossprofiles/core/client/DailyStreak.java" \
  "$SRC/net/crossprofiles/core/client/PlayerNames.java" \
  "$SRC/net/crossprofiles/core/client/ProfileModels.java" \
  "$SRC/net/crossprofiles/core/ui/BadgeCatalog.java" \
  "$SRC/net/crossprofiles/core/ui/BioEditSession.java" \
  "$SRC/net/crossprofiles/core/ui/BioLayout.java" \
  "$SRC/net/crossprofiles/core/ui/DecorationCatalog.java" \
  "$SRC/net/crossprofiles/core/ui/FrameCatalog.java" \
  "$SRC/net/crossprofiles/core/ui/FrameShop.java" \
  "$SRC/net/crossprofiles/core/ui/GuiSlots.java" \
  "$SRC/net/crossprofiles/core/ui/Painter.java" \
  "$SRC/net/crossprofiles/core/ui/PlayerLookup.java" \
  "$SRC/net/crossprofiles/core/ui/ProfileEditState.java" \
  "$SRC/net/crossprofiles/core/ui/ProfilePalette.java" \
  "$SRC/net/crossprofiles/core/ui/RankCatalog.java" \
  "$SRC/net/crossprofiles/core/ui/Surface.java" \
  "$SRC/net/crossprofiles/core/ui/TextWrap.java" \
  "$TEST" \
  -name '*.java')

"$JAVA_BIN" --release 21 -encoding UTF-8 -d "$OUT" "${SOURCES[@]}"
"$JAVA_RUN" -Djava.awt.headless=true -Dprofiles.textures="$ROOT/core/src/main/resources/assets/profiles/textures/gui" \
  -cp "$OUT" net.crossprofiles.core.ProfilesUnitTests

# Keep the original headless checks in the same test run.
for check in BioEditSessionCheck BioSanitizerCheck ProfileTextCheck StreakCheck; do
  "$JAVA_BIN" --release 21 -encoding UTF-8 -cp "$OUT" -d "$OUT" "$ROOT/scripts/${check}.java"
  "$JAVA_RUN" -cp "$OUT" "$check"
done
