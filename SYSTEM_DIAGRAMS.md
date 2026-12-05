# 📐 Hệ Thống Sơ Đồ Thiết Kế Ứng Dụng TicketSave

Tài liệu này tổng hợp toàn bộ các sơ đồ thiết kế hệ thống bao gồm **Sơ đồ ERD (Entity-Relationship Diagram)**, **Sơ đồ Luồng Dữ Liệu (Data Flow Diagram - DFD)**, **Sơ đồ Hoạt Động (Activity Diagram)** và **Sơ đồ Use Case (Use Case Diagram)** cho ứng dụng **TicketSave**.

---

## 🗄️ 1. Sơ Đồ ERD (Entity-Relationship Diagram)

Sơ đồ ERD thể hiện mối quan hệ giữa các thực thể dữ liệu trong hệ thống TicketSave (bao gồm CSDL Nội Địa SQLite và CSDL Đám Mây Firebase Cloud Firestore):

```mermaid
erDiagram
    USER {
        string email PK "Email chính chủ"
        string name "Họ và tên"
        string phone "Số điện thoại"
        string address "Địa chỉ nhận vé/quà"
        string avatarUrl "Đường dẫn ảnh Avatar"
        string memberTier "Hạng thành viên"
        boolean isLoggedIn "Trạng thái đăng nhập"
    }

    AVATAR_OBJECT {
        string storagePath PK "avatars/{firebaseUid}/profile.jpg"
        string firebaseUid FK "UID tài khoản Firebase sở hữu ảnh"
        string downloadUrl "URL được lưu trong hồ sơ Firestore"
        string contentType "image/jpeg"
    }

    TICKET {
        string id PK "Mã định danh vé"
        string title "Tên sự kiện / Concert"
        string category "Danh mục sự kiện"
        string location "Địa điểm tổ chức"
        string date "Ngày diễn ra"
        string time "Giờ diễn ra"
        double price "Giá vé niêm yết"
        double originalPrice "Giá gốc"
        double rating "Điểm đánh giá"
        int soldCount "Số vé đã bán"
        string organizer "Đơn vị tổ chức"
        string venueName "Tên sân vận động / nhà hát"
        string venueCity "Thành phố"
        string ticketUrl "Link mua vé API chính hãng"
    }

    TICKET_PACKAGE {
        string id PK "Mã gói hạng vé"
        string name "Tên gói (Standard, VIP, SVIP)"
        string badgeText "Huy hiệu gói"
        double priceMultiplier "Hệ số giá vé"
        string_list perks "Danh sách đặc quyền"
    }

    BOOKED_TICKET {
        string bookingId PK "Mã đơn hàng TS-XXXXXX"
        string userEmail FK "Email người mua"
        string ticketId FK "Mã vé đã đặt"
        int quantity "Số lượng vé mua"
        string packageName "Tên hạng vé chọn"
        double totalPrice "Tổng tiền thanh toán"
        string bookingTime "Thời gian đặt vé"
        string status "Trạng thái (Đã thanh toán)"
        string qrCodeData "Chuỗi mã hóa QR Check-in"
    }

    TICKET_REVIEW {
        string reviewId PK "Mã đánh giá"
        string ticketId FK "Mã vé được đánh giá"
        string userName "Tên khán giả đánh giá"
        string userAvatar "Ảnh/Avatar khán giả"
        double rating "Số sao đánh giá (1-5)"
        string date "Ngày gửi đánh giá"
        string comment "Nội dung nhận xét"
    }

    ARTIST {
        string id PK "Mã nghệ sĩ"
        string name "Tên nghệ sĩ / Đội bóng"
        string avatarEmoji "Emoji đại diện"
        string genre "Thể loại nhạc / Môn thể thao"
        int trackerCount "Số lượng người hâm mộ"
        boolean isTracking "Trạng thái đã theo dõi"
    }

    SESSION_META {
        string meta_key PK "Khóa meta (last_active_at)"
        string meta_value "Gía trị mốc milisecond"
    }

    USER ||--o{ BOOKED_TICKET : "thực hiện đặt"
    USER ||--o{ TICKET_REVIEW : "viết nhận xét"
    USER ||--o| AVATAR_OBJECT : "có ảnh đại diện riêng theo UID"
    TICKET ||--o{ TICKET_PACKAGE : "có các hạng vé"
    TICKET ||--o{ BOOKED_TICKET : "chứa thông tin vé"
    TICKET ||--o{ TICKET_REVIEW : "nhận các đánh giá"
    ARTIST ||--o{ TICKET : "biểu diễn tại"
```

