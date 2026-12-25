# Development

Everything is written in Java. You need JDK 25, Gradle downloads the rest.

| Folder | Content |
| --- | --- |
| `addon` | The LabyMod addon |
| `backend` | Server that shares profiles between players |
| `tools/art` | Draws all textures |
| `tools/preview` | Renders the profile screen without the game |
| `tools/updater` | `Profiles-Update.jar` |
| `store` | Pictures and texts for the LabyMod store |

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
| `ProfileService` | Uses the backend while it is online, otherwise `LocalProfileStore` |
| `core.shared` | Prices, ranks, badges and rules. The backend is built from the same classes |

`addon/tests` has the tests that run without the game. They are part of `./gradlew build`.

## Artwork

```bash
./gradlew -p tools :art:generate
```

This draws all frames, icons, rank signs and decorations, and the pictures in the README. Never edit the PNG files by hand.

- **New decoration:** write a class like `KasaDecoration`, add it to `Decoration.all()` and to `Catalog.DECORATIONS`, and translate its name.
- **New badge:** draw it in `Awards.java`, add it to `BadgeCatalog`, and translate its name.
- **New emoji:** draw it in `EmojiFaces.java` or `EmojiThings.java`, and add it to the end of `Emojis` and `EmojiCatalog`.
- **New frame:** write a class like `StoneTheme`, add it to `Theme.all()` and to `Catalog.FRAMES`, and give it colors in `ProfilePalette`.

Look at the result without starting the game. The font and the skins come from your own Minecraft jar:

```bash
./gradlew -p tools :preview:render -Pclient=<minecraft-client.jar>
```

The pictures end up in `tools/preview/build/images`.

`./gradlew -p tools :preview:store -Pclient=<minecraft-client.jar>` draws the pictures for the LabyMod store and the frames in the README. The texts for the store are in [store/README.md](store/README.md).

## Website

```bash
./gradlew -p tools :site:generate
```

This writes a German and an English page into `tools/site/build/site`. Frames, badges, prices, and emojis come from the addon, so nobody has to change them twice. All other texts are in `SiteTexts`.
Every change on `main` is published on <https://joxotv.github.io/profiles> once GitHub Pages is switched on: **Settings → Pages → Source: GitHub Actions**.

## Discord

`ServerPlan` describes the Discord server: roles, channels, and texts. This builds it, or updates it after a change. It never deletes anything.

```bash
DISCORD_TOKEN=<token of the bot> ./gradlew -p tools :discord:setup
```

The bot needs administrator rights and has to be on exactly one server. Never save its token in this repository.

## Backend

Profiles are only shared between players if they use the same backend. Without one, the addon keeps its data on your own computer.

```bash
./gradlew -p backend build
java -jar backend/build/libs/profiles-backend.jar
```

The API listens on `http://localhost:3000`. Set its address in LabyMod under **Profiles → Advanced**.

Settings come from environment variables or from a file called `profiles.properties` next to the JAR:

| Name | Default | Meaning |
| --- | --- | --- |
| `PORT`, `HOST` | `3000`, `0.0.0.0` | Where the backend listens |
| `DATABASE_PATH` | `data/profiles.db` | SQLite file with all profiles |
| `API_TOKEN` | empty | Shared secret that the addon has to send |
| `LABY_NET_TOKEN` | empty | Optional Laby.net token for name lookups |
| `STARTING_COINS` | `500` | Coins of a new player |
| `COINS_PER_INTERVAL`, `PLAYTIME_INTERVAL_SECONDS` | `10`, `600` | Reward for playing |
| `COMMENT_COST` | `5` | Price of a comment if the addon sends none |
| `BIO_MAX_LENGTH`, `COMMENT_MAX_LENGTH` | `100`, `180` | Text limits |

The backend trusts the player name and UUID that the addon sends. Set `API_TOKEN` before you make it public.
