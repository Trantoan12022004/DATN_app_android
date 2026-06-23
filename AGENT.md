# AGENT.md — Umbrella Health (Android Studio + Gemini Code)

Tài liệu này dùng làm **bối cảnh cố định** cho AI (Gemini Code, Cursor, v.v.) khi làm việc trong **Android Studio** trên dự án **Umbrella Health**. Mục tiêu: AI hiểu đúng nghiệp vụ, cấu trúc thư mục, quy ước code và các chi tiết UI/UX đã mô tả trong đồ án.

---

## 0. Cách dùng với Gemini Code trong Android Studio

1. **Gắn file này vào ngữ cảnh:** Trong Android Studio, thêm `AGENT.md` vào **Project Rules**, **.cursorrules**, hoặc dán nội dung vào prompt khi bắt đầu phiên làm việc mới.
2. **Luôn nhắc phạm vi:** “Chỉ sửa Kotlin/XML trong module Android; không đổi backend Web trừ khi được yêu cầu.”
3. **Yêu cầu AI:** Đọc phần **Nghiệp vụ quan trọng** trước khi implement màn hình Booking/Appointment, luôn phản hồi bằng tiếng Việt, và tuân thủ cấu trúc thư mục đã định nghĩa.
4. Khi tôi yêu cầu hướng dẫn chi tiết cách giải quyết một lỗi, hoặc xử lý 1 tính năng, hoàn thiện hoặc làm 1 màn hình mới thì sẽ không implement trực tiếp mà sẽ trả lời bằng cách hướng dẫn chi tiết từng bước đầy đủ tất cả các file cân sửa, tạo mới, hoặc xóa nếu cần.
5. Ở các bước hướng dẫn thì đều có code cho file cần sưa hoặc tạo mới, và giải thích chi tiết về logic code, vị trí đặt file, chỗ sửa và cách test sau khi hoàn thành.
6. Quy trình tạo 1 màn hình mới: 
    - Tạo Fragment hoặc Activity + layout XML trong `*page` (vd: `BookingPageFragment` + `fragment_booking_page.xml`).
    - Tạo ViewModel nếu cần (vd: `BookingPageViewModel`).
    - Nếu có danh sách, tạo Adapter + item layout trong `RecyclerView`.
    - Thêm API call vào Repository nếu cần.
    - Cập nhật Navigation Graph nếu dùng Navigation Component.
    - Kiểm tra strings.xml, colors.xml, styles.xml để đảm bảo tuân thủ quy ước.
---

## 1. Tổng quan dự án

| Mục | Nội dung |
|-----|----------|
| **Tên** | Umbrella Health |
| **Bối cảnh** | Đồ án tốt nghiệp — Học viện Công nghệ Bưu chính Viễn thông (PTIT) |
| **Phần Web** | Ứng dụng **quản trị viên**: quản lý bác sĩ & bệnh nhân, sắp xếp lịch khám giữa bác sĩ và bệnh nhân. |
| **Phần Android** | Ứng dụng cho **bệnh nhân**: đặt lịch khám (theo nghĩa nghiệp vụ bên dưới), theo dõi phác đồ điều trị, bệnh án; có thể đăng ký khám **hộ người thân** (ông, bà, bố, mẹ — không bắt buộc là chính mình). |

**Công nghệ Android (mặc định trong repo):** Kotlin, MVVM (có `MainActivity` & `MainViewModel` làm điểm vào), UI XML + Material, Retrofit cho API, ViewBinding.

---

## 2. Kiến trúc & luồng dữ liệu (tóm tắt)

```mermaid
flowchart LR
  subgraph android [Android App]
    UI[Activities / Fragments]
    VM[ViewModels]
    Repo[Repository]
    Retrofit[Retrofit API]
    UI --> VM --> Repo --> Retrofit
  end
  subgraph server [Backend / Web Admin]
    API[REST API]
  end
  Retrofit --> API
```

- **Configuration:** Base URL, keys (OpenWeather, Google Maps nếu có), instance Retrofit/OkHttp.
- **Container:** DTO/JSON models khớp response API.
- **Model:** Thực thể nghiệp vụ / mapping DB phía client (theo quy ước dự án).
- **Repository:** Mọi gọi mạng tập trung ở đây; ViewModel không gọi Retrofit trực tiếp nếu đã có Repository.

---

## 3. Cấu trúc thư mục (bắt buộc tuân thủ)

| Thư mục | Vai trò |
|---------|---------|
| **Adapter** | Adapter cho `ListView` / `RecyclerView`. |
| **\*page** (vd: `Homepage`, `Loginpage`, …) | Activity hoặc Fragment + layout — màn hình người dùng tương tác. |
| **Configuration** | Hằng số toàn cục, cấu hình Retrofit, endpoint helpers. |
| **Container** | Class định dạng JSON (POJO/DTO) khi parse API. |
| **Helper** | Hàm `public static` (hoặc top-level Kotlin) để format hiển thị: ngày giờ, chuỗi, v.v. |
| **Model** | Đối tượng domain/entity tương ứng mô tả DB / nghiệp vụ. |
| **RecyclerView** (package) | View holder / item layout logic cho danh sách dùng lại. |
| **Repository** | Interface + implementation gọi API qua Retrofit. |
| **MainActivity & MainViewModel** | Entry đầu tiên khi mở app (splash / điều hướng login). |