---

## 🔄 2. Sơ Đồ Luồng Dữ Liệu (Data Flow Diagram - DFD)

Sơ đồ luồng dữ liệu mô tả sự di chuyển của thông tin từ Người Dùng qua Màn Hình UI, ViewModel, Repository tới CSDL SQLite Local và Firebase Cloud Backend:

```mermaid
graph TD
    subgraph USER_INTERFACE ["Lớp Giao Diện Người Dùng (View)"]
        UI_HOME["HomeScreen\n(Khám phá & Đề xuất)"]
        UI_DETAIL["DetailScreen\n(Xem chi tiết & Chọn hạng vé)"]
        UI_MYTICKETS["MyTicketsScreen\n(Ví vé & Mã QR Check-in)"]
        UI_ACCOUNT["AccountScreen\n(Chỉnh sửa hồ sơ & Địa chỉ)"]
    end

    subgraph STATE_MANAGEMENT ["Lớp Quản Lý Trạng Thái (ViewModel)"]
        VM["TicketViewModel\n(StateFlow: tickets, bookedTickets, user)"]
    end

    subgraph REPOSITORY_LAYER ["Lớp Nguồn Dữ Liệu (Repository)"]
        REPO["TicketRepo\n(Single Source of Truth)"]
        PREFS["UserPreferencesManager\n(SharedPreferences)"]
        SESSION["SessionManager\n(Inactivity Timeout 7 ngày)"]
    end

    subgraph DATA_SOURCES ["Lớp Lưu Trữ Dữ Liệu & APIs"]
        SQLITE["LocalDatabaseManager\n(SQLite Local Database)"]
        FIRESTORE["Firebase Cloud Firestore\n(Cloud Persistence)"]
        REALTIME["Firebase Realtime DB\n(Realtime Sync)"]
        STORAGE["Firebase Storage\n(avatars/{uid}/profile.jpg)"]
        REST_API["REST APIs\n(OpenFootball, API-Football, Mock API)"]
    end

    %% Flow interactions
    UI_HOME -->|"Chọn danh mục: lọc ngay trong Home; tìm kiếm: mở Explore"| VM
    UI_DETAIL -->|"Bấm Đặt Vé / Gửi Đánh Giá"| VM
    UI_MYTICKETS -->|"Mở Lời Nhắc / Mã QR"| VM
    UI_ACCOUNT -->|"Chụp Camera / Đổi Địa Chỉ"| VM

    VM <-->|"Đọc / Cập nhật StateFlow"| REPO
    REPO -->|"1. Tải sự kiện mạng"| REST_API
    REPO <-->|"2. Lưu & Nạp tức thì < 1ms"| PREFS
    REPO <-->|"3. Đọc/Ghi Offline Persistence"| SQLITE
    REPO <-->|"4. Đồng bộ Cloud 2 chiều"| FIRESTORE
    REPO <-->|"5. Cập nhật thời gian thực"| REALTIME
    REPO -->|"6. Tải ảnh lên theo Firebase UID"| STORAGE
    STORAGE -->|"Trả download URL"| REPO
    REPO -->|"Lưu avatarUrl trong hồ sơ"| FIRESTORE
    SESSION -->|"Kiểm tra quá hạn 7 ngày"| SQLITE
```

---

## 🏃 3. Sơ Đồ Hoạt Động (Activity Diagram)

### Activity 1: Quy Trình Đặt Vé & Tạo Mã QR Check-In

