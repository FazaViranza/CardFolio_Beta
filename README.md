# Cardfolio

Cardfolio is an Android application for organizing a personal collection of physical Pokémon Trading Card Game cards.

## Android app
- Kotlin + Jetpack Compose
- MVVM
- Catalog with search and expansion/type/rarity filters
- Card detail, collection, wishlist
- Login/register, editable profile, logout
- Encrypted local storage for access and refresh tokens
- Local cached collection/wishlist for offline fallback
- Retrofit REST API integration

## Backend
The `backend/` directory contains the Express + PostgreSQL API, SQL schema, catalog seed data, Docker configuration, and deployment notes.

See [backend/README.md](backend/README.md) and [backend/DEPLOYMENT.md](backend/DEPLOYMENT.md).

## Configure Android API URL
The Android app reads its backend URL from the Gradle property `CARDFOLIO_API_BASE_URL`.

For a local Android emulator, add this to your user-level Gradle properties or project `gradle.properties` (do not commit production secrets):
```properties
CARDFOLIO_API_BASE_URL=http://10.0.2.2:4000/
```

For a deployed server, use its HTTPS base URL ending with a slash:
```properties
CARDFOLIO_API_BASE_URL=https://your-api-host.example/
```

The default value is intentionally a placeholder until the backend is deployed/configured.

## Important implementation notes
- The bundled Delta Reign catalog is retained as an offline fallback.
- Collection and wishlist are cached locally and synchronized with the API after authentication.
- User accounts, profile data, and server-side lists require a running PostgreSQL-backed API.
- Never commit `.env`, JWT secrets, or production credentials.
