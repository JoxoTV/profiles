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
| Pictures | `store/1-profile.png` to `store/5-comments.png` (1920 x 1080) |
| File | `profiles-release.jar` from the [latest release](https://github.com/JoxoTV/profiles/releases/latest) |

## Short description

**English**

> Your own pixel-art profile card with frames, animated decorations, ranks, and comments.

**Deutsch**

> Deine eigene Profilkarte in Pixel-Art mit Frames, animierten Dekos, Rängen und Kommentaren.

## Description

**English**

Press `P` and your own profile card opens, drawn in pixel art down to the last leaf.

- **Introduce yourself** with a description and your favorite person
- **Earn coins** by playing and keep your daily streak alive
- **Collect six frames**, from old stone to a blossoming cherry tree
- **Decorate your head** with animated leaves, water, clouds, a Japanese hat, or an Italian suit
- **Visit other players** with `/profile <name>` or through the interaction menu, and leave a comment
- **Get the golden OG badge** if you use Profiles by March 1, 2027

You can switch the language at any time with `/profile language <de|en>`.

*There is no public Profiles server yet. Until then, your profile, coins, and comments are saved on your own computer, and other players cannot see them.*

**Deutsch**

Drück `P`, und deine eigene Profilkarte geht auf, bis zum letzten Blatt in Pixel-Art gezeichnet.

- **Stell dich vor** mit einer Beschreibung und deiner Lieblingsperson
- **Verdiene Coins** beim Spielen und halte deinen täglichen Streak
- **Sammle sechs Frames**, vom alten Stein bis zum blühenden Kirschbaum
- **Schmück deinen Kopf** mit animierten Blättern, Wasser, Wolken, einem Japan-Hut oder einem Italien-Anzug
- **Besuch andere Spieler** mit `/profile <Name>` oder über das Interaktionsmenü und hinterlass einen Kommentar
- **Hol dir das goldene OG-Badge**, wenn du Profiles bis zum 1. März 2027 benutzt

Die Sprache wechselst du jederzeit mit `/profile sprache <de|en>`.

*Es gibt noch keinen öffentlichen Profiles-Server. Bis dahin liegen dein Profil, deine Coins und deine Kommentare auf deinem eigenen Computer, und andere Spieler sehen sie nicht.*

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
