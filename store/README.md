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
| Thumbnail | `store/thumbnail.png` |
| Pictures | `store/1-profile.png` to `store/7-description.png` (1920 x 1080) |
| File | `profiles-release.jar` from the [latest release](https://github.com/JoxoTV/profiles/releases/latest) |

## Short description

**English**

> Your own pixel-art profile card with frames, animated decorations, ranks, and comments.

**Deutsch**

> Deine eigene Profilkarte in Pixel-Art mit Frames, animierten Dekos, Rängen und Kommentaren.

## Description

Copy the text from [description-en.md](description-en.md) and [description-de.md](description-de.md).

## Changelog of the first version

> First version in the store.

## Notes for the reviewer

- **Network:** the addon only talks to the backend address in its advanced settings. The default is `http://localhost:3000`, so nothing leaves the computer. It sends the UUID and name of the player and the action they started.
- **Files:** the addon only writes `~/.crossprofiles/preview-store.json`. It keeps the profiles while there is no backend.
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
