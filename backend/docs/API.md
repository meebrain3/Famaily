# API

Base URL after deployment: `https://famaily-api.<your-subdomain>.workers.dev`

## Public
- `GET /api/health`
- `GET /api/categories`
- `GET /api/listings?q=&category=&city=&page=1&limit=20`
- `GET /api/listings/:id`

## Authenticated
Send `Authorization: Bearer <JWT>`.
- `POST /api/listings` — JSON: `title, description, category_id, condition, city, area`
- `POST /api/exchange-requests` — JSON: `listing_id, offered_listing_id?, note?`
- `GET /api/exchange-requests`
- `POST /api/messages` — JSON: `conversation_id, body`
- `GET /api/conversations/:id/messages`
- `POST /api/uploads` — multipart form field `file`, JPEG/PNG/WebP, max 8 MiB by default.

JWT verification is HS256 and expects `sub` (user ID) and `exp` (Unix seconds). The project intentionally does not issue tokens; connect a trusted identity provider before production.
