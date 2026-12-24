# Cross Profiles – LabyMod 4 Addon + Cross-Server-Backend

Cross Profiles ist ein LabyMod-4-Addon mit zentralem Backend. Spieler können serverübergreifend Profile öffnen, Coins durch Spielzeit verdienen, `+Rep` vergeben, dauerhafte Kommentare hinterlassen und Rahmen um die gesamte Profilkarte kaufen bzw. ausrüsten.

Die Oberfläche ist eine zentrierte Minecraft-Pixelkarte. Standardmäßig ist sie eine saubere graue Minecraft-GUI. Avatar, Streak, Rep, Rang, Bio, Lieblingsperson, Kommentare und Rahmen sind enthalten. Spenden, Spielzeit-Anzeige, Tags, Titles und Emojis sind bewusst nicht enthalten. Die Spielzeit läuft nur im Hintergrund und schüttet Coins aus.

## Funktionen

- `/profile` öffnet das eigene Profil, `/profile <Name>` und `/profil <Name>` jedes andere Profil – auch wenn die Person offline oder auf einem anderen Server ist.
- Im LabyMod-Spielermenü erscheint **Profil ansehen**.
- Eine konfigurierbare Taste (Standard: `P`) öffnet das eigene Profil. Dieselbe Taste schließt das Profil wieder, solange kein Textfeld (Bio, Kommentar oder Lieblingsperson) fokussiert ist. `ESC` schließt das Profil ebenfalls.
- Alle 10 Minuten aktiver Spielzeit gibt es Coins (Standard: 10 Coins, im Backend einstellbar).
- Der tägliche **Streak** steigt einmal pro Kalendertag. Wird ein Tag ausgelassen, fällt der Streak auf `0`.
- Kommentare kosten Coins in den Stufen 5, 20, 50, 100 oder 500. Der Profilinhaber erhält dafür `Coins / 5` Rep. Jeder Spieler kann auf einem Profil nur einen Kommentar haben. Nach dem Löschen ist ein neuer Kommentar wieder möglich.
- Die Beschreibung fasst höchstens 100 Zeichen und 3 Zeilen. `:fire:` und ähnliche Kürzel bleiben normaler Text.
- Jedes Profil hat einen Rang: `OWNER`, `MOD`, `LEGEND`, `VIP+`, `VIP` oder `MEMBER`. `JoxoTV` startet als `OWNER`, `DonSpero` und `DonSpettro` als `VIP+`, alle anderen als `MEMBER`. Ein älterer Rang `Founder` wird als `OWNER` gelesen.
- Im Tab **Rahmen** gibt es nur `Standard Grau`, `Wald & Moos` und `Honig & Bienen`.
- Bio und Lieblingsperson sind im eigenen Profil editierbar. Ohne Auswahl steht dort `Niemand`.
- Deutsch und Englisch sind enthalten (`de_de.json`, `en_us.json`).

## Architektur

Das Repository besteht aus zwei Teilen:

1. **`addon/`** – LabyMod-4-Addon (Java, Gradle, LabyGradle 0.11.0)
   - Folgt dem offiziellen Template: `settings.gradle.kts`, `labyMod`/`addonInfo`, `@AddonMain`, `LabyAddon`, `addon.json`-Generierung, Activity + LSS, Commands, `BulletPoint`, `AddonConfig`.
   - HTTP läuft asynchron, damit der Render-Thread nicht einfriert.
   - Spielerköpfe nutzen `Icon.head(...)`.
   - Spielernamen werden über die offizielle LabyMod-API `labyNetController().loadUniqueIdByName(...)` aufgelöst.
2. **`backend/`** – zentrale REST-API (Node.js, TypeScript, Express, SQLite)
   - Speichert Profile, Coins, Rep, Streak, Rang, Bio, Lieblingsperson, Kommentare und Rahmen dauerhaft.
   - Löst Namen und UUIDs über die öffentliche Laby.net-REST-Route `GET /api/v3/user/{nameOrUuid}/uuid` auf und fällt bei Bedarf auf die Mojang-API zurück. Optional kann `LABY_NET_TOKEN` mit dem Scope `organization.api.read` gesetzt werden, weil Server-Aufrufe ohne Token das gemeinsame Netz-Limit von Laby.net nutzen.

### Lokaler Fallback

