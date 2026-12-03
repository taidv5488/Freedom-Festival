# 📌 BÁO CÁO DỰ ÁN PHẦN MỀM: ỨNG DỤNG ĐẶT VÉ SỰ KIỆN & CONCERT TICKET SAVE

---

## 🏢 THÔNG TIN TỔNG QUAN DỰ ÁN

- **Tên dự án**: TicketSave - Passport To Live Events, Concerts & Sports
- **Nền tảng phát triển**: Android OS (Min SDK: 24 - Android 7.0 | Target SDK: 37 - Android 15/16)
- **Ngôn ngữ lập trình**: **Kotlin 100%**
- **Bộ công cụ UI**: **Jetpack Compose + Material 3**
- **Mô hình kiến trúc**: **MVVM (Model - View - ViewModel) + Repository Pattern**
- **CSDL Lưu trữ**: SharedPreferences + SQLite local + Firebase Cloud Firestore, Realtime Database và Storage.
- **Mạng REST APIs**: TheSportsDB v1/v3 API, OpenFootball Public API, API-Football V-League, TicketSave REST API
- **Repository GitHub**: [https://github.com/taidv5488/Freedom-Festival.git](https://github.com/taidv5488/Freedom-Festival.git)

---

## 📝 CHƯƠNG 1: TỔNG QUAN VỀ DỰ ÁN

### 1.1 Lý Do Chọn Đề Tài & Tính Cấp Thiết
Nhu cầu tham gia các sự kiện giải trí trực tiếp như **Concert âm nhạc hoành tráng**, các giải đấu bóng đá lớn (*Ngoại Hạng Anh, V-League, La Liga*) và lễ hội thể thao ngày càng tăng cao. Tuy nhiên, các hình thức mua vé truyền thống hoặc các nền tảng cũ thường gặp phải các hạn chế:
- **Hiện tượng mất dữ liệu khi mất kết nối mạng hoặc out app**.
- **Không hỗ trợ xuất trình mã vé điện tử QR Code nhanh chóng tại cổng**.
- **Thiếu tính năng tương tác đa thiết bị và đánh giá thực tế từ khán giả**.

Dự án **TicketSave** được nghiên cứu và phát triển nhằm giải quyết triệt để các vấn đề trên, cung cấp một ứng dụng săn vé điện tử thông minh, bảo mật, hoạt động mượt mà cả Online lẫn Offline.

### 1.2 Mục Tiêu Dự Án
- **Mục tiêu chức năng**: Xây dựng ứng dụng di động Android đầy đủ tính năng từ tìm kiếm sự kiện, xem thông tin chi tiết trên Google Maps, đặt vé điện tử nhiều hạng vé (Standard, VIP, SVIP), tạo mã QR Check-in, viết đánh giá khán giả, hẹn giờ nhắc nhở lịch hệ thống và quản lý hồ sơ cá nhân.
- **Mục tiêu kỹ thuật**: Áp dụng chuẩn kiến trúc **MVVM**, kỹ thuật lưu trữ **Offline-First 3 tầng** (SharedPreferences + SQLite + Firebase) và đồng bộ thời gian thực đa thiết bị.

---

## ⚙️ CHƯƠNG 2: PHÂN TÍCH YÊU CẦU HỆ THỐNG

### 2.1 Yêu Cầu Chức Năng (Functional Requirements)
1. **Quản lý & Khám phá Sự kiện**: Hiển thị danh sách concert, trận đấu bóng đá từ các nguồn REST APIs. Hỗ trợ lọc theo vị trí địa lý và danh mục. Khi bấm danh mục tại Home, danh sách được lọc ngay tại trang chủ; thanh tìm kiếm và nút “Xem tất cả” vẫn mở màn hình Tìm kiếm.
2. **Xem Chi Tiết Vé & Bản Đồ Google Maps**: Hiển thị mô tả sự kiện, đơn giá, đánh giá sao, vị trí sân vận động trên Google Maps tương tác và liên kết mua vé chính hãng.
3. **Đặt Vé Điện Tử & Mã QR Check-In**: Chọn số lượng, chọn gói dịch vụ (Standard, VIP Silver, SVIP Gold), chọn phương thức thanh toán (MoMo, Visa) và tạo **mã QR Check-in độc bản**.
4. **Ví Vé Của Tôi & Hẹn Giờ Báo Thức**: Lưu giữ toàn bộ đơn vé đã đặt. Tích hợp hẹn giờ báo thức trước sự kiện (*30 phút, 2 giờ, 1 ngày*) trực tiếp vào Lịch hệ thống Android.
5. **Đánh Giá & Nhận Xét Khán Giả Đa Thiết Bị**: Khán giả gửi đánh giá 1-5 sao và lời nhận xét thực tế. Đồng bộ thời gian thực lên Firebase Cloud cho mọi điện thoại cùng thấy.
6. **Quản Lý Hồ Sơ & Đổi Avatar Bằng Camera**: Chọn ảnh từ Camera hoặc Thư viện; lưu bản cục bộ để dùng ngay, sau đó tải ảnh lên Firebase Storage theo UID tài khoản. URL tải ảnh được lưu trong hồ sơ Firestore để cùng tài khoản dùng lại trên thiết bị khác. Địa chỉ và hồ sơ cũng được đồng bộ theo tài khoản.
7. **Xác Thực Tài Khoản & Google CredentialManager**: Đăng nhập/Đăng ký tài khoản chính chủ qua Email hoặc Google Sign-In.
8. **Tự Động Đăng Xuất Quá Hạn 7 Ngày (Session Timeout)**: Tự động khóa phiên làm việc nếu người dùng không mở app quá 7 ngày.

### 2.2 Yêu Cầu Phi Chức Năng (Non-Functional Requirements)
- **Hiệu năng**: Mở app và nạp dữ liệu cá nhân trong **< 1ms** nhờ SharedPreferences local.
- **Độ tin cậy (Offline-First)**: Không bị mất vé đã mua hay danh sách yêu thích khi out app hoặc mất mạng.
- **Bảo mật**: Mã hóa chuỗi QR Code Check-in và bảo vệ phiên làm việc người dùng.

---

## 🏛️ CHƯƠNG 3: KIẾN TRÚC HỆ THỐNG & CƠ SỞ DỮ LIỆU

### 3.1 Mô Hình Kiến Trúc MVVM (Model - View - ViewModel)
Ứng dụng được thiết kế theo chuẩn **MVVM Pattern**:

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
| - TheSportsDB |         | - SQLite Local DB |       | - Cloud Firestore  |
| - OpenFootball|         | - UserPreferences |       | - Realtime DB      |
| - API-Football|         |   (SharedPreferences)     | - Auth & Messaging |
+---------------+         +-------------------+       +--------------------+
```

### 3.2 Thiết Kế Cơ Sở Dữ Liệu 3 Tầng Vĩnh Cửu
1. **SharedPreferences (`UserPreferencesManager.kt`)**: Lưu trữ mốc *Hồ sơ cá nhân (Ảnh Avatar, Địa chỉ, Họ tên)* và mốc *ID Vé Yêu Thích* với tốc độ đọc cực nhanh < 1ms.
2. **SQLite Local DB (`LocalDatabaseManager.kt`)**: Bảng `local_bookings` lưu vĩnh viễn đơn vé đã mua; Bảng `local_reviews` lưu vĩnh viễn các bình luận nhận xét khán giả.
3. **Firebase Cloud Firestore & Realtime DB (`FirebaseFirestoreManager.kt` & `RealtimeDatabaseManager.kt`)**: Lưu hồ sơ và URL avatar, đồng bộ dữ liệu hồ sơ/đơn/vé yêu thích theo cấu hình hiện tại.
4. **Firebase Storage (`FirebaseStorageManager.kt`)**: Lưu nội dung ảnh, không nhúng ảnh dạng byte vào Firestore. Tệp hồ sơ dùng đường dẫn `avatars/{firebaseUid}/profile.jpg`; UID được lấy từ Firebase Authentication nên các tài khoản khác nhau có vùng ảnh riêng. Firestore giữ `avatarUrl` để ứng dụng tải ảnh về.

Luồng lưu avatar: Photo Picker/Camera → chép ảnh vào thư mục riêng của ứng dụng → hiển thị bản local ngay → tải ảnh lên Storage → ghi download URL vào hồ sơ Firestore và Realtime Database. `storage.rules` giới hạn ghi/xóa theo UID đã đăng nhập và chỉ nhận ảnh nhỏ hơn 10 MB. Khi tải lên thất bại, bản local vẫn được giữ; cần kiểm tra kết nối và cấu hình Storage Rules để đồng bộ cloud.

---

## 📱 CHƯƠNG 4: THIẾT KẾ GIAO DIỆN & CÁC MÀN HÌNH CHÍNH

1. **Màn Hình Trang Chủ (`HomeScreen.kt`)**:
   - Header chào mừng, chuông mở trung tâm thông báo, thanh tìm kiếm và chọn vị trí.
   - Danh mục biểu tượng lọc sự kiện trong Home; không chuyển trang khi chọn danh mục. Các nút tìm kiếm và “Xem tất cả” chuyển sang Tìm kiếm.
2. **Màn Hình Chi Tiết Vé (`DetailScreen.kt`)**:
   - Hình ảnh banner sự kiện, điểm đánh giá sao, địa điểm tích hợp mở Google Maps điều hướng.
   - Bảng chọn Hạng vé (*Standard, VIP Silver, SVIP Gold*) tính tiền tự động.
   - Khay viết đánh giá sao & gửi nhận xét trải nghiệm trực tiếp.
3. **Màn Hình Ví Vé Của Tôi (`MyTicketsScreen.kt`)**:
   - Danh sách các vé đã thanh toán.
   - Nút **`"📱 Mã QR"`**: Mở hộp thoại quét mã QR Code Check-in điện tử.
   - Nút **`"🔔 Lời Nhắc"`**: Mở hộp thoại cài đặt hẹn giờ báo thức sự kiện vào Lịch Android hệ thống.
   - Nút **`"⭐ Đánh Giá"`**: Cho phép khán giả gửi nhận xét đánh giá trực tiếp cho vé đã mua.
4. **Màn Hình Tài Khoản (`AccountScreen.kt`)**:
   - Thanh Logo nhận diện thương hiệu `TicketSave`.
   - Khung Ảnh đại diện hỗ trợ **chụp ảnh trực tiếp từ Camera** hoặc chọn từ Thư viện; ảnh được lưu theo tài khoản trên máy và đồng bộ Firebase Storage.
   - Cài đặt Địa chỉ nhận vé/quà, Chế độ Tối (Dark Mode) và Tùy chỉnh Màu nền / Hình nền App.
   - Hàng “Thông báo” riêng trong nhóm tài khoản đã được bỏ; chuông trên Home vẫn là nơi mở danh sách thông báo.

---

## 🧪 CHƯƠNG 5: KIỂM THỬ DỰ ÁN & KẾT LUẬN

### 5.1 Kết Quả Kiểm Thử Chức Năng & Biên Dịch
- **Biên dịch Kotlin Android (`:app:compileDebugKotlin`)**: đạt trong lần rà soát thay đổi này.
- **Kiểm thử giao diện thủ công**: chưa thực hiện trong lần cập nhật tài liệu này.
- **Kiểm thử upload thực tế**: cần chạy ứng dụng với Firebase Storage đã bật và Rules từ `storage.rules` đã Publish; build thành công không tự xác nhận quyền Storage hoặc mạng Firebase.

### 5.2 Đánh Giá Ưu Điểm Của Dự Án
- Architecture chuẩn MVVM kết hợp Repository Pattern giúp code sạch, dễ bảo trì.
- Giao diện Jetpack Compose + Material 3 hiện đại, phản hồi mượt mà.
- Lưu cục bộ giúp hồ sơ vẫn hiển thị khi offline; Storage cung cấp đồng bộ ảnh avatar theo UID sau khi upload thành công.

---

## 🌐 TÀI LIỆU THAM KHẢO & LINKS
- **GitHub Repository**: [https://github.com/taidv5488/Freedom-Festival.git](https://github.com/taidv5488/Freedom-Festival.git)
- **Tài liệu Android Jetpack Compose**: [https://developer.android.com/jetpack/compose](https://developer.android.com/jetpack/compose)
- **Tài liệu Firebase Android SDK**: [https://firebase.google.com/docs/android/setup](https://firebase.google.com/docs/android/setup)

---
*© 2025 TicketSave Platform. All rights reserved.*