**Quy tắc đặt file mới:** Không tạo thư mục ngẫu nhiên ngoài các loại trên trừ khi dự án đã có pattern (vd: `di/`, `navigation/`).

---

## 4. Nghiệp vụ quan trọng (AI phải đọc kỹ)

### 4.1 Đặt lịch / Booking — **không phải hẹn giờ khám riêng với bác sĩ**

- Mục đích: **(1)** Rút ngắn thời gian đăng ký khám tại viện; **(2)** Giúp bác sĩ có thông tin bệnh lý trước để chẩn đoán nhanh hơn.
- **Số thứ tự khám (STT)** chỉ có khi bệnh nhân **đã có mặt tại bệnh viện** — không mô tả là “đặt trước slot giờ cố định” như lịch hẹn 1-1.
- Luồng UI: chọn **nguyên nhân khám** → có thể chọn/chỉ định **bác sĩ** → nhập thông tin → (tuỳ) đăng ảnh toa thuốc, chẩn đoán cũ — **vuốt xóa** ảnh nếu cần.
- Copywriting trong app: tránh gây hiểu nhầm “đặt giờ khám chính xác” nếu backend không hỗ trợ.

### 4.2 Màn hình Lịch hẹn (Appointment)

- Hiển thị: bác sĩ, phòng khám, lý do đăng ký, v.v.
- **Polling:** Khi bật **“Đặt lịch hẹn”** (hoặc trạng thái tương đương trong code), app **mỗi ~45 giây** gửi HTTP request để **cập nhật danh sách khám hiện tại** (đồng bộ server).
- **Đến giờ khám:** Thông báo + **nhạc chuông** (Notification + sound) — cần kênh thông báo (Android 8+), quyền thông báo runtime (Android 13+).

### 4.3 Phác đồ & bệnh án

- Sau khi khám xong, dữ liệu do hệ thống/Web cập nhật; app chỉ **hiển thị** (và nhắc thuốc nếu có).
- Hai luồng: **Xem bệnh án** / **Xem phác đồ điều trị**; từ phác đồ có **Đặt nhắc nhở** (Reminder).

### 4.4 Nhắc nhở (Reminder)

- Người dùng chọn thời gian → **Xác nhận** → `Intent` tới app **Đồng hồ / Lịch** hệ thống (`ACTION_SET_ALARM` hoặc `ACTION_INSERT` calendar — **theo đúng implementation hiện có trong repo**).
- Nếu nhiều app đáp ứng → hiện **chooser** — hành vi này là bình thường giữa các OEM.

### 4.5 Đăng nhập

- **OTP** qua số điện thoại.
- **Google Sign-In** (Firebase/Play Services — theo cấu hình dự án).

### 4.6 Thông báo

- **System notifications** + **màn hình Thông báo trong app** (danh sách riêng).

---

## 5. Màn hình & tính năng — checklist cho AI

Dùng làm danh sách khi implement hoặc review PR:

### 5.1 Luồng chính

- [ ] **Launch / Splash** — màn khởi chạy.
- [ ] **Login** — OTP + Google.
- [ ] **Home** — logo, ngày giờ, **nhiệt độ** (OpenWeatherMap), thanh tìm kiếm, CTA tạo lịch hẹn, chuyên khoa, cẩm nang bài viết, tạp chí sức khỏe (link web), bác sĩ nổi bật, **bottom nav**: Trang chủ / Lịch hẹn / Thông báo / Cá nhân.
- [ ] **Appointment** — empty state vs có lịch; polling 45s; nhắc khi tới giờ.
- [ ] **Treatment & Record** — xem phác đồ, xem bệnh án; nhắc uống thuốc từ phác đồ.
- [ ] **Booking** — đúng nghiệp vụ mục 4.1; upload ảnh; vuốt xóa ảnh; sau đăng ký: về Home hoặc **hướng dẫn đi khám** (map).

### 5.2 Cá nhân & phụ trợ

- [ ] **About Us** — WebView tới video YouTube (hoặc URL đã cấu hình).
- [ ] **Lịch sử khám & Lịch sử đặt lịch hẹn**
- [ ] **Reminder** (từ Cá nhân) — tạo nhắc chủ động.
- [ ] **Thông tin cá nhân** — avatar, tên, tuổi, địa chỉ, …
- [ ] **Dark Mode** — bật/tắt (AppCompat DayNight hoặc Material — theo codebase).
- [ ] **Email / Phản hồi** — `ACTION_SENDTO` hoặc intent email.
- [ ] **Đa ngôn ngữ** — `values`, `values-vi`, `values-en`, `values-de` (hoặc tương đương).
- [ ] **Google Maps** — hướng dẫn đi khám; nút mở app Maps.
- [ ] **Back ở Home** — dialog xác nhận thoát app.