```mermaid
stateDiagram-v2
    [*] --> ChonVe: Khán giả chọn Vé sự kiện trên Trang Chủ
    ChonVe --> XemChiTiet: Mở DetailScreen xem mô tả, địa điểm & đánh giá
    XemChiTiet --> ChonHangVe: Chọn Hạng vé (Standard / VIP / SVIP) & Số lượng
    ChonHangVe --> KiemTraDangNhap: Nhấp chọn 'ĐẶT VÉ NGAY'

    state KiemTraDangNhap <<choice>>
    KiemTraDangNhap --> DialogYeuCauDangNhap: Nếu chưa đăng nhập / Khách Ẩn Danh
    KiemTraDangNhap --> DialogXacNhanThanhToan: Nếu đã đăng nhập tài khoản chính chủ

    DialogYeuCauDangNhap --> ChuyenSangManHinhLogin: Nhấp 'ĐĂNG NHẬP NGAY'
    ChuyenSangManHinhLogin --> DangNhapThanhCong: Đăng nhập Google / Email thành công
    DangNhapThanhCong --> DialogXacNhanThanhToan: Tự động quay lại Màn hình Đặt Vé

    DialogXacNhanThanhToan --> XacNhanThanhToan: Chọn phương thức (MoMo/Visa) & Bấm Thanh toán
    XacNhanThanhToan --> LuuLocalSQLite: Ghi đơn hàng vào CSDL SQLite Local
    LuuLocalSQLite --> DongBoFirebase: Đồng bộ đơn hàng lên Firestore & Realtime DB
    DongBoFirebase --> PhatThongBao: Phát Thông báo đẩy FCM & Mở Dialog Thành Công
    PhatThongBao --> MoViVe: Nhấp 'Xem Ví Vé' mở MyTicketsScreen
    MoViVe --> HienThiMaQR: Xuất trình Mã QR Check-in điện tử tại cổng
    HienThiMaQR --> [*]
```

### Activity 2: Quy Trình Chỉnh Sửa Hồ Sơ & Chụp Ảnh Avatar Bằng Camera

```mermaid
stateDiagram-v2
    [*] --> MoManHinhTaiKhoan: Khán giả vào tab 'Tài khoản'
    MoManHinhTaiKhoan --> BamChinhSua: Nhấp biểu tượng 'Chỉnh sửa hồ sơ'
    BamChinhSua --> HienDialogHoSo: Mở EditProfileDialog
    HienDialogHoSo --> ChonChupCamera: Bấm chọn nút '📸 Chụp Camera'
    ChonChupCamera --> MoCameraIntent: Kích hoạt ActivityResultContracts.TakePicturePreview()
    MoCameraIntent --> ChupAnhThanhCong: Khán giả chụp ảnh khuôn mặt mới
    ChupAnhThanhCong --> HienThiPreview: Xem trước ảnh trong Avatar Frame
    HienThiPreview --> NhapHoTenDiaChi: Nhập Họ tên, Số điện thoại & Địa chỉ mới
    NhapHoTenDiaChi --> LuuThayDoi: Bấm nút 'Lưu Thay Đổi'
    LuuThayDoi --> LuuBanLocal: Chép ảnh vào bộ nhớ riêng của ứng dụng; lưu hồ sơ local
    LuuBanLocal --> KiemTraDangNhap: Xác định Firebase UID
    KiemTraDangNhap --> TaiLenStorage: Tải ảnh lên avatars/{uid}/profile.jpg
    TaiLenStorage --> LayDownloadUrl: Storage trả download URL
    LayDownloadUrl --> LuuURLFirestore: Ghi avatarUrl vào hồ sơ Firestore/Realtime DB
    LuuURLFirestore --> CapNhatGiaoDien: Cập nhật hồ sơ; URL cloud dùng lại trên thiết bị khác
    KiemTraDangNhap --> CapNhatGiaoDien: Nếu thiếu mạng/cấu hình, giữ avatar local và ghi log lỗi tải lên
    CapNhatGiaoDien --> [*]
```

