# LabyMod store

Everything for the page in the store. Nothing here is uploaded by itself.
Upload it on [laby.net/organizations](https://laby.net/organizations).

## Fields

| Field | Value |
| --- | --- |
| Name | Profiles |
| Namespace | `profiles` |
| Author | Joxo |
| Tags | Communication, Fun |
| Minecraft versions | All (`*`) |
| Source code | https://github.com/JoxoTV/profiles |
| Icon | `addon/core/src/main/resources/assets/profiles/textures/icon.png` (512 x 512) |
| Thumbnail | `store/pictures/thumbnail.png` |
| Pictures | `store/pictures/1-profile.png` to `store/pictures/15-fireworks.png` (1920 x 1080) |
| File | `profiles-release.jar` from the [latest release](https://github.com/JoxoTV/profiles/releases/latest) |
| News | `store/news/<version>.md`: what is new for the players, in German and in English |

## Short description

**English**

> Your own profile in Minecraft: pixel-art frames, animated decorations, badges, ranks, and emojis. Press P!

**Deutsch**

> Dein eigenes Profil in Minecraft: Pixel-Art-Frames, animierte Dekos, Badges, Ränge und Emojis. Drück P!

## Description

Copy the text from [description-en.md](description-en.md) and [description-de.md](description-de.md).

## Changelog of the first version

> First version in the store.

## Notes for the reviewer

- **Backend:** the addon sends the UUID and name of the player and the action they started to the backend address in its advanced settings. The default is `http://localhost:3000`, so this data does not leave the computer.
- **Names and heads:** the addon looks up player names, UUIDs, and heads with the LabyMod API (`labyNetController` and `Icon.head`), for example for the author of a comment. It opens no other connections. Some commands, for example `/profile bug`, `/profile web`, and `/profile discord`, open a page in the browser, and only when the player types them.
- **Friends:** the addon reads the list of friends and their status from LabyMod (`LabyConnectSession`) and only shows it on the screen of the player. It does not save the list or send it anywhere.
- **Files:** the addon only writes `~/.crossprofiles/preview-store.json`. It keeps the profiles while there is no backend. The button "Save profile as picture" takes a normal Minecraft screenshot. The addon only cuts out the card with `WriteScreenshotEvent` before Minecraft saves the file.
- **Coins** are earned by playing. They cannot be bought with real money.
- **Texts:** `ProfileTexts` reads the same translation files as LabyMod, because players can choose the language of the addon.

## Checklist

- [x] `build.yml` matches the addon template
- [x] Store check (`./gradlew checkAddon`) without errors and warnings
- [x] No deprecated API, reflection, streams, or console output in the addon
- [x] All texts are translated
- [x] The addon can be switched off completely
- [x] Icon, thumbnail, pictures, and descriptions
- [ ] Final version tested in the game
- [ ] Final version released on GitHub
- [ ] Uploaded by JoxoTV
