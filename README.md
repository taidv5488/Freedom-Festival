# Freedom Festival Events API

Node.js + Express server that combines external sources and serves one authenticated REST API to the Android app. The server reads keys from the parent project's ignored `local.properties`; keep that file private.

## Start

```powershell
cd D:\androidstuido\Freedom-Festival\mock-api
npm install
npm start
```

For Android Emulator, use `EVENT_API_URL=http://10.0.2.2:3001`. For a physical Android device over USB, use `http://127.0.0.1:3001` and run `adb reverse tcp:3001 tcp:3001`.

## Endpoints

- `GET /health` — server health
- `GET /sources` — configured source status, without exposing keys
- `GET /categories` — event categories
- `GET /events?category=Bóng%20đá` — normalized catalog; supports `query`, `city`, `from`, `to`, `page`, and `limit`
- `GET /events/:id` — one event/schedule/place
- `GET /movies/upcoming?region=VN` — TMDb release catalog
- `GET /places?city=Hà%20Nội&radius=5000` — OpenTripMap points of interest

All data endpoints require `Authorization: Bearer <MOCK_API_TOKEN>`. `/` and `/health` are public diagnostics.

## Sources and data meaning

- TheSportsDB: sports schedules, team details and artwork (NBA, Formula 1 and selected football leagues).
- API-Football: optional; requires a valid `API_FOOTBALL_KEY`.
- TMDb: movie release details and artwork; this is not cinema showtime data.
- OpenTripMap: points of interest, coordinates and available images; this is not a scheduled tour feed.
- Ticketmaster: ticketed events when a valid key is configured.
- `BONGDA_THETHAO_API_KEY` is stored locally; its provider URL and API docs are needed before the server can call it.

No ticket prices, sales counts, showtimes or tour schedules are invented. When the source does not provide a price, the app labels it as unavailable and disables booking.