### Activity 3: Chọn Danh Mục Trên Home

```mermaid
stateDiagram-v2
    [*] --> Home
    Home --> BamDanhMuc: Chọn một danh mục sự kiện
    BamDanhMuc --> CapNhatCategory: ViewModel cập nhật danh mục và bỏ query tìm kiếm cũ
    CapNhatCategory --> LocDanhSach: Repository lọc theo category
    LocDanhSach --> CapNhatDeXuat: Home cập nhật danh sách đề xuất ngay tại chỗ
    CapNhatDeXuat --> Home: Không điều hướng sang Explore/Search
```

---

## 🎯 4. Sơ Đồ Use Case Chi Tiết (Detailed Use Case Diagrams)

### 4.1. Sơ Đồ Use Case Tổng Quan Hệ Thống

```mermaid
graph LR
    subgraph ACTORS ["Tác Nhân (Actors)"]
        GUEST["👤 Khách Ẩn Danh / Chưa Đăng Nhập"]
        USER["🔐 Khách Hàng Đã Đăng Nhập"]
        SYSTEM["⚡ Firebase Backend & REST APIs"]
    end

    subgraph USE_CASES ["Các Chức Năng (Use Cases)"]
        UC1["UC-01: Khám phá vé Concert & Thể thao"]
        UC2["UC-02: Xem chi tiết vé & Địa điểm Google Maps"]
        UC3["UC-03: Đăng ký tài khoản chính chủ"]
        UC4["UC-04: Đăng nhập Email / Google CredentialManager"]
        UC5["UC-05: Đặt vé & Chọn hạng vé (Standard/VIP/SVIP)"]
        UC6["UC-06: Xuất trình mã QR Code Check-in điện tử"]
        UC7["UC-07: Hẹn giờ nhắc nhở sự kiện Lịch hệ thống"]
        UC8["UC-08: Thả tim lưu vé Yêu Thích"]
        UC9["UC-09: Đánh giá 5 sao & Viết nhận xét khán giả"]
        UC10["UC-10: Chụp ảnh Avatar từ Camera & Sửa địa chỉ"]
        UC11["UC-11: Nhận thông báo đẩy FCM khi đặt vé"]
        UC12["UC-12: Đồng bộ CSDL Kép Offline SQLite & Cloud"]
    end

    GUEST --> UC1
    GUEST --> UC2
    GUEST --> UC3
    GUEST --> UC4

    USER --> UC1
    USER --> UC2
    USER --> UC5
    USER --> UC6
    USER --> UC7
    USER --> UC8
    USER --> UC9
    USER --> UC10

    SYSTEM --> UC4
    SYSTEM --> UC11
    SYSTEM --> UC12

    UC5 -.->|"<<include>>"| UC6
    UC5 -.->|"<<include>>"| UC11
    UC8 -.->|"<<include>>"| UC12
    UC10 -.->|"<<include>>"| UC12
```

---

### 4.2. Sơ Đồ Use Case UC-01: Khám Phá & Lọc Sự Kiện

```mermaid
graph LR
    Actor1["👤 Khách Ẩn Danh / Khách Hàng"] --> UC_Search["UC-01.1: Tìm kiếm sự kiện theo từ khóa"]
    Actor1 --> UC_Category["UC-01.2: Lọc sự kiện theo Danh mục (Âm Nhạc, Thể Thao, Kịch)"]
    Actor1 --> UC_Location["UC-01.3: Lọc sự kiện 'Near You' theo vị trí (Hà Nội, TPHCM...)"]

    subgraph "Khám Phá Sự Kiện (Explore Events)"
        UC_Search
        UC_Category
        UC_Location
        UC_FetchAPI["UC-01.4: Tải dữ liệu sự kiện từ Render Backend API"]
    end

    UC_Search -.->|"<<include>>"| UC_FetchAPI
    UC_Category -.->|"<<include>>"| UC_FetchAPI
    UC_Location -.->|"<<include>>"| UC_FetchAPI
    UC_FetchAPI --> API_Backend["⚡ Render Backend API"]
```

