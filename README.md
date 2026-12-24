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

<p align="center">
  <a href="#what-you-can-do">Features</a> ·
  <a href="#commands">Commands</a> ·
  <a href="#frames">Frames</a> ·
  <a href="#decorations">Decorations</a> ·
  <a href="#badges">Badges</a> ·
  <a href="#installation">Installation</a>
</p>

Press `P` and your own profile card opens, drawn in pixel art down to the last leaf. Write something about yourself, earn coins while you play, and collect frames and animated decorations.

## What you can do

| | |
| --- | --- |
| **Introduce yourself** | Write a description with up to 100 characters and choose your favorite person |
| **Earn coins** | 60 coins for every hour you play |
| **Keep your streak** | Log in every day and watch the flame grow |
| **Collect frames** | Six frames, from old stone to a blossoming cherry tree |
| **Decorate your head** | Seven animated decorations, from jungle leaves to an Italian suit |
| **Leave comments** | One comment per profile, with a rep bonus or penalty that you pay for in coins |
| **Show badges** | The golden OG for early players, Bug Hunter in four levels, and more |

| | |
| :---: | :---: |
| <img src="store/4-shop.png" alt="Decoration shop" /><br />Pick a decoration in the shop | <img src="store/5-comments.png" alt="Profile of another player" /><br />Visit others and leave a comment |

## Commands

Suggestions appear while you type, with all players and options.

| Command | |
| --- | --- |
| `P` or `/profile` | Opens your profile |
| `/profile <name>` or a middle click | Opens the profile of another player |
| `/profile language <deutsch\|english\|auto>` | Switches the language |
| `/profile help` | Shows every command in the chat |

The German words work, too: `/profile sprache`, `/profile hilfe`.

## Frames

Everyone starts with Standard Gray. The other five are in the shop:

| | |
| :---: | :---: |
| <img src="assets/frame-default-gray.png" alt="Standard Gray" /><br />**Standard Gray** · free | <img src="assets/frame-stone.png" alt="Stone" /><br />**Stone** · 100 coins |
| <img src="assets/frame-honey-oak.png" alt="Honey &amp; Flowers" /><br />**Honey & Flowers** · 2,000 coins | <img src="assets/frame-cherry-blossom.png" alt="Cherry Blossom" /><br />**Cherry Blossom** · 2,000 coins |
| <img src="assets/frame-starry-sky.png" alt="Starry Sky" /><br />**Starry Sky** · 5,000 coins | <img src="assets/frame-mossy-forest.png" alt="Forest &amp; Moss" /><br />**Forest & Moss** · 10,000 coins |

## Decorations

<p align="center">
  <img src="assets/decorations.gif" alt="Jungle, Autumn, Water Ring, Kasa Hat, Star Clouds, Terrarium, and Italian Suit" />
</p>

They move in the game, too:

| | |
| --- | --- |
| **Top row** | Jungle (500 coins), Autumn (1,000), Water Ring (2,500), Kasa Hat (4,000) |
| **Bottom row** | Star Clouds (5,000), Terrarium (7,500), Italian Suit (10,000) |

## Ranks

<p align="center">
  <img src="assets/ranks.png" alt="Founder, Mod, Team, Legend, VIP+, VIP, Member" />
</p>

## Badges

Small awards in the box below your head. Point at one to see what it means. The box shows four at a time, and the mouse wheel shows the others.

| | Badge | Rarity | How to get it |
| :---: | --- | --- | --- |
| <img src="assets/badge-og.png" alt="OG" width="39" /> | **OG** | Epic | Use Profiles by March 1, 2027. It comes by itself, and afterwards nobody can get it |
| <img src="assets/badge-staff.png" alt="Profiles Staff" width="27" /> | **Profiles Staff** | Mythic | Be part of the team. It comes with the ranks Founder, Mod, and Team |
| <img src="assets/badge-bughunter1.png" alt="Bug Hunter" width="27" /> | **Bug Hunter** | Common | Report your first bug |
| <img src="assets/badge-bughunter2.png" alt="Green Bug Hunter" width="27" /> | **Green Bug Hunter** | Rare | Report 5 bugs |
| <img src="assets/badge-bughunter3.png" alt="Golden Bug Hunter" width="27" /> | **Golden Bug Hunter** | Epic | Report 15 bugs |
| <img src="assets/badge-bughunter4.png" alt="Rainbow Bug Hunter" width="27" /> | **Rainbow Bug Hunter** | Mythic | Report 30 bugs |

Bugs count when they are new and can be confirmed. [Report one here](https://github.com/JoxoTV/profiles/issues/new) and add your Minecraft name. JoxoTV gives out the Bug Hunter badges, and you always show your highest level.

## Installation

**With the updater:** open [Profiles-Update.jar](https://github.com/JoxoTV/profiles/releases/latest/download/Profiles-Update.jar) with a double click.
It finds your LabyMod folders and installs the newest version. On Windows, it can also keep Profiles up to date by itself. It needs Java.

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

- **In the game:** English and German
- **In the code:** 100% **Java**. The addon, the backend, the updater, and even the pixel art: every frame, decoration, icon, and badge is drawn by Java code

[DEVELOPMENT.md](DEVELOPMENT.md) explains how to build the addon, change the artwork, or run your own backend.

## Help

Found a bug or have an idea? [Open an issue](https://github.com/JoxoTV/profiles/issues/new).
