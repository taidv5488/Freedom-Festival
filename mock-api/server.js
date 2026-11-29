const express = require('express');
const fs = require('node:fs');
const path = require('node:path');
const { randomUUID } = require('node:crypto');

const app = express();
app.use(express.json({ limit: '256kb' }));
app.use((_req, res, next) => {
  res.setHeader('Access-Control-Allow-Origin', '*');
  res.setHeader('Access-Control-Allow-Methods', 'GET,POST,OPTIONS');
  res.setHeader('Access-Control-Allow-Headers', 'Content-Type');
  if (_req.method === 'OPTIONS') return res.sendStatus(204);
  next();
});

const PORT = Number(process.env.PORT || 3001);
const DATA_FILE = path.join(__dirname, 'events.json');
const bookings = new Map();

const categories = [
  { id: 'singer', name: 'Ca sĩ', icon: '🎤' },
  { id: 'football', name: 'Bóng đá', icon: '⚽' },
  { id: 'concert', name: 'Concert', icon: '🎵' },
  { id: 'festival', name: 'Lễ hội', icon: '🎉' },
  { id: 'comedy', name: 'Hài kịch', icon: '🎭' },
  { id: 'exhibition', name: 'Triển lãm', icon: '🖼️' },
  { id: 'travel', name: 'Du lịch', icon: '🏕️' },
  { id: 'cinema', name: 'Rạp phim', icon: '🎬' },
  { id: 'sports', name: 'Thể thao', icon: '🏟️' }
];

function readEvents() {
  return JSON.parse(fs.readFileSync(DATA_FILE, 'utf8'));
}

function normalize(value) {
  return String(value || '')
    .toLocaleLowerCase('vi')
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/đ/g, 'd')
    .replace(/[^a-z0-9]+/g, ' ')
    .trim();
}

function matchesCategory(event, requested) {
  if (!requested) return true;
  const wanted = normalize(requested);
  if (wanted === 'am nhac') return event.categoryId === 'singer' || event.categoryId === 'concert';
  const category = categories.find((item) => item.id === requested || normalize(item.name) === wanted);
  return event.categoryId === requested || (category && event.categoryId === category.id) ||
    normalize(event.category).includes(wanted) || normalize(event.categoryId).includes(wanted);
}

function findEvent(id) {
  return readEvents().find((event) => event.id === id);
}

function eventSummary(event) {
  const { id, title, categoryId, category, date, time, city, venueName, imageUrl, price, currency, rating, ticketStatus, isFeatured } = event;
  return { id, title, categoryId, category, date, time, city, venueName, imageUrl, price, currency, rating, ticketStatus, isFeatured };
}

app.get('/', (_req, res) => res.json({
  name: 'Freedom Festival Events API',
  version: '2.0.0',
  description: 'API demo sự kiện, địa điểm, hạng vé và đặt vé giả lập.',
  endpoints: {
    health: 'GET /health',
    categories: 'GET /categories',
    cities: 'GET /cities',
    events: 'GET /events',
    featured: 'GET /events/featured',
    eventDetail: 'GET /events/:id',
    eventTickets: 'GET /events/:id/tickets',
    createBooking: 'POST /bookings',
    bookingDetail: 'GET /bookings/:id'
  },
  eventFilters: ['category', 'city', 'query', 'dateFrom', 'dateTo', 'minPrice', 'maxPrice', 'status', 'sort', 'page', 'limit'],
  examples: [
    '/categories', '/cities', '/events?category=concert', '/events?city=Hà%20Nội',
    '/events?query=acoustic&sort=rating', '/events?minPrice=100000&maxPrice=500000',
    '/events?dateFrom=2026-12-01&dateTo=2027-01-31&page=1&limit=5',
    '/events/football-001', '/events/football-001/tickets', '/events/featured?limit=6'
  ]
}));

app.get('/health', (_req, res) => res.json({ ok: true, service: 'freedom-festival-mock-api', eventCount: readEvents().length }));

app.get('/categories', (_req, res) => {
  const events = readEvents();
  res.json(categories.map((category) => ({
    ...category,
    eventCount: events.filter((event) => event.categoryId === category.id).length
  })));
});

app.get('/cities', (_req, res) => {
  const events = readEvents();
  const cities = [...new Set(events.map((event) => event.city))].sort((a, b) => a.localeCompare(b, 'vi'));
  res.json(cities.map((name) => ({ name, eventCount: events.filter((event) => event.city === name).length })));
});

app.get('/events/featured', (req, res) => {
  const limit = Math.min(Math.max(Number.parseInt(req.query.limit, 10) || 6, 1), 20);
  res.json(readEvents().filter((event) => event.isFeatured).slice(0, limit).map(eventSummary));
});