Wenn das Backend beim ersten Start nicht läuft, fällt das Addon automatisch auf lokale Profildaten zurück. Platzhalterprofile, Kommentare, Coins, `+Rep`, Rahmen und Tabs funktionieren dann sofort. Sobald die konfigurierte Backend-URL erreichbar ist, nutzt das Addon wieder das zentrale Cross-Server-Backend.

Die lokalen Profildaten liegen unter `~/.crossprofiles/preview-store.json`.

## Backend lokal starten

Voraussetzungen: Node.js 20+ und npm.

```bash
cd backend
cp .env.example .env
npm install
npm test
npm run build
npm start
```

Die API lauscht danach auf [http://localhost:3000](http://localhost:3000). Ein kurzer Check:

```bash
curl http://localhost:3000/health
```

Wichtige Umgebungsvariablen in `backend/.env`:

| Variable | Standard | Bedeutung |
| --- | --- | --- |
| `PORT` | `3000` | HTTP-Port |
| `DATABASE_PATH` | `./data/profiles.db` | SQLite-Datei |
| `API_TOKEN` | leer | Optionaler gemeinsamer Token (`X-Api-Token`) |
| `STARTING_COINS` | `500` | Startguthaben neuer Profile |
| `COINS_PER_INTERVAL` | `10` | Coins pro Spielzeit-Intervall |
| `PLAYTIME_INTERVAL_SECONDS` | `600` | Intervall in Sekunden (10 Minuten) |
| `COMMENT_COST` | `5` | Coin-Kosten pro Kommentar |
| `REP_COINS_PER_POINT` | `1` | Coin-Kosten pro Rep-Punkt |

## Backend mit Docker hosten

```bash
cd backend
docker compose up --build -d
```

Die Datenbank liegt im Volume `crossprofiles-data`. Für einen öffentlichen Server die Backend-URL im Addon auf `https://deine-domain.tld` setzen und optional `API_TOKEN` vergeben.

## Addon-JAR bauen

Voraussetzungen: **JDK 25**. Das LabyGradle-Projekt liegt in `addon/`. Für den Addon Store liegt zusätzlich ein Gradle-Wrapper im Repository-Root, damit der offizielle Workflow `./gradlew build` und `./gradlew createReleaseJar` ausführen kann.

```bash
cd addon
./gradlew build
./gradlew createReleaseJar
```

Nur die Datei mit Suffix `-release.jar` funktioniert im normalen Laby Client. Du findest sie unter:

```text
addon/build/libs/profiles-release.jar
```

Nach einem Build im Repository-Root liegt dieselbe Release-JAR zusätzlich unter `build/libs/profiles-release.jar`.

Die Development-JARs in demselben Ordner sind Zwischenstände und nicht zum Einlegen in den Client gedacht.

## JAR direkt in LabyMod 4 legen

1. Laby Client schließen.
2. Die Release-JAR in den Addon-Ordner kopieren:
   - Windows: `%APPDATA%\.minecraft\labymod-neo\addons`
   - Linux: `~/.minecraft/labymod-neo/addons`
   - macOS: `~/Library/Application Support/minecraft/labymod-neo/addons`
3. Laby Client starten.
4. Im Spiel `/profile` eingeben oder die Taste `P` drücken.

Ohne laufendes Backend öffnet sich der lokale Fallback. Mit laufendem Backend auf `http://localhost:3000` arbeitet das Addon sofort cross-server.

## In IntelliJ IDEA öffnen und ändern

1. IntelliJ IDEA mit **JDK 25** starten.
2. Den Ordner `addon/` als Gradle-Projekt öffnen (nicht das Repository-Root).
3. Gradle synchronisieren lassen.
4. Spiel starten mit `./gradlew :game-runner:client_v1.21.1` oder der Version, die du testen willst, z. B. `./gradlew :game-runner:client_v26.1.2`.

Zum Anpassen:

- Pixel-Art-Texturen: `addon/scripts/process_gui_frames.py` bereinigt die Quellbilder unter `addon/scripts/sources/` und schreibt die ausgerichteten Rahmen `frame_default_gray.png`, `frame_mossy_forest.png` und `frame_honey_oak.png` nach `assets/profiles/textures/gui/`. `addon/scripts/apply_gui_icons.py` setzt die Streak-, Coin- und Rang-Icons. Alle drei Rahmen teilen dieselben Slot-Koordinaten. Das Profilfenster wird in Java zentriert und ist nicht von LSS-Positionen abhängig. Das Profilfenster zeichnet Rahmen, Texte, Buttons und Spielerköpfe in einem Durchgang in `ProfileActivity`.
- Rahmenkatalog: `addon/core/src/main/java/net/crossprofiles/core/ui/FrameCatalog.java` und `backend/src/frames.ts`
- Coin-Kosten und Belohnungen: Backend-Umgebung bzw. `backend/src/config.ts`
- UI-Bausteine: `addon/core/src/main/java/net/crossprofiles/core/ui/ProfileActivity.java`
- Platzhalter-Texturen: `addon/core/src/main/resources/assets/profiles/textures/`

## Backend-URL im Addon einstellen

1. LabyMod-Einstellungen öffnen.
2. Addon **Profiles** wählen.
3. **Backend-URL** auf `http://localhost:3000` oder deine gehostete URL setzen.
4. Optional denselben **API-Token** eintragen, der im Backend als `API_TOKEN` gesetzt ist.
5. **Lokalen Fallback** eingeschaltet lassen, wenn das Addon auch ohne Backend testbar bleiben soll.

## LabyMod Addon Store vorbereiten

Das Addon folgt den aktuellen Store-Vorgaben:

- LabyGradle **0.11.0**
- `addon.json` wird aus `@AddonMain` und `addonInfo` erzeugt
- Gradle-Wrapper mit `distributionSha256Sum`
- GitHub-Workflow identisch zum offiziellen Template (`.github/workflows/build.yml`)
- Internationalisierung für alle sichtbaren Texte
- Addon lässt sich über den Enabled-Schalter vollständig abschalten
- Keine Java-Streams, kein `System.out.println`, keine Reflection

Vor einer Einreichung:

1. Namespace `profiles`, Anzeigename `Profiles` und Autor `Joxo` sind in `addon/build.gradle.kts` gesetzt.
2. `./gradlew build` und `./gradlew createReleaseJar` müssen ohne Fehler durchlaufen.
3. Release-JAR im Produktionsclient testen.
4. Der GitHub-Workflow im Repository-Root entspricht dem offiziellen Addon-Template und legt die Release-JAR unter `build/libs/` ab.

## API-Überblick

| Methode | Pfad | Zweck |
| --- | --- | --- |
| `GET` | `/health` | Erreichbarkeit |
| `GET` | `/v1/config` | Coin-Kosten und Intervalle |
| `GET` | `/v1/frames` | Rahmenkatalog |
| `GET` | `/v1/profiles/:id` | Profil per UUID oder Name |
| `POST` | `/v1/playtime/heartbeat` | Spielzeit, Coins, Streak |
| `POST` | `/v1/profiles/:id/rep` | `+Rep` vergeben |
| `POST` | `/v1/profiles/:id/comments` | Kommentar mit Coin-Stufe schreiben |
| `POST` | `/v1/profiles/:id/rank` | Rang setzen (`OWNER`) |
| `POST` | `/api/profile/:uuid/rank` | Rang setzen (`OWNER`) |
| `DELETE` | `/v1/comments/:commentId` | Kommentar löschen |
| `PATCH` | `/v1/me` | Bio und Lieblingsperson |
| `POST` | `/v1/frames/:frameId/buy` | Rahmen kaufen |
| `POST` | `/v1/frames/:frameId/equip` | Rahmen ausrüsten |

Authentifizierung erfolgt über die Header `X-Player-UUID` und `X-Player-Name`, optional zusätzlich `X-Api-Token`.

## Entwicklungshinweise

- Spieler-Köpfe: `Icon.head(uuid)` bzw. `Icon.head(username)`
- Namen/UUIDs: LabyMod `labyNetController().loadUniqueIdByName(...)` im Client; im Backend `GET https://laby.net/api/v3/user/{nameOrUuid}/uuid` plus Mojang-Fallback
- Activities nutzen `SimpleActivity`, `@AutoActivity` und `this.document()`. Das Profilfenster wird in Java zentriert und mit den PNG-Texturen gezeichnet.
- Das Spielermenü registriert einen `BulletPoint` über `interactionMenuRegistry()`
- UI nicht auf dem Render-Thread mit HTTP blockieren
- Nach Backend-Änderungen `cd backend && npm test` ausführen
