<p align="center">
  <img src="assets/logo.png" alt="Profiles" width="128" height="128" />
</p>

<h1 align="center">Profiles</h1>

<p align="center">
  Cross-server player profiles for LabyMod 4.
</p>

<p align="center">
  <img alt="LabyMod 4" src="https://img.shields.io/badge/LabyMod-4-3DDC97?style=flat-square" />
  <img alt="Build" src="https://img.shields.io/github/actions/workflow/status/JoxoTV/profiles/build.yml?branch=main&style=flat-square&label=build" />
  <img alt="Java" src="https://img.shields.io/badge/Java-25-E76F00?style=flat-square&logo=openjdk&logoColor=white" />
  <img alt="TypeScript" src="https://img.shields.io/badge/TypeScript-5-3178C6?style=flat-square&logo=typescript&logoColor=white" />
</p>

## Features

- Open any profile with `P`, `/profile`, or middle-click — even across servers
- Earn coins from playtime, keep a daily streak, give rep, and leave lasting comments
- Unlock and equip custom frames for the profile card

## Installation

1. Download `profiles-release.jar`.
2. Close LabyMod and drop the JAR into the addons folder:
   - Windows: `%appdata%\.minecraft\labymod-neo\addons`
   - Linux: `~/.minecraft/labymod-neo/addons`
   - macOS: `~/Library/Application Support/minecraft/labymod-neo/addons`
3. Start LabyMod, then press `P` or type `/profile`.

Point the addon at your backend under **Mods → Profiles → Advanced**.

### Automatic updates (Windows)

Every change on `main` is published as a [release](https://github.com/JoxoTV/profiles/releases/latest).
Download `Profiles-Update.cmd` from there and run it while Minecraft is closed. It installs the newest JAR and
can run by itself at every Windows start.

## Build

Requires JDK 25.

```bash
./gradlew build
./gradlew createReleaseJar
```

The client JAR is `build/libs/profiles-release.jar`.

## Artwork

All frames, icons, and rank badges are generated from code, so every pixel can be changed in one place.

```bash
pip install pillow numpy
python3 addon/tools/art/generate.py
```

- `addon/tools/art/themes.py`: colors and decoration of the five frames
- `addon/tools/art/badges.py`: rank badges and icons
- `addon/tools/art/sprites.py`: hand-placed sprites

`addon/tools/preview/run.sh <minecraft-client.jar>` renders the real profile screen to PNG files without starting the game.

## Backend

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

The API listens on [http://localhost:3000](http://localhost:3000). Set that URL in the addon’s Advanced settings, or use your public host.
