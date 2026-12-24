# CardFolio

An Android binder for physical Pokémon TCG cards, built with Kotlin, Jetpack Compose and an Express + PostgreSQL API.

## Try the app

Open the project in Android Studio with JDK 25 and Android SDK 37.0. Run the app on Android 7.0 or later and tap **Try demo**. Ten collected cards and two wishlist entries are included on first use. Changes to the demo name, collection and wishlist stay on that device. Sign out to return to the login screen. Demo data stays separate from API accounts.

- Home shows catalog progress, recently collected cards and wishlist totals.
- Collection displays five cards across. Tap for details and removal. Select a set to sort by printed number, or use All for newest first.
- Catalog supports name, number, ID, expansion, type, category and rarity filters.
- Open a card from Home, Catalog, Collection or Wishlist. Use the buttons to add or remove it. Each list tracks distinct cards.
- Profile shows account details and counts. The display name is editable.

The bundled English catalog covers 5,447 cards across 27 physical expansions from Lost Origin through Delta Reign. It includes Trainer Gallery, Galarian Gallery and the 30th Celebration variants. Standalone promo and energy series are excluded. Printed identifiers like #TG5, #GG1, #CC11 and #G distinguish subsets from numbered cards. The expansion dropdown is alphabetical.

The Android app and PostgreSQL seed share backend/data/sets/expansions.tsv alongside the original Delta Reign checklist. Each row contains the ID, expansion, name, category, comma-separated elements and rarity. The [Limitless set list](https://limitlesstcg.com/cards) supplies the additional English checklists and image paths. For 30th Celebration the detailed list contains 191 distinct image IDs including three lettered Mew variants. The overview reports 190. Missing rarity values are shown as Unlisted.

For an existing server run `npm run seed` in backend, or rebuild Docker Compose as below. Existing collections are preserved. Coil loads artwork over HTTPS from the Limitless CDN. Uncached art requires internet. An initials tile appears if a download fails.

## Run with accounts on an Android Studio emulator

Install Docker Desktop and Node.js 20+ on the host. From the project root run

```sh
cd backend
node setup.mjs
docker compose up --build -d
docker compose logs -f api
```

Once the server is listening, open [health](http://localhost:4000/health) on the host and expect status ok. Start the app, choose **Create account** and register. The default API address is http://10.0.2.2:4000/ on the emulator. No shared password or pre-created online user is included.

The app stores tokens in encrypted preferences. A valid session is required for server accounts. While signed in, a failed sync shows saved lists for that user and a Sync button. Failed online writes show an error and leave the local list unchanged. Sync before retrying after a timeout.

For a physical phone, use a reachable HTTPS API and set `CARDFOLIO_API_BASE_URL=https://your-host.example/` in the user Gradle properties before rebuilding. Include the trailing slash. See [deployment](backend/DEPLOYMENT.md) and [API routes](backend/README.md).

## Checks

Run `gradlew.bat :app:assembleDebug :app:testDebugUnitTest` on Windows or `bash gradlew :app:assembleDebug :app:testDebugUnitTest` on Linux. The APK is in app/build/outputs/apk/debug. For API integration checks use a disposable database as described in the backend guide.
