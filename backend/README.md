# Famaily Backend — Cloudflare

Backend scaffold for the Famaily Android app using Cloudflare Workers, D1 and R2.

## Setup
1. Install Node.js and run `npm install`.
2. Run `npx wrangler login`.
3. Create D1: `npx wrangler d1 create famaily-db`.
4. Put the returned database ID in `wrangler.toml`.
5. Create an R2 bucket named `famaily-media`.
6. Set a strong secret: `npx wrangler secret put JWT_SECRET`.
7. Apply schema: `npx wrangler d1 migrations apply famaily-db --remote`.
8. Deploy: `npx wrangler deploy`.

## Important
Authentication is intentionally not a user-registration service yet. Protected routes require a valid HS256 JWT with `sub` and `exp`; connect a trusted identity provider before production. Never commit secrets or deploy with the placeholder D1 database ID.

See `src/index.js` and `migrations/0001_initial_schema.sql` for the initial API and schema.