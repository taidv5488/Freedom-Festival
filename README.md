# 🎟️ TicketSave - Passport To Live Events, Concerts & Sports

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-orange.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2F%20Material%203-blue.svg)](https://developer.android.com/jetpack/compose)
[![Firebase](https://img.shields.io/badge/Backend-Firebase%20Auth%20%2F%20Firestore-FFCA28.svg)](https://firebase.google.com)

**TicketSave** là ứng dụng di động Android hiện đại giúp tìm kiếm, săn vé điện tử, trải nghiệm các buổi Concert âm nhạc hoành tráng, giải đấu bóng đá (V-League, Premier League, La Liga), sự kiện thể thao F1, NBA và lễ hội giải trí đỉnh cao.

---

## ✨ Tính Năng Nổi Bật (Key Features)

1. 🎟️ **Khám Phá & Đề Xuất Sự Kiện Hot**:
   - Tự động gợi ý concert, lễ hội âm nhạc, giải bóng đá rực lửa theo vị trí GPS hoặc thành phố người dùng chọn (*Hà Nội, TP.HCM, Đà Nẵng...*).

2. 🗺️ **Bản Đồ Google Maps Tương Tác**:
   - Định vị chính xác vị trí sân vận động, nhà hát, trung tâm hội nghị. Tích hợp mở điều hướng trực tiếp trên ứng dụng Google Maps.

3. 🎫 **Ví Vé Điện Tử & Mã QR Check-In**:
   - Đặt vé siêu tốc với nhiều hạng vé (*Standard, VIP Silver, SVIP Gold*).
   - Tự động tạo mã **QR Code Check-in độc bản** cho mỗi đơn hàng để quét nhanh tại cổng soát vé.

4. 🗄️ **Cơ Sở Dữ Liệu Kép (SQLite Local + Firebase Cloud)**:
   - **Offline-First Persistence**: Lưu đơn vé đã mua và danh sách yêu thích xuống CSDL SQLite local (`ticketsave_local.db`) và SharedPreferences. Mở lại app không bao giờ bị mất dữ liệu!
   - **Firebase Cloud Firestore & Realtime DB**: Đồng bộ dữ liệu người dùng, vé đã đặt và vé yêu thích thời gian thực trên Đám mây.

5. 🔒 **Xác Thực Tài Khoản Chính Chủ & Google CredentialManager**:
   - Yêu cầu đăng ký/đăng nhập tài khoản chính chủ trước khi mua vé để đảm bảo an toàn & quyền lợi thành viên.
   - Hỗ trợ đăng nhập trực tiếp qua **Google CredentialManager API** liên kết tài khoản Gmail thực tế trên thiết bị.

6. ⏰ **Hẹn Giờ Nhắc Nhở Lịch Hệ Thống**:
   - Cài đặt báo thức/nhắc nhở trước giờ diễn ra sự kiện (*Trước 30 phút, 2 giờ, 1 ngày, 2 ngày*). Tích hợp Intent mở ứng dụng Lịch Android hệ thống.

7. ⭐ **Đánh Giá & Nhận Xét Từ Khán Giả**:
   - Đánh giá điểm sao (1 đến 5 sao) và viết nhận xét cảm nhận sau khi tham gia sự kiện. Đồng bộ nhận xét thời gian thực lên Firebase.

8. 📸 **Quản Lý Hồ Sơ & Đổi Avatar Bằng Camera**:
   - Chụp ảnh đại diện trực tiếp bằng Camera điện thoại hoặc chọn ảnh từ Thư viện máy. Chỉnh sửa địa chỉ nhận vé/quà và hiển thị vị trí trên bản đồ.

9. 🔔 **Thông Báo Đẩy FCM (Firebase Cloud Messaging)**:
   - Phát thông báo thời gian thực khi đặt vé thành công hoặc có cập nhật ưu đãi mới.

10. ⏰ **Tự Động Đăng Xuất Khi Quá Hạn 7 Ngày (Session Timeout)**:
    - Tự động kiểm tra thời gian không hoạt động, bảo vệ an toàn tài khoản nếu người dùng không mở app trong quá 7 ngày.

---

## 🛠️ Kiến Trúc & Công Nghệ (Tech Stack)

| Thành Phần | Công Nghệ / Thư Viện Sử Dụng |
| :--- | :--- |
| **Ngôn ngữ** | Kotlin 100% |
| **Giao diện UI** | Jetpack Compose + Material 3, Material Icons Extended |
| **Kiến trúc App** | MVVM (Model - View - ViewModel) + Repository Pattern |
| **CSDL Nội địa** | SQLite (`SQLiteOpenHelper`) + SharedPreferences |
| **CSDL Đám mây** | Firebase Auth, Cloud Firestore, Realtime Database |
| **Thông báo & Cloud** | Firebase Cloud Messaging (FCM) + Firebase Cloud Functions |
| **Bản đồ & Vị trí** | Google Maps Compose API v4.4.1 + Play Services Maps |
| **Kết nối REST API** | Retrofit 2 + Gson Converter + OkHttp 3 Logging Interceptor |
| **Mạng REST APIs** | OpenFootball Public API, API-Football V-League, Bandsintown API, Node.js Mock API |
| **Tải Ảnh** | Coil Compose v2.6.0 |

---

## 💻 Hướng Dẫn Cài Đặt & Chạy Dự Án (Setup Instructions)

### Yêu cầu hệ thống:
- Android Studio Ladybug / Jellyfish trở lên.
- Android SDK Min: 24 (Android 7.0) | Target: 37 (Android 15/16).
- Java Development Kit (JDK): 11 trở lên.

### Các bước khởi chạy:

1. **Clone Repository từ GitHub**:
   ```bash
   git clone https://github.com/taidv5488/Freedom-Festival.git
   cd Freedom-Festival
   ```

2. **Cấu hình Firebase (`google-services.json`)**:
   - Tệp `google-services.json` đã được đặt sẵn trong thư mục `app/google-services.json`.

3. **Chạy Node.js Mock API Server (Tùy chọn)**:
   ```bash
   cd mock-api
   npm install
   npm start
   ```
   Nếu chạy trên máy ảo Android Emulator hoặc thiết bị thật qua USB:
   ```bash
   adb reverse tcp:3001 tcp:3001
   ```

4. **Biên dịch & Chạy App**:
   - Mở dự án trong **Android Studio**.
   - Bấm **Sync Project with Gradle Files**.
   - Bấm **Run 'app' (Shift + F10)** để trải nghiệm ứng dụng trên Emulator hoặc Điện thoại Android thực tế.

---

## 📂 Cấu Trúc Thư Mục Dự Án (Project Structure)

```
TicketSave/
├── app/
│   ├── src/main/java/com/example/ticketsave/
│   │   ├── data/
│   │   │   ├── api/             # Retrofit Services & DTOs (ApiFootball, EventApi, PublicOpenApi...)
│   │   │   ├── db/              # CSDL Nội địa (LocalDatabaseManager) & CSDL Đám mây (FirebaseFirestoreManager)
│   │   │   ├── model/           # Data Models (Ticket, User, BookedTicket, TicketReview, Artist)
│   │   │   └── repository/      # TicketRepo, RealtimeDatabaseManager, SessionManager, UserPreferencesManager
│   │   ├── ui/
│   │   │   ├── screens/         # Jetpack Compose Screens (Home, Explore, Detail, MyTickets, Account, Login...)
│   │   │   └── theme/           # Color, Type, Theme Material 3
│   │   ├── utils/               # TicketNotificationHelper
│   │   ├── viewmodel/           # TicketViewModel (MVVM Central State Management)
│   │   └── MainActivity.kt      # Main Entry Point Activity & Navigation
│   ├── build.gradle.kts
│   └── google-services.json
├── mock-api/                    # Node.js Express Mock API Server
├── functions/                   # Firebase Cloud Functions JavaScript
└── README.md
```

---

## 🌐 Repository GitHub
- **GitHub Repository**: [https://github.com/taidv5488/Freedom-Festival.git](https://github.com/taidv5488/Freedom-Festival.git)
- **Nhánh chính**: `main`

---
*© 2025 TicketSave Platform. All rights reserved.*
