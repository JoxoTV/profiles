# Development

Everything is written in Java. You need JDK 25, Gradle downloads the rest.

| Folder | Content |
| --- | --- |
| `addon` | The LabyMod addon |
| `assets` | Pictures of the README |
| `store` | Pictures, texts, and news for the LabyMod store |
| `tools/art` | Draws all textures |
| `tools/preview` | Renders the profile screen without the game |
| `tools/site` | Writes the website |
| `tools/updater` | `Profiles-Update.jar` |

## Addon

```bash
./gradlew build
./gradlew createReleaseJar
```

The JAR ends up in `build/libs/profiles-release.jar`.
A new [release](https://github.com/JoxoTV/profiles/releases/latest) is published by hand: **Actions → Release Addon → Run workflow**, then enter the version.

| Class | Job |
| --- | --- |
| `ProfileActivity` | Screen: clicks, keys, loading and saving |
| `ProfileView` | Draws the card and nothing else |
| `ProfileEditState` | Tabs, pages and text drafts |
| `Painter`, `Surface` | Pixel-exact drawing, in game and in the preview tool |
| `PlayerLookup`, `PlayerHeads` | Names, UUIDs and skins |
| `ProfileWindows` | Settings, friends, rewards, news, and the intro on top of the card |
| `ProfileService` | Uses the server after the player has agreed and while it is online, otherwise `LocalProfileStore` |
| `ServerConnection` | Logs in with the pass from LabyMod and sends requests in the background |
| `core.shared` | Prices, ranks, badges and rules |

`addon/tests` has the tests that run without the game. They are part of `./gradlew build`.

## Artwork

```bash
./gradlew -p tools :art:generate
```

This draws all frames, icons, rank signs and decorations, and the pictures in the README. Never edit the PNG files by hand.

- **New decoration:** write a class like `KasaDecoration`, add it to `Decoration.all()` and to `Catalog.DECORATIONS`, and translate its name.
- **New badge:** draw it in `PlayerAwards.java`, add it to `Awards.all()` and to `BadgeCatalog`, and translate its name.
- **New emoji:** draw it in `EmojiFaces.java` or `EmojiThings.java`, and add it to the end of `Emojis` and `EmojiCatalog`.
- **New frame:** write a class like `StoneTheme`, add it to `Theme.all()` and to `Catalog.FRAMES`, and give it colors in `ProfilePalette`.

Look at the result without starting the game. The font and the skins come from your own Minecraft jar:

```bash
./gradlew -p tools :preview:render -Pclient=<minecraft-client.jar>
```

The pictures end up in `tools/preview/build/images`.

`./gradlew -p tools :preview:store -Pclient=<minecraft-client.jar>` draws the pictures for the LabyMod store and the frames in the README. The texts for the store are in [store/README.md](../store/README.md).

## Website

```bash
./gradlew -p tools :site:generate
```

This writes a page for every language into `tools/site/build/site`. Frames, badges, prices, and emojis come from the addon, so nobody has to change them twice. All other texts are in `tools/site/src/main/resources/texts`, one file for every language.
Every change on `main` is published on <https://profiles-addon.com>.

`tools/site/team.json` says who is in the team. Add a line with a name and a rank (`FOUNDER`, `MOD`, `TEAM`, or `DESIGNER`), and the website shows this player with the face of their skin.