app.get('/events', (req, res) => {
  const query = normalize(req.query.query);
  const city = normalize(req.query.city);
  const status = normalize(req.query.status);
  const minPrice = req.query.minPrice === undefined ? null : Number(req.query.minPrice);
  const maxPrice = req.query.maxPrice === undefined ? null : Number(req.query.maxPrice);

  if ((minPrice !== null && (!Number.isFinite(minPrice) || minPrice < 0)) ||
      (maxPrice !== null && (!Number.isFinite(maxPrice) || maxPrice < 0))) {
    return res.status(400).json({ message: 'minPrice và maxPrice phải là số không âm.' });
  }
  if (req.query.dateFrom && Number.isNaN(Date.parse(req.query.dateFrom))) {
    return res.status(400).json({ message: 'dateFrom không đúng định dạng ngày.' });
  }
  if (req.query.dateTo && Number.isNaN(Date.parse(req.query.dateTo))) {
    return res.status(400).json({ message: 'dateTo không đúng định dạng ngày.' });
  }

  let events = readEvents().filter((event) => {
    const searchable = normalize([
      event.title, event.category, event.city, event.location, event.venueName,
      event.description, event.organizer, ...(event.lineup || []), ...(event.tags || [])
    ].join(' '));
    return matchesCategory(event, req.query.category) &&
      (!city || normalize(event.city).includes(city) || normalize(event.location).includes(city)) &&
      (!query || searchable.includes(query)) &&
      (!req.query.dateFrom || event.date >= req.query.dateFrom) &&
      (!req.query.dateTo || event.date <= req.query.dateTo) &&
      (minPrice === null || event.price >= minPrice) &&
      (maxPrice === null || event.price <= maxPrice) &&
      (!status || normalize(event.ticketStatus) === status);
  });

  const sorters = {
    date: (a, b) => a.date.localeCompare(b.date) || a.time.localeCompare(b.time),
    'price-asc': (a, b) => a.price - b.price,
    'price-desc': (a, b) => b.price - a.price,
    popular: (a, b) => b.soldCount - a.soldCount,
    rating: (a, b) => b.rating - a.rating
  };
  const sort = req.query.sort || 'date';
  if (!sorters[sort]) return res.status(400).json({ message: 'sort phải là date, price-asc, price-desc, popular hoặc rating.' });
  events.sort(sorters[sort]);

  const total = events.length;
  const isPaginated = req.query.page !== undefined || req.query.limit !== undefined;
  if (!isPaginated) return res.json(events);

  const page = Math.max(Number.parseInt(req.query.page, 10) || 1, 1);
  const limit = Math.min(Math.max(Number.parseInt(req.query.limit, 10) || 10, 1), 100);
  const pages = Math.ceil(total / limit);
  events = events.slice((page - 1) * limit, page * limit);
  return res.json({ data: events, pagination: { page, limit, total, pages, hasNext: page < pages, hasPrevious: page > 1 } });
});

app.get('/events/:id/tickets', (req, res) => {
  const event = findEvent(req.params.id);
  if (!event) return res.status(404).json({ message: 'Không tìm thấy sự kiện.' });
  res.json({ eventId: event.id, currency: event.currency, ticketStatus: event.ticketStatus, ticketTypes: event.ticketTypes });
});

app.get('/events/:id', (req, res) => {
  const event = findEvent(req.params.id);
  if (!event) return res.status(404).json({ message: 'Không tìm thấy sự kiện.' });
  res.json(event);
});

app.post('/bookings', (req, res) => {
  const { eventId, ticketTypeId, quantity } = req.body || {};
  const count = Number(quantity);
  if (!eventId || !ticketTypeId || !Number.isInteger(count) || count < 1 || count > 8) {
    return res.status(400).json({ message: 'Cần eventId, ticketTypeId và quantity từ 1 đến 8.' });
  }
  const event = findEvent(eventId);
  if (!event) return res.status(404).json({ message: 'Không tìm thấy sự kiện.' });
  const ticketType = event.ticketTypes.find((ticket) => ticket.id === ticketTypeId);
  if (!ticketType) return res.status(404).json({ message: 'Không tìm thấy hạng vé.' });
  if (event.remainingTickets < count) return res.status(409).json({ message: 'Không đủ vé cho số lượng yêu cầu.' });

  const booking = {
    id: 'BK-' + randomUUID().slice(0, 8).toUpperCase(),
    eventId: event.id,
    eventTitle: event.title,
    ticketTypeId: ticketType.id,
    ticketType: ticketType.name,
    quantity: count,
    unitPrice: ticketType.price,
    totalPrice: ticketType.price * count,
    currency: event.currency,
    status: 'confirmed',
    createdAt: new Date().toISOString(),
    qrCodeData: 'FREEDOM-FESTIVAL:' + event.id + ':' + randomUUID()
  };
  bookings.set(booking.id, booking);
  res.status(201).json(booking);
});

app.get('/bookings/:id', (req, res) => {
  const booking = bookings.get(req.params.id);
  if (!booking) return res.status(404).json({ message: 'Không tìm thấy lượt đặt vé.' });
  res.json(booking);
});

app.use((_req, res) => res.status(404).json({ message: 'Không tìm thấy endpoint. Mở / để xem danh sách API.' }));

app.use((error, _req, res, _next) => {
  if (error instanceof SyntaxError && 'body' in error) return res.status(400).json({ message: 'JSON không hợp lệ.' });
  console.error(error);
  return res.status(500).json({ message: 'Lỗi server.' });
});

app.listen(PORT, '0.0.0.0', () => {
  console.log('Freedom Festival API chạy tại http://localhost:' + PORT);
  console.log('Mở http://localhost:' + PORT + '/ để xem endpoint và ví dụ.');
});
