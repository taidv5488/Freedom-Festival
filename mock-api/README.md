# Festival Events Demo API

API mẫu cho sự kiện, thay cho API công việc To-Do trước đây. Dữ liệu demo nằm trong `events.json`.

## Chạy nhanh trên Windows

1. Cài Node.js 18 trở lên.
2. Mở terminal tại thư mục `mock-api`.
3. Chạy `npm install`, sau đó `npm start`.
4. Để cửa sổ server mở khi chạy app. Kiểm tra `http://localhost:3001/health` phải trả về `{"ok":true}`.

## Xem thử trong trình duyệt

- `http://localhost:3001/` — danh sách endpoint
- `http://localhost:3001/health` — kiểm tra server
- `http://localhost:3001/categories` — danh mục sự kiện
- `http://localhost:3001/events` — toàn bộ dữ liệu
- `http://localhost:3001/events?category=NBA` — lọc bóng rổ
- `http://localhost:3001/events?city=Hà%20Nội` — lọc theo thành phố
- `http://localhost:3001/events/nba-001` — chi tiết một sự kiện

Để xem dữ liệu này trong app trên Android Emulator, bật chuyển tiếp cổng một lần sau khi khởi động emulator: `adb reverse tcp:3001 tcp:3001`. App hiện dùng `http://127.0.0.1:3001` qua đường chuyển tiếp ADB.

Mỗi sự kiện có ảnh (`imageUrl`), ngày (`date`), giờ (`time`), địa điểm (`location`), nơi tổ chức (`venueName`), thành phố (`city`), giá vé và mô tả. Đây là dữ liệu demo để thử API, không phải lịch sự kiện trực tiếp.

App Android btT4 - Copy hiện vẫn có giao diện quản lý công việc nên chưa hiển thị các sự kiện. Mở `/events` trên trình duyệt để xem và thử API demo này.