---

### 4.3. Sơ Đồ Use Case UC-02: Xem Chi Tiết Vé & Bản Đồ Địa Điểm

```mermaid
graph LR
    Actor1["👤 Khách Ẩn Danh / Khách Hàng"] --> UC_ViewDetail["UC-02.1: Xem thông tin chi tiết sự kiện & Lộ trình Artist"]
    Actor1 --> UC_Map["UC-02.2: Xem vị trí bản đồ & Mở chỉ đường Google Maps"]
    Actor1 --> UC_Reviews["UC-02.3: Xem danh sách đánh giá nhận xét từ khán giả"]

    subgraph "Xem Chi Tiết Vé (Detail Screen)"
        UC_ViewDetail
        UC_Map
        UC_Reviews
        UC_LoadPackages["UC-02.4: Hiển thị các hạng vé (Standard, VIP, SVIP)"]
    end

    UC_ViewDetail -.->|"<<include>>"| UC_LoadPackages
```

---

### 4.4. Sơ Đồ Use Case UC-03 & UC-04: Đăng Ký & Đăng Nhập Tài Khoản

```mermaid
graph LR
    Actor_Guest["👤 Khách Chưa Đăng Nhập"] --> UC_Register["UC-03: Đăng ký tài khoản mới bằng Email/Password"]
    Actor_Guest --> UC_LoginEmail["UC-04.1: Đăng nhập bằng Email/Password"]
    Actor_Guest --> UC_LoginGoogle["UC-04.2: Đăng nhập liên kết Google (CredentialManager)"]

    subgraph "Xác Thực Nhanh (Authentication)"
        UC_Register
        UC_LoginEmail
        UC_LoginGoogle
        UC_FirebaseAuth["UC-04.3: Xác thực qua Firebase Authentication API"]
    end

    UC_Register -.->|"<<include>>"| UC_FirebaseAuth
    UC_LoginEmail -.->|"<<include>>"| UC_FirebaseAuth
    UC_LoginGoogle -.->|"<<include>>"| UC_FirebaseAuth
    UC_FirebaseAuth --> Firebase_Auth["⚡ Firebase Auth Service"]
```

---

### 4.5. Sơ Đồ Use Case UC-05 & UC-06: Đặt Vé, Chọn Hạng Vé & Sinh Mã QR Check-in

```mermaid
graph LR
    Actor_User["🔐 Khách Hàng Đã Đăng Nhập"] --> UC_SelectTier["UC-05.1: Chọn Hạng Vé (Standard / VIP / SVIP) & Số Lượng"]
    Actor_User --> UC_Checkout["UC-05.2: Thanh Toán & Xác Nhận Mua Vé"]

    subgraph "Đặt Vé & Check-in (Booking & QR Generation)"
        UC_SelectTier
        UC_Checkout
        UC_GenQR["UC-06: Sinh mã QR Check-in điện tử duy nhất (TS-XXXXXX)"]
        UC_SaveLocal["UC-05.3: Lưu đơn vé vào SQLite Local DB (Offline-First)"]
        UC_SyncCloud["UC-05.4: Đồng bộ đơn vé lên Cloud Firestore"]
    end

    UC_SelectTier -.->|"<<include>>"| UC_Checkout
    UC_Checkout -.->|"<<include>>"| UC_GenQR
    UC_Checkout -.->|"<<include>>"| UC_SaveLocal
    UC_SaveLocal -.->|"<<include>>"| UC_SyncCloud
    UC_SyncCloud --> Cloud_Firestore["⚡ Firebase Cloud Firestore"]
```

---

### 4.6. Sơ Đồ Use Case UC-07: Quản Lý Lịch Sự Kiện & Lời Nhắc

