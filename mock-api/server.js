const express = require('express');
const fs = require('node:fs');
const path = require('node:path');

const app = express();
const PORT = Number(process.env.PORT || 3001);
const ROOT_DIR = path.resolve(__dirname, '..');
const CONFIG_FILE = path.join(ROOT_DIR, 'local.properties');
const CONFIG_TEMPLATE_FILE = path.join(ROOT_DIR, 'local.properties.example');
const CACHE_TTL_MS = 30 * 60 * 1000;
const cache = new Map();

function ensureLocalProperties() {
  if (!fs.existsSync(CONFIG_TEMPLATE_FILE)) return;
  const sdkPath = process.env.ANDROID_HOME || process.env.ANDROID_SDK_ROOT;
  const template = fs.readFileSync(CONFIG_TEMPLATE_FILE, 'utf8');
  if (!fs.existsSync(CONFIG_FILE)) {
    const sdkSetting = sdkPath ? `\nsdk.dir=${sdkPath.replace(/\\/g, '/')}` : '';
    fs.writeFileSync(CONFIG_FILE, `${template.trimEnd()}${sdkSetting}\n`, { flag: 'wx' });
    console.log('Created local.properties from local.properties.example. Add your own optional API keys there.');
    return;
  }
  const current = fs.readFileSync(CONFIG_FILE, 'utf8');
  const currentKeys = new Set(current.split(/\r?\n/).map((line) => line.match(/^\s*([^#!\s][^=:\s]*)\s*[=:]/)?.[1]).filter(Boolean));
  const missingDefaults = template.split(/\r?\n/).filter((line) => {
    const key = line.match(/^\s*([^#!\s][^=:\s]*)\s*[=:]/)?.[1];
    return key && !currentKeys.has(key);
  });
  if (missingDefaults.length) {
    fs.appendFileSync(CONFIG_FILE, `\n${missingDefaults.join('\n')}\n`);
    console.log('Added missing default API properties to local.properties; existing values were kept.');
  }
}

ensureLocalProperties();

function readLocalProperties() {
  const values = {};
  if (!fs.existsSync(CONFIG_FILE)) return values;
  for (const line of fs.readFileSync(CONFIG_FILE, 'utf8').split(/\r?\n/)) {
    const match = line.match(/^\s*([^#!\s][^=:\s]*)\s*[=:]\s*(.*)\s*$/);
    if (match) values[match[1]] = match[2].replace(/\\([:=])/g, '$1').trim();
  }
  return values;
}

function config(name, fallback = '') {
  const local = readLocalProperties()[name];
  return String(process.env[name] || local || fallback).trim();
}

function configuredSecret(name) {
  const value = config(name);
  return Boolean(value) && !/^(your_|YOUR_|replace[-_ ]?me|changeme)/i.test(value);
}

async function jsonRequest(url, options = {}, timeoutMs = 9000) {
  const response = await fetch(url, {
    ...options,
    signal: AbortSignal.timeout(timeoutMs),
    headers: { Accept: 'application/json', ...(options.headers || {}) }
  });
  if (!response.ok) throw new Error(`HTTP ${response.status} from ${new URL(url).host}`);
  return response.json();
}

async function cached(key, loader) {
  const entry = cache.get(key);
  if (entry && entry.expiresAt > Date.now()) return entry.value;
  const value = await loader();
  cache.set(key, { value, expiresAt: Date.now() + CACHE_TTL_MS });
  return value;
}

const competitions = [
  { id: 'nba', leagueId: '4387', category: 'Thể thao', sport: 'Basketball', league: 'NBA' },
  { id: 'f1', leagueId: '4370', category: 'Thể thao', sport: 'Motorsport', league: 'Formula 1' },
  { id: 'epl', leagueId: '4328', category: 'Bóng đá', sport: 'Soccer', league: 'English Premier League' },
  { id: 'laliga', leagueId: '4335', category: 'Bóng đá', sport: 'Soccer', league: 'Spanish La Liga' },
  { id: 'bundesliga', leagueId: '4331', category: 'Bóng đá', sport: 'Soccer', league: 'German Bundesliga' },
  { id: 'serie-a', leagueId: '4332', category: 'Bóng đá', sport: 'Soccer', league: 'Italian Serie A' },
  { id: 'ligue-1', leagueId: '4334', category: 'Bóng đá', sport: 'Soccer', league: 'French Ligue 1' },
  { id: 'ucl', leagueId: '4480', category: 'Bóng đá', sport: 'Soccer', league: 'UEFA Champions League' }
];

const categories = [
  { id: 'football', name: 'Bóng đá', kind: 'schedule', source: 'TheSportsDB', live: true },
  { id: 'nba', name: 'Thể thao (NBA)', kind: 'schedule', source: 'TheSportsDB', live: true },
  { id: 'f1', name: 'Thể thao (F1)', kind: 'schedule', source: 'TheSportsDB', live: true },
  { id: 'cinema', name: 'Rạp phim', kind: 'movie-releases', source: 'TMDb', live: true },
  { id: 'travel', name: 'Du lịch (địa điểm)', kind: 'places', source: 'OpenTripMap', live: true },
  { id: 'music', name: 'Ca sĩ & Âm nhạc', kind: 'ticketed-events', source: 'Ticketmaster', live: true }
];

function toSportsEvent(raw, competition) {
  const imageUrl = raw.strPoster || raw.strThumb || raw.strBanner || raw.strHomeTeamBadge || raw.strLeagueBadge || '';
  const title = raw.strEvent || [raw.strHomeTeam, raw.strAwayTeam].filter(Boolean).join(' vs ') || raw.strLeague || 'Sports event';
  return {
    id: `sportsdb-${raw.idEvent}`,
    externalId: String(raw.idEvent || ''),
    title,
    category: competition.category,
    sport: raw.strSport || competition.sport,
    league: raw.strLeague || competition.league,
    date: raw.dateEventLocal || raw.dateEvent || '',
    time: raw.strTimeLocal || raw.strTime || '',
    timezone: raw.strTimeLocal ? 'local source time' : 'source time',
    location: [raw.strVenue, raw.strCity, raw.strCountry].filter(Boolean).join(', '),
    venueName: raw.strVenue || '',
    city: raw.strCity || '',
    country: raw.strCountry || '',
    latitude: raw.strVenueLocation ? Number(raw.strVenueLocation.split(',')[0]) : null,
    longitude: raw.strVenueLocation ? Number(raw.strVenueLocation.split(',')[1]) : null,
    imageUrl,
    posterUrl: raw.strPoster || '',
    homeTeam: raw.strHomeTeam || '',
    awayTeam: raw.strAwayTeam || '',
    homeTeamImageUrl: raw.strHomeTeamBadge || '',
    awayTeamImageUrl: raw.strAwayTeamBadge || '',
    price: null,
    ticketStatus: 'schedule-only',
    description: raw.strDescriptionEN || `${raw.strLeague || competition.league} schedule from TheSportsDB. Ticket price and sale availability are not provided by this source.`,
    source: 'TheSportsDB',
    sourceUrl: `https://www.thesportsdb.com/event/${raw.idEvent}`
  };
}

async function fetchTheSportsDbEvents() {
  return cached('sportsdb:upcoming', async () => {
    const results = await Promise.allSettled(competitions.map(async (competition) => {
      const url = new URL(`https://www.thesportsdb.com/api/v1/json/123/eventsnextleague.php`);
      url.searchParams.set('id', competition.leagueId);
      const payload = await jsonRequest(url);
      return (payload.events || []).map((event) => toSportsEvent(event, competition));
    }));
    return results.flatMap((result) => result.status === 'fulfilled' ? result.value : []);
  });
}

async function fetchApiFootballEvents() {
  if (!configuredSecret('API_FOOTBALL_KEY')) return [];
  return cached('api-football:fixtures', async () => {
    const url = new URL('https://v3.football.api-sports.io/fixtures');
    url.searchParams.set('league', process.env.API_FOOTBALL_LEAGUE || '340');
    url.searchParams.set('season', process.env.API_FOOTBALL_SEASON || String(new Date().getFullYear()));
    url.searchParams.set('next', '20');
    const payload = await jsonRequest(url, { headers: { 'x-apisports-key': config('API_FOOTBALL_KEY') } });
    return (payload.response || []).map((item) => {
      const fixture = item.fixture || {};
      const home = item.teams?.home || {};
      const away = item.teams?.away || {};
      const league = item.league || {};
      const venue = fixture.venue || {};
      return {
        id: `api-football-${fixture.id}`,
        externalId: String(fixture.id || ''),
        title: `${home.name || 'Home'} vs ${away.name || 'Away'}`,
        category: 'Bóng đá', sport: 'Soccer', league: league.name || 'Football',
        date: fixture.date ? fixture.date.slice(0, 10) : '',
        time: fixture.date ? fixture.date.slice(11, 16) : '',
        location: [venue.name, venue.city, league.country].filter(Boolean).join(', '),
        venueName: venue.name || '', city: venue.city || '', country: league.country || '',
        latitude: venue.latitude ?? null, longitude: venue.longitude ?? null,
        imageUrl: home.logo || league.logo || '', posterUrl: '',
        homeTeam: home.name || '', awayTeam: away.name || '',
        homeTeamImageUrl: home.logo || '', awayTeamImageUrl: away.logo || '',
        price: null, ticketStatus: 'schedule-only',
        description: `${league.name || 'Football'} fixture from API-Football. Ticket price and sale availability are not provided by this source.`,
        source: 'API-Football', sourceUrl: 'https://www.api-football.com/'
      };
    });
  });
}

async function fetchFootballDataEvents() {
  if (!configuredSecret('FOOTBALL_DATA_KEY')) return [];
  return cached('football-data:matches', async () => {
    const url = new URL('https://api.football-data.org/v4/matches');
    url.searchParams.set('competitions', process.env.FOOTBALL_DATA_COMPETITIONS || 'CL,PL,BL1,SA,PD,FL1,DED,PPL');
    const today = new Date();
    const dateTo = new Date(today);
    dateTo.setUTCDate(dateTo.getUTCDate() + 31);
    url.searchParams.set('dateFrom', today.toISOString().slice(0, 10));
    url.searchParams.set('dateTo', dateTo.toISOString().slice(0, 10));
    const payload = await jsonRequest(url, {
      headers: { 'X-Auth-Token': config('FOOTBALL_DATA_KEY') }
    });
    return (payload.matches || []).map((match) => {
      const home = match.homeTeam || {};
      const away = match.awayTeam || {};
      const competition = match.competition || {};
      const utcDate = match.utcDate || '';
      return {
        id: `football-data-${match.id}`,
        externalId: String(match.id || ''),
        title: `${home.name || 'Home'} vs ${away.name || 'Away'}`,
        category: 'Bóng đá', sport: 'Soccer', league: competition.name || 'Football',
        date: utcDate.slice(0, 10), time: utcDate.slice(11, 16), timezone: 'UTC',
        location: match.venue || '', venueName: match.venue || '', city: '', country: competition.area?.name || '',
        latitude: null, longitude: null,
        imageUrl: home.crest || competition.emblem || '', posterUrl: '',
        homeTeam: home.name || '', awayTeam: away.name || '',
        homeTeamImageUrl: home.crest || '', awayTeamImageUrl: away.crest || '',
        status: match.status || '',
        score: match.score?.fullTime ? `${match.score.fullTime.home ?? ''}-${match.score.fullTime.away ?? ''}` : '',
        price: null, ticketStatus: 'schedule-only',
        description: `Football data provided by the Football-Data.org API. ${competition.name || 'Football'} fixture. Ticket price and sale availability are not provided by this source.`,
        source: 'Football-Data.org', sourceUrl: 'https://www.football-data.org/'
      };
    });
  });
}

async function fetchOpenLigaDbEvents() {
  return cached('openligadb:bundesliga', async () => {
    const leagues = [
      { shortcut: 'bl1', name: 'Bundesliga' },
      { shortcut: 'bl2', name: '2. Bundesliga' },
      { shortcut: 'bl3', name: '3. Liga' }
    ];
    const results = await Promise.allSettled(leagues.map(async (league) => {
      const payload = await jsonRequest(`https://api.openligadb.de/getmatchdata/${league.shortcut}`);
      return (payload || []).map((match) => {
        const home = match.team1 || {};
        const away = match.team2 || {};
        const dateTime = match.matchDateTimeUTC || match.matchDateTime || '';
        const score = (match.matchResults || []).find((result) => result.resultTypeID === 2) || (match.matchResults || [])[0];
        return {
          id: `openligadb-${match.matchID}`,
          externalId: String(match.matchID || ''),
          title: `${home.teamName || 'Home'} vs ${away.teamName || 'Away'}`,
          category: 'Bóng đá', sport: 'Soccer', league: match.leagueName || league.name,
          date: dateTime.slice(0, 10), time: dateTime.slice(11, 16),
          location: match.location?.locationCity || '', venueName: match.location?.locationStadium || '',
          city: match.location?.locationCity || '', country: 'Germany',
          latitude: null, longitude: null,
          imageUrl: home.teamIconUrl || '', posterUrl: '',
          homeTeam: home.teamName || '', awayTeam: away.teamName || '',
          homeTeamImageUrl: home.teamIconUrl || '', awayTeamImageUrl: away.teamIconUrl || '',
          status: match.matchIsFinished ? 'FINISHED' : 'SCHEDULED',
          score: score ? `${score.pointsTeam1 ?? ''}-${score.pointsTeam2 ?? ''}` : '',
          price: null, ticketStatus: 'schedule-only',
          description: `${match.leagueName || league.name} match data from OpenLigaDB. Ticket price and sale availability are not provided by this source.`,
          source: 'OpenLigaDB', sourceUrl: `https://www.openligadb.de/`
        };
      });
    }));
    return results.flatMap((result) => result.status === 'fulfilled' ? result.value : []);
  });
}

async function fetchTicketmasterEvents() {
  if (!configuredSecret('TICKETMASTER_API_KEY')) return [];
  return cached('ticketmaster:events', async () => {
    const url = new URL('https://app.ticketmaster.com/discovery/v2/events.json');
    url.searchParams.set('apikey', config('TICKETMASTER_API_KEY'));
    url.searchParams.set('countryCode', 'VN');
    url.searchParams.set('size', '50');
    const payload = await jsonRequest(url);
    const list = payload._embedded?.events || [];
    return list.map((event) => {
      const venue = event._embedded?.venues?.[0] || {};
      const dateTime = event.dates?.start?.dateTime || '';
      const classification = event.classifications?.[0]?.segment?.name || 'Sự kiện';
      return {
        id: `ticketmaster-${event.id}`, externalId: String(event.id), title: event.name || 'Event',
        category: classification, sport: '', league: '',
        date: event.dates?.start?.localDate || dateTime.slice(0, 10),
        time: event.dates?.start?.localTime || dateTime.slice(11, 16),
        location: [venue.name, venue.city?.name, venue.country?.name].filter(Boolean).join(', '),
        venueName: venue.name || '', city: venue.city?.name || '', country: venue.country?.name || '',
        latitude: venue.location?.latitude ? Number(venue.location.latitude) : null,
        longitude: venue.location?.longitude ? Number(venue.location.longitude) : null,
        imageUrl: event.images?.find((image) => image.ratio === '16_9')?.url || event.images?.[0]?.url || '',
        posterUrl: event.images?.[0]?.url || '', homeTeam: '', awayTeam: '',
        price: event.priceRanges?.[0]?.min ?? null,
        currency: event.priceRanges?.[0]?.currency || '',
        ticketStatus: event.dates?.status?.code || 'onsale',
        description: event.info || event.pleaseNote || '',
        source: 'Ticketmaster Discovery API', sourceUrl: event.url || ''
      };
    });
  });
}

async function fetchEvents() {
  const results = await Promise.allSettled([
    fetchTheSportsDbEvents(), fetchApiFootballEvents(), fetchFootballDataEvents(),
    fetchOpenLigaDbEvents(), fetchTicketmasterEvents()
  ]);
  return results.flatMap((result) => result.status === 'fulfilled' ? result.value : []);
}

async function fetchPlacesAsEvents(city = 'Hanoi') {
  const places = await fetchPlaces(city);
  return places.map((place) => ({
    id: place.id,
    externalId: place.externalId,
    title: place.name,
    category: 'Du lịch',
    sport: '', league: '', date: '', time: '',
    location: [place.address?.road, place.address?.suburb, place.city, place.country].filter(Boolean).join(', ') || place.city,
    venueName: place.name, city: place.city, country: place.country,
    latitude: place.latitude, longitude: place.longitude,
    imageUrl: place.imageUrl, posterUrl: place.imageUrl,
    price: null, ticketStatus: 'place-info',
    description: place.description || 'Điểm tham quan từ OpenTripMap. Không bao gồm lịch tour hoặc giá vé.',
    source: place.source, sourceUrl: place.sourceUrl, dataType: place.dataType
  }));
}

async function getCatalogEvents(params) {
  const category = String(params.category || '').trim().toLocaleLowerCase();
  const includeMovies = !category || category.includes('phim') || category.includes('movie') || category === 'cinema';
  const includePlaces = !category || category.includes('du lịch') || category.includes('place') || category === 'travel';
  const includeSports = !category || ['bóng đá', 'football', 'soccer', 'thể thao', 'nba', 'f1', 'basketball', 'motorsport'].some((term) => category.includes(term));
  const includeTicketmaster = !category || category.includes('music') || category.includes('âm nhạc') || category.includes('ca sĩ') || category.includes('sự kiện') || category.includes('concert');
  const tasks = [
    includeSports || includeTicketmaster ? fetchEvents() : Promise.resolve([]),
    includeMovies ? fetchUpcomingMovies(String(params.region || 'VN')) : Promise.resolve([]),
    includePlaces ? fetchPlacesAsEvents(String(params.city || 'Hanoi')) : Promise.resolve([])
  ];
  const settled = await Promise.allSettled(tasks);
  return settled.flatMap((result) => result.status === 'fulfilled' ? result.value : []);
}

function filterEvents(events, params) {
  const query = String(params.query || '').trim().toLocaleLowerCase();
  const category = String(params.category || '').trim().toLocaleLowerCase();
  const city = String(params.city || '').trim().toLocaleLowerCase();
  const source = String(params.source || '').trim().toLocaleLowerCase();
  const from = String(params.from || '');
  const to = String(params.to || '');
  return events.filter((event) => {
    const searchable = `${event.title} ${event.category} ${event.sport} ${event.league} ${event.location} ${event.description}`.toLocaleLowerCase();
    const itemCategory = `${event.category} ${event.sport} ${event.league} ${event.dataType || ''}`.toLocaleLowerCase();
    const categoryMatches = !category || itemCategory.includes(category) ||
      (category.includes('nba') && itemCategory.includes('nba')) ||
      (category.includes('f1') && itemCategory.includes('formula 1')) ||
      (category.includes('âm nhạc') && itemCategory.includes('music')) ||
      (category.includes('ca sĩ') && itemCategory.includes('music')) ||
      (category.includes('du lịch') && itemCategory.includes('place')) ||
      (category.includes('rạp phim') && itemCategory.includes('movie'));
    return (!query || searchable.includes(query)) && categoryMatches &&
      (!city || `${event.city} ${event.location} ${event.country}`.toLocaleLowerCase().includes(city)) &&
      (!source || event.source.toLocaleLowerCase().includes(source)) &&
      (!from || !event.date || event.date >= from) && (!to || !event.date || event.date <= to);
  }).sort((a, b) => `${a.date} ${a.time}`.localeCompare(`${b.date} ${b.time}`));
}

async function fetchUpcomingMovies(region = 'VN') {
  if (!configuredSecret('TMDB_API_KEY')) throw new Error('TMDB_API_KEY is missing');
  const normalizedRegion = /^[A-Z]{2}$/.test(region) ? region : 'VN';
  return cached(`tmdb:upcoming:${normalizedRegion}`, async () => {
    const url = new URL('https://api.themoviedb.org/3/movie/upcoming');
    url.searchParams.set('api_key', config('TMDB_API_KEY'));
    url.searchParams.set('region', normalizedRegion);
    url.searchParams.set('language', 'vi-VN');
    url.searchParams.set('page', '1');
    const payload = await jsonRequest(url);
    return (payload.results || []).map((movie) => ({
      id: `tmdb-${movie.id}`,
      externalId: String(movie.id),
      title: movie.title || movie.original_title || 'Movie',
      originalTitle: movie.original_title || '',
      category: 'Rạp phim',
      date: movie.release_date || '',
      time: '',
      location: 'Ngày phát hành; chưa có dữ liệu rạp/suất chiếu',
      venueName: '', city: '', country: normalizedRegion,
      latitude: null, longitude: null,
      imageUrl: movie.poster_path ? `https://image.tmdb.org/t/p/w500${movie.poster_path}` : '',
      backdropUrl: movie.backdrop_path ? `https://image.tmdb.org/t/p/w1280${movie.backdrop_path}` : '',
      price: null,
      description: movie.overview || '',
      rating: movie.vote_average ?? null,
      source: 'TMDb',
      sourceUrl: `https://www.themoviedb.org/movie/${movie.id}`,
      dataType: 'movie-release-not-showtime'
    }));
  });
}

const knownCities = {
  hanoi: 'Hanoi', 'ha noi': 'Hanoi', 'hà nội': 'Hanoi',
  'ho chi minh': 'Ho Chi Minh City', 'hồ chí minh': 'Ho Chi Minh City', hcm: 'Ho Chi Minh City', tphcm: 'Ho Chi Minh City',
  danang: 'Da Nang', 'da nang': 'Da Nang', 'đà nẵng': 'Da Nang'
};

async function fetchPlaces(city = 'Hanoi', radius = 5000) {
  if (!configuredSecret('OPENTRIPMAP_API_KEY')) throw new Error('OPENTRIPMAP_API_KEY is missing');
  const requestedCity = String(city || 'Hanoi').trim();
  const normalizedCity = knownCities[requestedCity.toLocaleLowerCase()] || requestedCity;
  const safeRadius = Math.max(500, Math.min(Number(radius) || 5000, 20000));
  return cached(`opentripmap:places:${normalizedCity}:${safeRadius}`, async () => {
    const apiKey = config('OPENTRIPMAP_API_KEY');
    const geoUrl = new URL('https://api.opentripmap.com/0.1/en/places/geoname');
    geoUrl.searchParams.set('name', normalizedCity);
    geoUrl.searchParams.set('apikey', apiKey);
    const geo = await jsonRequest(geoUrl);
    if (geo.status && geo.status !== 'OK') return [];

    const radiusUrl = new URL('https://api.opentripmap.com/0.1/en/places/radius');
    radiusUrl.searchParams.set('radius', String(safeRadius));
    radiusUrl.searchParams.set('lon', String(geo.lon));
    radiusUrl.searchParams.set('lat', String(geo.lat));
    radiusUrl.searchParams.set('rate', '2');
    radiusUrl.searchParams.set('format', 'json');
    radiusUrl.searchParams.set('limit', '15');
    radiusUrl.searchParams.set('apikey', apiKey);
    const nearby = await jsonRequest(radiusUrl);
    const details = await Promise.allSettled((nearby || []).slice(0, 10).map(async (place) => {
      if (!place.xid) return null;
      const detailUrl = new URL(`https://api.opentripmap.com/0.1/en/places/xid/${encodeURIComponent(place.xid)}`);
      detailUrl.searchParams.set('apikey', apiKey);
      return jsonRequest(detailUrl);
    }));
    return details.flatMap((result, index) => {
      if (result.status !== 'fulfilled' || !result.value) return [];
      const detail = result.value;
      const point = detail.point || nearby[index]?.point || {};
      const imageUrl = detail.preview?.source || detail.wikipedia_extracts?.thumbnail || '';
      return [{
        id: `opentripmap-${detail.xid || nearby[index]?.xid}`,
        externalId: detail.xid || nearby[index]?.xid || '',
        name: detail.name || nearby[index]?.name || '',
        kinds: detail.kinds || nearby[index]?.kinds || '',
        city: geo.name || normalizedCity,
        country: geo.country || '',
        latitude: point.lat ?? null,
        longitude: point.lon ?? null,
        address: detail.address || {},
        imageUrl,
        description: detail.wikipedia_extracts?.text || detail.info?.descr || '',
        source: 'OpenTripMap',
        sourceUrl: detail.otm || `https://opentripmap.com/en/card/${detail.xid || ''}`,
        dataType: 'place-not-scheduled-tour'
      }];
    });
  });
}

function sourceStatus() {
  return [
    { id: 'thesportsdb', name: 'TheSportsDB', configured: true, data: 'upcoming sports schedules and artwork' },
    { id: 'api-football', name: 'API-Football', configured: configuredSecret('API_FOOTBALL_KEY'), note: configuredSecret('API_FOOTBALL_KEY') ? '' : 'Add a valid API_FOOTBALL_KEY to enable.' },
    { id: 'football-data', name: 'Football-Data.org', configured: configuredSecret('FOOTBALL_DATA_KEY'), note: configuredSecret('FOOTBALL_DATA_KEY') ? '' : 'Free key required; add FOOTBALL_DATA_KEY to local.properties.' },
    { id: 'openligadb', name: 'OpenLigaDB', configured: true, data: 'current matchdays for German 1st, 2nd and 3rd leagues; no key required' },
    { id: 'tmdb', name: 'TMDb', configured: configuredSecret('TMDB_API_KEY'), data: 'movie release catalog; not cinema showtimes' },
    { id: 'opentripmap', name: 'OpenTripMap', configured: configuredSecret('OPENTRIPMAP_API_KEY'), data: 'points of interest; not scheduled tours' },
    { id: 'ticketmaster', name: 'Ticketmaster Discovery', configured: configuredSecret('TICKETMASTER_API_KEY'), note: configuredSecret('TICKETMASTER_API_KEY') ? '' : 'No key configured; ticketed events are unavailable.' },
    { id: 'bongda-thethao', name: 'BONGDA_THETHAO', configured: configuredSecret('BONGDA_THETHAO_API_KEY'), enabled: false, note: 'Key is stored locally; a provider base URL / API documentation is needed before it can be called.' }
  ];
}

app.get('/', (_req, res) => res.json({
  name: 'Freedom Festival Events API',
  description: 'Server proxy for sports schedules, upcoming movie releases and travel points of interest.',
  endpoints: {
    health: '/health', sources: '/sources', categories: '/categories',
    events: '/events?category=Bóng%20đá&from=2026-12-01&to=2026-12-31',
    eventDetails: '/events/:id', movies: '/movies/upcoming?region=VN',
    places: '/places?city=Hà%20Nội&radius=5000'
  },
  honesty: ['Sports entries are schedules, not ticket listings.', 'Movie entries are release dates, not cinema showtimes.', 'Places are attractions, not scheduled tours.']
}));

app.get('/health', (_req, res) => res.json({ ok: true, name: 'Freedom Festival Events API' }));
app.use((req, res, next) => {
  if (req.path === '/' || req.path === '/health' || req.path === '/sources') return next();
  const expected = config('MOCK_API_TOKEN', 'freedom-festival-demo-token');
  if (!expected) return res.status(503).json({ message: 'MOCK_API_TOKEN is missing from local.properties.' });
  if (req.get('authorization') !== `Bearer ${expected}` && req.get('x-api-token') !== expected) {
    return res.status(401).json({ message: 'unauthorized' });
  }
  return next();
});
app.get('/sources', (_req, res) => res.json(sourceStatus()));
app.get('/categories', (_req, res) => res.json(categories.map((category) => ({
  ...category,
  configured: sourceStatus().find((source) => source.name === category.source)?.configured ?? true
}))));

app.get('/events', async (req, res, next) => {
  try {
    const events = filterEvents(await getCatalogEvents(req.query), req.query);
    const requestedPage = Math.max(1, Number.parseInt(req.query.page, 10) || 1);
    const limit = Math.max(1, Math.min(Number.parseInt(req.query.limit, 10) || 50, 100));
    const start = (requestedPage - 1) * limit;
    res.json({
      data: events.slice(start, start + limit),
      pagination: { page: requestedPage, limit, total: events.length, totalPages: Math.ceil(events.length / limit) },
      sources: [...new Set(events.map((event) => event.source))]
    });
  } catch (error) { next(error); }
});

app.get('/events/:id', async (req, res, next) => {
  try {
    const event = (await getCatalogEvents(req.query)).find((item) => item.id === req.params.id);
    if (!event) return res.status(404).json({ message: 'Không tìm thấy sự kiện trong các nguồn đang bật.' });
    return res.json(event);
  } catch (error) { next(error); }
});

app.get('/movies/upcoming', async (req, res, next) => {
  try {
    const movies = await fetchUpcomingMovies(String(req.query.region || 'VN'));
    res.json({ data: movies, source: 'TMDb', dataType: 'movie-release-not-showtime', total: movies.length });
  } catch (error) { next(error); }
});

app.get('/places', async (req, res, next) => {
  try {
    const places = await fetchPlaces(String(req.query.city || 'Hanoi'), req.query.radius);
    res.json({ data: places, source: 'OpenTripMap', dataType: 'place-not-scheduled-tour', total: places.length });
  } catch (error) { next(error); }
});

app.use((_req, res) => res.status(404).json({ message: 'Không có endpoint này. Mở / để xem hướng dẫn.' }));

app.use((error, _req, res, _next) => {
  console.error(`[API] ${error.message}`);
  const status = /_KEY is missing/.test(error.message) ? 503 : 502;
  res.status(status).json({ message: error.message, sourceStatus: sourceStatus() });
});

app.listen(PORT, '0.0.0.0', () => {
  console.log(`Freedom Festival Events API chạy tại http://localhost:${PORT}`);
  console.log(`Nguồn API đã cấu hình: ${sourceStatus().filter((source) => source.configured).map((source) => source.name).join(', ')}`);
});
