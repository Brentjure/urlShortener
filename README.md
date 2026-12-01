# URL Shortener
![alt text](image.png)
Spring Boot API (`api/demo`) + Vue 3 portal (`portal`).

## How it works
1. The portal sends `POST /api/short-urls` with `{ "longUrl": "..." }`.
2. The API generates a random 7-character Base62 code, **stores `code -> longUrl`** in the database, and returns `http://localhost:8088/<code>`.
3. Opening the short link hits the API directly: `GET /<code>` looks the code up and replies `302 Found` with `Location: <longUrl>`. The browser follows it. The portal is not involved.

## Run
```bash
# backend (H2 in-memory, port 8088)
cd api/demo && ./mvnw spring-boot:run
# with MySQL instead:  DB_USERNAME=... DB_PASSWORD=... ./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql

# frontend (port 5173, proxies /api to 8088)
cd portal && npm install && npm run dev
```
Swagger UI: http://localhost:8088/swagger-ui.html · H2 console: http://localhost:8088/h2-console (JDBC URL `jdbc:h2:mem:urlshortener`)

## Endpoints
| Method | Path | Result |
|---|---|---|
| POST | `/api/short-urls` | 201 new link, 200 if the URL was already shortened, 400 invalid URL, 422 URL on our own domain |
| GET | `/api/short-urls/{code}` | 200 link details incl. click count, 404 unknown |
| GET | `/{code}` | 302 redirect to the long URL, 404 unknown |

## Design decisions
- **Random codes, not hashes or IDs**: hashes collide and IDs are guessable. Collisions are checked and retried (5 attempts).
- **302, not 301**: browsers cache 301 forever, which would hide clicks and make the target unchangeable.
- **Same long URL returns the same code.**
- `app.base-url` (env `APP_BASE_URL`) sets the host in returned short links; it must point at this API.
- The redirect endpoint skips the `/api` prefix and the JSON envelope on purpose, because browsers follow it directly.
- Recent links in the portal are stored in the browser's localStorage only.
