const express = require('express');
const fs = require('node:fs');
const path = require('node:path');

const app = express();
app.use(express.json({ limit: '256kb' }));

const PORT = Number(process.env.PORT || 3001);
const DATA_FILE = path.join(__dirname, 'events.json');

function readEvents() {
  return JSON.parse(fs.readFileSync(DATA_FILE, 'utf8'));
}

const categories = [
  { id: 'nba', name: '🏀 Thể thao (Bóng rổ NBA)', icon: '🏀' },
  { id: 'f1', name: '🏎️ Thể thao (Đua xe F1)', icon: '🏎️' },
  { id: 'cinema', name: '🎬 Rạp phim', icon: '🎬' },
  { id: 'music', name: '🎤 Ca sĩ & Âm nhạc', icon: '🎤' },
  { id: 'travel', name: '🧭 Du lịch (Tham quan)', icon: '🧭' }
];

app.get('/', (_req, res) => res.json({
  name: 'Festival Events Demo API',
  description: 'API demo sự kiện có ảnh, ngày giờ và địa điểm.',
  endpoints: ['/health', '/categories', '/events', '/events/:id'],
  examples: ['/categories', '/events', '/events?category=NBA', '/events?city=Hà%20Nội', '/events/nba-001']
}));

app.get('/health', (_req, res) => res.json({ ok: true }));
app.get('/categories', (_req, res) => res.json(categories));

app.get('/events', (req, res) => {
  const query = String(req.query.query || '').trim().toLocaleLowerCase();
  const category = String(req.query.category || '').trim().toLocaleLowerCase();
  const city = String(req.query.city || '').trim().toLocaleLowerCase();
  const events = readEvents().filter((event) => {
    const matchesCategory = !category || event.category.toLocaleLowerCase().includes(category);
    const matchesCity = !city || event.city.toLocaleLowerCase().includes(city) || event.location.toLocaleLowerCase().includes(city);
    const searchable = `${event.title} ${event.category} ${event.location} ${event.description}`.toLocaleLowerCase();
    return matchesCategory && matchesCity && (!query || searchable.includes(query));
  });
  return res.json(events);
});

app.get('/events/:id', (req, res) => {
  const event = readEvents().find((item) => item.id === req.params.id);
  if (!event) return res.status(404).json({ message: 'Không tìm thấy sự kiện.' });
  return res.json(event);
});

app.use((_req, res) => res.status(404).json({ message: 'Không tìm thấy endpoint. Mở / để xem danh sách API.' }));

app.use((error, _req, res, _next) => {
  if (error instanceof SyntaxError && 'body' in error) {
    return res.status(400).json({ message: 'JSON không hợp lệ.' });
  }
  console.error(error);
  return res.status(500).json({ message: 'Lỗi server.' });
});

app.listen(PORT, '0.0.0.0', () => {
  console.log(`Festival Events API chạy tại http://localhost:${PORT}`);
  console.log(`Xem dữ liệu sự kiện tại http://localhost:${PORT}/events`);
});
