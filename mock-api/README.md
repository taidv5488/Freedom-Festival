# Freedom Festival Mock API

API Express dùng cho app TicketSave/Freedom Festival. Dữ liệu mẫu trong `events.json` có 23 sự kiện thuộc 9 danh mục. Đây là dữ liệu demo, không phải lịch sự kiện thật.

## Chạy trên Windows

Yêu cầu Node.js 18 trở lên. Mở Terminal tại thư mục `mock-api` rồi chạy:

```powershell
npm install
npm start
```

Giữ Terminal này mở. API mặc định chạy ở `http://localhost:3001`.

Để kết nối Android Emulator, mở emulator trước rồi trong Terminal thứ hai tại thư mục gốc dự án chạy:

```powershell
adb reverse tcp:3001 tcp:3001
```

Sau đó chạy app trong Android Studio. Nếu `adb` chưa nằm trong PATH, dùng Android Studio Terminal hoặc gọi `platform-tools/adb.exe` bằng đường dẫn đầy đủ.

## Endpoint

| Method | Endpoint | Chức năng |
| --- | --- | --- |
| GET | `/` | Tài liệu API và ví dụ |
| GET | `/health` | Trạng thái server và số sự kiện |
| GET | `/categories` | Danh mục kèm số sự kiện |
| GET | `/cities` | Thành phố và số sự kiện |
| GET | `/events` | Tìm kiếm, lọc, sắp xếp và phân trang sự kiện |
| GET | `/events/featured?limit=6` | Sự kiện nổi bật |
| GET | `/events/:id` | Thông tin sự kiện chi tiết |
| GET | `/events/:id/tickets` | Hạng vé và quyền lợi |
| POST | `/bookings` | Tạo lượt đặt vé giả lập |
| GET | `/bookings/:id` | Xem lượt đặt vé trong phiên server hiện tại |

### Ví dụ truy vấn

- `http://localhost:3001/events?category=concert`
- `http://localhost:3001/events?city=Hà%20Nội`
- `http://localhost:3001/events?query=acoustic&sort=rating`
- `http://localhost:3001/events?minPrice=100000&maxPrice=500000`
- `http://localhost:3001/events?dateFrom=2026-12-01&dateTo=2027-01-31&page=1&limit=5`
- `http://localhost:3001/events/football-001`
- `http://localhost:3001/events/football-001/tickets`

Các giá trị `sort` được hỗ trợ: `date`, `price-asc`, `price-desc`, `popular`, `rating`. Khi truyền `page` hoặc `limit`, API trả về `data` và `pagination`.

### Đặt vé giả lập

Gửi JSON tới `POST /bookings`:

```json
{
  "eventId": "football-001",
  "ticketTypeId": "standard",
  "quantity": 2
}
```

Booking chỉ được lưu trong bộ nhớ của server và mất khi server khởi động lại. API không xử lý thanh toán thật.

## Cấu trúc dữ liệu sự kiện

Mỗi sự kiện có danh mục, ngày giờ và múi giờ, địa điểm/toạ độ, ảnh, mô tả, điểm đánh giá, lượng vé đã bán/còn lại, nghệ sĩ hoặc đội tham gia, điểm nổi bật, độ tuổi, ngôn ngữ và các hạng vé kèm giá/quyền lợi.