---

## 6. Quy ước kỹ thuật (Gemini / dev phải tuân thủ)

### 6.1 UI & tài nguyên

- **Không hard-code** chuỗi hiển thị trong Kotlin/XML text — dùng `strings.xml` và file dịch.
- **Màu sắc / theme:** Hỗ trợ **Light + Dark**; kiểm tra contrast.
- **Edge-to-edge:** Nếu Activity đã dùng `enableEdgeToEdge()`, padding theo `WindowInsets` cho AppBar/RecyclerView.
- **Hình ảnh minh họa** trong README không cần copy vào code; chỉ bám **chức năng** đã mô tả.

### 6.2 Networking

- **Retrofit** trong **Configuration** + **Repository**; interface API rõ ràng; xử lý lỗi (timeout, 401, empty body) có log hoặc toast theo pattern dự án.
- **Không** nhét API key thời tiết / maps vào Git công khai — dùng `local.properties` hoặc BuildConfig theo cách repo đang dùng.

### 6.3 Background & pin định kỳ

- Polling 45s: ưu tiên **Coroutine + delay** trong scope gắn lifecycle hoặc `WorkManager` nếu cần persist — **không** giữ thread lộn xộn; hủy khi rời màn hình.

### 6.4 Bảo mật & quyền

- `INTERNET`, `ACCESS_NETWORK_STATE`; thông báo: `POST_NOTIFICATIONS` (API 33+); vị trí/maps nếu có; đọc media theo đúng API level hiện tại của dự án.

### 6.5 Kotlin / Android & Navigation

- Ưu tiên **ViewBinding**; tránh `findViewById`.
- ViewModel: expose `StateFlow`/`LiveData` tùy codebase; không giữ Context trong ViewModel.
- Đặt tên rõ: `*Activity`, `*Fragment`, `*ViewModel`, `*Repository`, `*Adapter`.
- Dùng **Kotlin Coroutines** cho async:
    - Main Thread: Cập nhật UI.
    - IO Thread: Gọi API (Retrofit), Database.
- **Quản lý Luồng Dữ liệu (Flow):** Dùng `StateFlow` để quản lý `UiState` (Loading, Success, Error).
- **Navigation Component:** 
    - Ưu tiên kiến trúc **Single Activity** (MainActivity + Fragments).
    - Dùng `nav_graph.xml` và `findNavController().navigate()`.
    - Dùng **Safe Args** để truyền dữ liệu an toàn.
- **Activity vs Fragment:**
    - **Dùng Activity:** Cho các điểm vào độc lập (Splash, Login), tác vụ đặc biệt (Video Call), hoặc Activity chính làm Host (`MainActivity`).
    - **Dùng Fragment:** Cho tất cả nội dung thuộc luồng app (Home, Booking, Appointment, v.v.). Ưu điểm: Hiệu năng cao, dễ chia sẻ ViewModel, animation mượt mà.
    - Áp dụng: Chuyển `HomePageActivity` thành `HomePageFragment` để tối ưu quản lý backstack và UI.

---

## 7. Prompt mẫu gửi Gemini Code (copy-paste)

```
Bạn đang sửa dự án Umbrella Health (Kotlin, MVVM, Retrofit, ViewBinding).
Đọc AGENT.md trong thư mục gốc. Tuân thủ cấu trúc Adapter/*page/Configu
ration/Container/Helper/Model/RecyclerView/Repository.

Nhiệm vụ cụ thể: [mô tả màn hình hoặc bug]

Ràng buộc:
- Booking không phải đặt giờ khám 1-1; STT chỉ khi có mặt tại viện.
- Chuỗi UI qua strings.xml; hỗ trợ vi/en/de nếu thêm key mới.
- Dark mode không bị vỡ layout.

Chỉ sửa file liên quan; không refactor lan rộng không cần thiết.
```

---

## 8. Việc AI không được làm (trừ khi user yêu cầu rõ)

- Đổi kiến trúc toàn bộ (vd: Compose thay toàn XML) mà không có yêu cầu.
- Thêm dependency nặng không liên quan.
- Xóa hoặc làm hỏng luồng OTP/Google đã hoạt động.
- Hard-code URL production hoặc API key vào source public.

---

## 9. Tài liệu tham chiếu nhanh — mapping tính năng ↔ package gợi ý

| Tính năng | Gợi ý đặt code |
|-----------|----------------|
| API Retrofit | `Configuration` + `Repository` + `Container` |
| Danh sách bác sĩ / lịch | `RecyclerView` + `Adapter` + `*page` |
| Format ngày/nhiệt độ | `Helper` |
| Entity client | `Model` |

---

*Tài liệu được sinh ra để đồng bộ với mô tả đồ án Umbrella Health (Launch, Login, Home, Appointment, Treatment, Reminder, Booking, Notification, Cá nhân, About, History, Dark mode, Email, Đa ngôn ngữ, Maps, thoát app). Cập nhật file này khi nghiệp vụ hoặc API thay đổi.*
