#!/usr/bin/env bash
# Renders the profile screen to PNG files without starting Minecraft.
#   addon/tools/preview/run.sh <minecraft-client.jar> [output folder]
# The font and skins come from your own client jar and are not part of this repository.
set -euo pipefail

JAR="$(realpath "${1:?usage: run.sh <minecraft-client.jar> [output folder]}")"
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
OUT="$(realpath -m "${2:-$ROOT/build/preview}")"
WORK="$ROOT/build/preview-work"
CORE="$ROOT/core/src/main/java/net/crossprofiles/core"

mkdir -p "$WORK/classes" "$OUT"
unzip -oqj "$JAR" 'assets/minecraft/textures/font/ascii.png' 'assets/minecraft/textures/entity/player/wide/*.png' -d "$WORK/minecraft"
javac --release 21 -encoding UTF-8 -d "$WORK/classes" \
  "$CORE/client/"{BioSanitizer,CommentDate,CommentEconomy,ProfileModels}.java \
  "$CORE/ui/"{BadgeCatalog,BioEditSession,BioLayout,DecorationCatalog,FrameCatalog,GuiSlots,Painter,ProfileEditState,ProfilePalette,ProfileView,RankCatalog,Surface,TextWrap}.java \
  "$ROOT/tools/preview/ProfilePreview.java"
java -Djava.awt.headless=true -cp "$WORK/classes" ProfilePreview \
  "$ROOT/core/src/main/resources/assets/profiles" "$WORK/minecraft/ascii.png" "$WORK/minecraft" "$OUT"
echo "Preview images: $OUT"
