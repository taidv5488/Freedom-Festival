# Freedom Festival Events API

Node.js + Express server that combines external sources and serves one authenticated REST API to the Android app. The server reads keys from the ignored `local.properties` file; keep real keys there, not in Git.

## First run after cloning

Opening/syncing the Android project in Android Studio or starting the Node API creates `local.properties` from the tracked, safe `local.properties.example` if the local file is missing. It contains a local demo token and blank API key fields. Add your own provider keys to the generated local file to enable those providers.

## Start the server

```powershell
cd D:\androidstuido\Freedom-Festival\mock-api
npm install
npm start
```

For Android Emulator, `EVENT_API_URL` should be `http://10.0.2.2:3001`. For a physical Android device over USB, use `http://127.0.0.1:3001` and run `adb reverse tcp:3001 tcp:3001`.

## Endpoints

- `GET /health` — server health
- `GET /sources` — configured source status, without exposing keys
- `GET /categories` — event categories
- `GET /events?category=Bóng%20đá` — normalized catalog; supports `query`, `city`, `from`, `to`, `page`, and `limit`
- `GET /events/:id` — one event, schedule or place
- `GET /movies/upcoming?region=VN` — TMDb release catalog
- `GET /places?city=Hà%20Nội&radius=5000` — OpenTripMap points of interest

All data endpoints require `Authorization: Bearer <MOCK_API_TOKEN>`. `/` and `/health` are public diagnostics.

External provider responses are cached for 30 minutes so repeated app refreshes do not spend API quota on every screen load.

## Sources and data meaning

- TheSportsDB: sports schedules, team details and artwork (NBA, Formula 1 and selected football leagues).
- API-Football: optional; requires a valid `API_FOOTBALL_KEY`.
- Football-Data.org: optional free-tier football fixtures/results; requires a key in `FOOTBALL_DATA_KEY`. The default competition codes are configurable with `FOOTBALL_DATA_COMPETITIONS`.
- OpenLigaDB: current matchdays for the German 1st, 2nd and 3rd leagues; no key required. Please keep polling light; its official API documents a 60 requests/minute per-IP limit.
- TMDb: movie release details and artwork; this is not cinema showtime data.
- OpenTripMap: points of interest, coordinates and available images; this is not a scheduled tour feed.
- Ticketmaster: ticketed events when a valid key is configured.
- `BONGDA_THETHAO_API_KEY` needs its provider's base URL and API docs before the server can call it.

Get a Football-Data.org key from [its registration page](https://www.football-data.org/client/register), then put it in the ignored parent `local.properties` as `FOOTBALL_DATA_KEY=...`. Never commit a real key. Its free tier currently includes 12 competitions and basic fixtures, results and tables at 10 calls/minute; available competitions are listed on [the coverage page](https://www.football-data.org/coverage).

No ticket prices, sales counts, showtimes or tour schedules are invented. When the source does not provide a price, the app labels it as unavailable and disables booking.
