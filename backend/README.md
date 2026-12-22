# Cardfolio API

REST API for Cardfolio Android. Node.js 20+, Express, and PostgreSQL.

## Setup
1. Install Node.js 20+ and PostgreSQL.
2. Create a database named `cardfolio`.
3. Copy `.env.example` to `.env` and set database/JWT secrets.
4. Run `psql "$DATABASE_URL" -f sql/schema.sql`.
5. Run `npm ci`, `npm run seed`, then `npm run dev`.

## Routes
- `POST /api/auth/register` — { name, email, password }
- `POST /api/auth/login` — { email, password }
- `POST /api/auth/refresh` — { refreshToken }; rotates refresh token.
- `POST /api/auth/logout` — { refreshToken }
- `GET /api/auth/me` — Bearer access token
- `GET /api/cards?search=&expansion=&rarity=&category=`
- `GET /api/cards/:id`
- `GET /api/dashboard` — personalized counts and recently added cards
- `GET /api/collection`, `POST /api/collection/:cardId`, `DELETE /api/collection/:cardId`
- `GET /api/wishlist`, `POST /api/wishlist/:cardId`, `DELETE /api/wishlist/:cardId`
- `GET /api/profile`, `PATCH /api/profile` — { name }
- Admin-only: `POST /api/admin/cards`, `PUT /api/admin/cards/:id`, `DELETE /api/admin/cards/:id`

All personal-data endpoints require a valid access token. Refresh tokens are stored as SHA-256 hashes and rotated transactionally. Never commit a real `.env` file.

## API integration test

Use a separate, disposable PostgreSQL database with the schema and seed above. Export DATABASE_URL, JWT_ACCESS_SECRET and JWT_REFRESH_SECRET in the test shell. Set CARDFOLIO_TEST_DB=yes and run `node test/api.mjs` from backend. The test starts its own API on port 14611, creates two temporary users and cleans them up.
