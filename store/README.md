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
| Pictures | `store/pictures/1-profile.png` to `store/pictures/22-more-badges.png` (1920 x 1080) |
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

- **Server:** the addon only talks to `https://api.profiles-addon.com` after the player has agreed in a window on their card. The switch "Connect with others" in the settings turns it off again. Without it, nothing leaves the computer.
- **Login:** the addon logs in with the JWT of LabyConnect (`TokenStorage.Purpose.JWT`). The server checks its signature, answers with a session of its own, and never stores the token. The addon only sends it with HTTPS and never to another address. It does not use the login of Minecraft.
- **Data:** the server gets the UUID, the name, everything that the player enters on the card, their comments and purchases, their playtime, the profiles they visit, their pets, garden, museum, and event rewards, and two numbers for badges: friends in LabyMod (up to 10) and different servers (up to 10). JoxoTV can read all comments, also deleted and refused ones, to protect players from insults. Moderators can delete comments and change descriptions, and the server checks their rank every time. The data is stored at Cloudflare in the European Union. Deleted comments are gone after six months. Everything is explained on [the privacy page](https://profiles-addon.com/en/privacy/), and "Delete my data" on the card deletes it.
- **Names and heads:** the addon looks up player names, UUIDs, and heads with the LabyMod API (`labyNetController` and `Icon.head`), for example for the author of a comment. It opens no other connections. Some commands, for example `/profile bug`, `/profile web`, and `/profile discord`, open a page in the browser, and only when the player types them.
- **Friends:** the addon reads the list of friends and their status from LabyMod (`LabyConnectSession`) and only shows it on the screen of the player. It does not save the list or send it anywhere. The server only gets the number of friends, for a badge, and the UUIDs of the friends if the player chooses that only friends may write comments.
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
