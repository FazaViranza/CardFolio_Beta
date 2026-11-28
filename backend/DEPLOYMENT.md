# Cardfolio backend deployment

## Local run with Docker
1. Install Docker Desktop.
2. In this directory, create a local `.env` with:
   - `POSTGRES_PASSWORD` (strong database password)
   - `JWT_ACCESS_SECRET` (random secret, at least 32 bytes)
   - `JWT_REFRESH_SECRET` (a different random secret)
3. Run `docker compose up --build -d`.
4. Seed the catalog from the host:
   - `npm install`
   - Set `DATABASE_URL=postgres://cardfolio:YOUR_PASSWORD@localhost:5432/cardfolio`
   - Run `npm run seed`
5. Check `http://localhost:4000/health`.

## Deploy
Deploy the API container to a Node/Docker host and PostgreSQL to a managed database. Configure the same environment variables and use HTTPS. Then replace `ApiClient.BASE_URL` in Android with the deployed HTTPS URL. Never use the sample secrets in production.

## Create the first administrator
Register a normal account, then run this SQL against the production database:
`UPDATE users SET role='admin' WHERE email='your-admin-email@example.com';`
Do not expose this operation as a public API endpoint.
