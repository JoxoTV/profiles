<p align="center">
  <img src="assets/logo.png" alt="Profiles" width="128" height="128" />
</p>

<h1 align="center">Profiles</h1>

<p align="center">
  Cross-server player profiles for LabyMod 4.
</p>

<p align="center">
  <img alt="LabyMod 4" src="https://img.shields.io/badge/LabyMod-4-3DDC97?style=flat-square" />
  <a href="https://github.com/JoxoTV/profiles/releases/latest"><img alt="Version" src="https://img.shields.io/github/v/release/JoxoTV/profiles?style=flat-square&label=version&color=F0B63C" /></a>
  <img alt="Build" src="https://img.shields.io/github/actions/workflow/status/JoxoTV/profiles/build.yml?branch=main&style=flat-square&label=build" />
  <img alt="Languages" src="https://img.shields.io/badge/languages-English%20%7C%20Deutsch-5058A4?style=flat-square" />
</p>

Profiles gives every player a pixel-art card with a description, a favorite person, a rank, coins, a daily streak, and comments.
Press `P` to open yours, or look up somebody else on any server.

## What you can do

| | |
| --- | --- |
| **Open profiles** | Press `P`, type `/profile <name>`, or middle-click a player |
| **Introduce yourself** | Write a description with up to 100 characters and choose your favorite person |
| **Earn coins** | 60 coins for every hour you play |
| **Keep your streak** | Log in every day and watch the flame grow |
| **Leave comments** | One comment per profile, with the date and a rep bonus or penalty that you pay for in coins |
| **Collect frames** | Buy new frames in the shop and switch between them at any time |
| **Decorate your head** | Animated leaves, water, clouds, and more around your player head |
| **Show badges** | Small awards below your head. Everybody who uses Profiles by March 1, 2027 gets the golden OG |

## Frames

Everyone starts with Standard Gray. The other five are in the shop:

| | |
| :---: | :---: |
| <img src="assets/frame-default-gray.png" alt="Standard Gray" /><br />**Standard Gray** · free | <img src="assets/frame-stone.png" alt="Stone" /><br />**Stone** · 100 coins |
| <img src="assets/frame-honey-oak.png" alt="Honey &amp; Flowers" /><br />**Honey & Flowers** · 2,000 coins | <img src="assets/frame-cherry-blossom.png" alt="Cherry Blossom" /><br />**Cherry Blossom** · 2,000 coins |
| <img src="assets/frame-starry-sky.png" alt="Starry Sky" /><br />**Starry Sky** · 5,000 coins | <img src="assets/frame-mossy-forest.png" alt="Forest &amp; Moss" /><br />**Forest & Moss** · 10,000 coins |

## Decorations

<p align="center">
  <img src="assets/decorations.gif" alt="Jungle, Autumn, Water Ring, Star Clouds, and Terrarium" />
</p>

They move in the game, too. From left to right: **Jungle** (500 coins), **Autumn** (1,000), **Water Ring** (2,500), **Star Clouds** (5,000), and **Terrarium** (7,500).

## Ranks

<p align="center">
  <img src="assets/ranks.png" alt="Founder, Mod, Team, Legend, VIP+, VIP, Member" />
</p>

## Installation

**Windows:** close Minecraft and run [Profiles-Update.cmd](https://github.com/JoxoTV/profiles/releases/latest/download/Profiles-Update.cmd).
It finds your LabyMod folders and installs the newest version. It can also create a desktop starter that updates Profiles before every start.

**By hand:**

1. Download [profiles-release.jar](https://github.com/JoxoTV/profiles/releases/latest/download/profiles-release.jar).
2. Close Minecraft and put the file into the `addons` folder:
   - Windows, Laby Launcher: `%appdata%\LabyMod\instances\<instance>\addons`
   - Windows, older setups: `%appdata%\.minecraft\labymod-neo\addons`
   - Linux: `~/.minecraft/labymod-neo/addons`
   - macOS: `~/Library/Application Support/minecraft/labymod-neo/addons`
3. Start LabyMod and press `P`.

> [!NOTE]
> There is no public Profiles server yet. Until then, your profile, coins, and comments are saved on your own computer.

## Languages

- **In the game:** English and German, switch with `/profile language <de|en>`
- **Java** for the addon, built on the LabyMod 4 API
- **TypeScript** for the backend, with Node.js, Express, and SQLite
- **Python** for the pixel art: every frame, decoration, icon, and badge is generated from code

[DEVELOPMENT.md](DEVELOPMENT.md) explains how to build the addon, change the artwork, or run your own backend.

## Help

Found a bug or have an idea? [Open an issue](https://github.com/JoxoTV/profiles/issues/new).
