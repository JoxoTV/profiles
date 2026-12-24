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
  <img alt="TypeScript" src="https://img.shields.io/badge/TypeScript-7-3178C6?style=flat-square&logo=typescript&logoColor=white" />
</p>

## Features

- Open any profile with `P`, `/profile`, or middle-click, even across servers
- Earn coins from playtime, keep a daily streak, give rep, and leave lasting comments
- Unlock and equip six pixel-art frames for your profile card
- Show your rank with its own badge, from Member to Founder

## Installation

1. Download [profiles-release.jar](https://github.com/JoxoTV/profiles/releases/latest/download/profiles-release.jar).
2. Close LabyMod and drop the JAR into the addons folder:
   - Windows: `%appdata%\.minecraft\labymod-neo\addons`
   - Linux: `~/.minecraft/labymod-neo/addons`
   - macOS: `~/Library/Application Support/minecraft/labymod-neo/addons`
3. Start LabyMod, then press `P` or type `/profile`.

**Automatic updates on Windows:** run [Profiles-Update.cmd](https://github.com/JoxoTV/profiles/releases/latest/download/Profiles-Update.cmd) once.
It can create a desktop starter that updates Profiles and then opens LabyMod.

## Built with

- **Java** and the LabyMod 4 API for the addon
- **TypeScript**, Node.js, Express, and SQLite for the backend
- **Python** for the pixel art: every frame, icon, and badge is generated from code

How to build it, change the artwork, or run your own backend is explained in [DEVELOPMENT.md](DEVELOPMENT.md).

## Help

Found a bug or have an idea? [Open an issue](https://github.com/JoxoTV/profiles/issues/new).
