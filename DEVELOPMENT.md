# Development

## Build

Requires JDK 25.

```bash
./gradlew build
./gradlew createReleaseJar
```

The JAR ends up in `build/libs/profiles-release.jar`.
A new [release](https://github.com/JoxoTV/profiles/releases/latest) is published by hand: **Actions → Release Addon → Run workflow**, then enter the version.

## Code

| Class | Job |
| --- | --- |
| `ProfileActivity` | Screen: clicks, keys, loading and saving |
| `ProfileView` | Draws the card and nothing else |
| `ProfileEditState` | Tabs, pages and text drafts |
| `Painter`, `Surface` | Pixel-exact drawing, in game and in the preview tool |
| `PlayerLookup`, `PlayerHeads` | Names, UUIDs and skins |
| `ProfileService` | Uses the backend while it is online, otherwise the local store |

`addon/scripts/run-unit-tests.sh` runs all addon tests without the game.

## Artwork

All frames, icons and rank badges are generated from code.

```bash
pip install pillow numpy
python3 addon/tools/art/generate.py
```

- `addon/tools/art/themes.py`: colors and decoration of the six frames
- `addon/tools/art/ranks.py`: rank badges
- `addon/tools/art/awards.py`: badges below the head
- `addon/tools/art/decorations.py`: animated decorations around the head
- `addon/tools/art/badges.py`: small icons
- `addon/tools/art/sprites.py`: hand-placed sprites

`addon/tools/preview/run.sh <minecraft-client.jar>` renders the real profile screen to PNG files without starting the game.

Prices live in `FrameCatalog.java` and `DecorationCatalog.java`, and for the backend in `backend/src/frames.ts` and `backend/src/decorations.ts`. Change both sides together.

## Backend

Profiles are only shared between players if they use the same backend. Without one, the addon keeps its data on your own computer.

**Docker**

```bash
cd backend
docker compose up --build -d
```

**Node**

```bash
cd backend
cp .env.example .env
npm install
npm start
```

The API listens on `http://localhost:3000`. Set its address in LabyMod under **Profiles → Advanced**.

The backend trusts the player name and UUID that the addon sends. Set `API_TOKEN` before you make it public.