```mermaid
graph LR
    Actor_User["🔐 Khách Hàng Đã Đăng Nhập"] --> UC_CalendarView["UC-07.1: Xem lịch sự kiện dạng lưới ngày trong tháng"]
    Actor_User --> UC_SetReminder["UC-07.2: Đặt lời nhắc hẹn giờ thông báo sự kiện sắp diễn ra"]

    subgraph "Quản Lý Lịch & Hẹn Giờ (Calendar & Reminders)"
        UC_CalendarView
        UC_SetReminder
        UC_MarkIcons["UC-07.3: Hiển thị icon vé đã đặt 🎟️ và vé yêu thích ❤️ trên ô ngày"]
    end

    UC_CalendarView -.->|"<<include>>"| UC_MarkIcons
```

---

### 4.7. Sơ Đồ Use Case UC-08 & UC-09: Thả Tim Vé Yêu Thích & Viết Đánh Giá 5 Sao

```mermaid
graph LR
    Actor_User["🔐 Khách Hàng Đã Đăng Nhập"] --> UC_Favorite["UC-08: Thả tim/Bỏ tim lưu vé Yêu Thích"]
    Actor_User --> UC_AddReview["UC-09.1: Chọn số sao đánh giá (1-5) & Viết nhận xét"]

    subgraph "Yêu Thích & Đánh Giá (Favorites & Reviews)"
        UC_Favorite
        UC_AddReview
        UC_SyncReviewCloud["UC-09.2: Đồng bộ đánh giá đa thiết bị qua Realtime Database"]
    end

    UC_AddReview -.->|"<<include>>"| UC_SyncReviewCloud
    UC_SyncReviewCloud --> Realtime_DB["⚡ Firebase Realtime Database"]
```

---

### 4.8. Sơ Đồ Use Case UC-10: Chụp Ảnh Avatar Camera & Cập Nhật Hồ Sơ

```mermaid
graph LR
    Actor_User["🔐 Khách Hàng Đã Đăng Nhập"] --> UC_Camera["UC-10.1: Chụp ảnh Avatar mới trực tiếp từ Camera"]
    Actor_User --> UC_Gallery["UC-10.2: Chọn ảnh Avatar từ Thư viện thiết bị"]
    Actor_User --> UC_EditAddress["UC-10.3: Cập nhật Địa chỉ & Số điện thoại"]

    subgraph "Quản Lý Hồ Sơ (Profile & Avatar Upload)"
        UC_Camera
        UC_Gallery
        UC_EditAddress
        UC_UploadStorage["UC-10.4: Tải ảnh lên Firebase Storage (avatars/{uid}/profile.jpg)"]
        UC_SaveFirestore["UC-10.5: Lưu downloadUrl vào Firestore Profile"]
    end

    UC_Camera -.->|"<<include>>"| UC_UploadStorage
    UC_Gallery -.->|"<<include>>"| UC_UploadStorage
    UC_UploadStorage -.->|"<<include>>"| UC_SaveFirestore
    UC_UploadStorage --> Firebase_Storage["⚡ Firebase Storage"]
```

---

### 4.9. Sơ Đồ Use Case UC-11 & UC-12: Thông Báo Đẩy FCM & Đồng Bộ CSDL Kép SQLite - Cloud

```mermaid
graph LR
    System_Backend["⚡ System Backend / Firebase"] --> UC_FCM["UC-11.1: Phát thông báo đẩy FCM (Firebase Cloud Messaging)"]
    System_Backend --> UC_HeadsUp["UC-11.2: Hiển thị Heads-Up Status Bar Notification khi Đặt Vé / Đăng Nhập"]
    System_Backend --> UC_DualSync["UC-12: Đồng bộ 2 chiều CSDL Kép (SQLite Local DB <-> Cloud Firestore)"]

    subgraph "Thông Báo & Đồng Bộ CSDL Kép (Notifications & Dual Sync)"
        UC_FCM
        UC_HeadsUp
        UC_DualSync
    end

    UC_FCM --> Local_Device["📱 Thiết Bị Điện Thoại"]
    UC_HeadsUp --> Local_Device
```

---

*Tài liệu sơ đồ hệ thống TicketSave - Đã xác minh tương thích 100% với cấu trúc mã nguồn dự án hiện tại.*
