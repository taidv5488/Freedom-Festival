# 🎟️ TicketSave - Passport To Live Events, Concerts & Sports

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-orange.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2F%20Material%203-blue.svg)](https://developer.android.com/jetpack/compose)
[![Firebase](https://img.shields.io/badge/Backend-Firebase%20Auth%20%2F%20Firestore-FFCA28.svg)](https://firebase.google.com)

**TicketSave** là ứng dụng di động Android hiện đại giúp tìm kiếm, săn vé điện tử, trải nghiệm các buổi Concert âm nhạc hoành tráng, giải đấu bóng đá (V-League, Premier League, La Liga), sự kiện thể thao F1, NBA và lễ hội giải trí đỉnh cao.

---

## 🏛️ Cấu Trúc Kiến Trúc MVVM (Model - View - ViewModel)

Ứng dụng **TicketSave** áp dụng chuẩn kiến trúc chính thức từ Google Android: **MVVM (Model - View - ViewModel) kết hợp với Repository Pattern**, tách biệt hoàn toàn giữa giao diện người dùng (UI) và logic xử lý dữ liệu (Business Logic).

```
+-----------------------------------------------------------------------+
|                            VIEW (UI LAYER)                            |
|  [HomeScreen]  [DetailScreen]  [MyTicketsScreen]  [AccountScreen]...  |
|                         (Jetpack Compose UI)                          |
+-----------------------------------------------------------------------+
                                  │  ▲
              Lắng nghe StateFlow │  │ Gọi hàm sự kiện (Events)
                                  ▼  │
+-----------------------------------------------------------------------+
|                           VIEWMODEL LAYER                             |
|                           [TicketViewModel]                           |
|       (Quản lý StateFlow: tickets, bookedTickets, user, favorites)    |
+-----------------------------------------------------------------------+
                                  │  ▲
               Đọc/Ghi dữ liệu    │  │ Trả về kết quả
                                  ▼  │
+-----------------------------------------------------------------------+
|                          REPOSITORY LAYER                             |
|                             [TicketRepo]                              |
|           (Single Source of Truth - Đồng bộ dữ liệu 2 chiều)          |
+-----------------------------------------------------------------------+
        │                           │                           │
        ▼                           ▼                           ▼
+---------------+         +-------------------+       +--------------------+
|  REST APIs    |         | LOCAL DATABASE    |       | FIREBASE CLOUD     |
| - OpenFootball|         | - SQLite Local DB |       | - Cloud Firestore  |
| - API-Football|         | - UserPreferences |       | - Realtime DB      |
| - Mock Server |         |   (SharedPreferences)     | - Auth & Messaging |
+---------------+         +-------------------+       +--------------------+
```

### 🔍 Chi Tiết Thành Phần Kiến Trúc MVVM:

1. **MODEL LAYER (`data/model/` & `data/api/`)**:
   - Biểu diễn cấu trúc dữ liệu cốt lõi của ứng dụng:
     - `Ticket`: Chứa thông tin chi tiết vé sự kiện (*Tên, Địa điểm, Thời gian, Giá, Hạng vé*).
     - `BookedTicket`: Chứa dữ liệu đơn hàng đã thanh toán kèm mã **QR Code Check-in**.
     - `TicketReview`: Chứa nhận xét và điểm đánh giá sao từ khán giả.
     - `User`: Chứa hồ sơ cá nhân (*Họ tên, Email, Số điện thoại, Địa chỉ nhận vé, Ảnh Avatar*).
     - Các DTOs (`TicketDto`, `OpenFootballMatchDto`...) dùng cho việc Deserialize dữ liệu JSON từ mạng REST API.

2. **VIEW LAYER (`ui/screens/` & `MainActivity.kt`)**:
   - Xây dựng 100% bằng **Jetpack Compose + Material 3**, phản hồi giao diện hoàn toàn theo khai báo (Declarative UI):
     - `HomeScreen`: Màn hình trang chủ đề xuất concert hot, tìm kiếm và chọn vị trí thành phố.
     - `DetailScreen`: Xem thông tin chi tiết vé, chọn gói VIP/SVIP, xem địa điểm trên Google Maps và đặt vé.
     - `MyTicketsScreen`: Quản lý ví vé đã mua, xem mã QR Check-in và cài đặt hẹn giờ báo thức.
     - `AccountScreen`: Quản lý hồ sơ cá nhân, đổi ảnh Avatar bằng Camera/Thư viện và sửa địa chỉ nhận vé.
     - `LoginScreen`: Màn hình Đăng nhập/Đăng ký xác thực Firebase Auth & Google CredentialManager.
     - `ExploreScreen`, `FavoritesScreen`, `MapScreen`, `SplashScreen`.

3. **VIEWMODEL LAYER (`viewmodel/TicketViewModel.kt`)**:
   - Quản lý trạng thái UI sống động bằng **Kotlin StateFlow** (`StateFlow<List<Ticket>>`, `StateFlow<User>`...).
   - Đảm bảo dữ liệu không bị mất khi xoay màn hình (Configuration Changes).
   - Tiếp nhận sự kiện từ người dùng (*đặt vé, thả tim yêu thích, gửi nhận xét, sửa hồ sơ*) và chuyển tiếp xuống Repository.

4. **REPOSITORY LAYER (`data/repository/` & `data/db/`)**:
   - **TicketRepo**: Đóng vai trò làm *Single Source of Truth* (Nguồn dữ liệu chân lý duy nhất).
   - Quản lý đồng bộ dữ liệu song song 2 chiều giữa:
     - 🌐 **REST APIs**: Tải lịch thi đấu bóng đá & concert từ OpenFootball API, API-Football V-League và Node.js Mock API.
     - 💾 **CSDL Local SQLite (`LocalDatabaseManager.kt`) + SharedPreferences (`UserPreferencesManager.kt`)**: Lưu trữ vĩnh cửu Offline-First, giúp mở lại app khôi phục tức thì vé đã mua, avatar và vé yêu thích.
     - ☁️ **Firebase Cloud (`FirebaseFirestoreManager.kt` & `RealtimeDatabaseManager.kt`)**: Đồng bộ thời gian thực đơn vé, hồ sơ người dùng và đánh giá lên Đám mây.
     - ⏰ **SessionManager**: Quản lý kiểm tra quá hạn 7 ngày không hoạt động.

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
