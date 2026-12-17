# Danh sách Test Case — Clinic Schedule Mini (SOF309)

> **Nguyên tắc đối chiếu:** Toàn bộ Test Case được thiết kế bám sát đặc tả chuẩn `BUSINESS_RULES.md` bằng Gen AI + RAG (phân vùng tương đương, giá trị biên, kiểm thử phủ định). Không chỉnh sửa code DEV trong `src/main/`; các sai khác thực tế được ghi nhận trung thực là **Fail (Phát hiện Bug)** và phân tách thư mục `src/test/java/com/demo/success/` và `src/test/java/com/demo/fail/`.

## 1. Bảng tổng hợp
| Bộ kiểm thử | Thư mục code | Số lượng yêu cầu | Số lượng thực hiện | Pass | Fail (Bug) |
| :--- | :--- | :---: | :---: | :---: | :---: |
| JUnit 5 (`Service`) | `com.demo.{success,fail}.junit` | ≥ 12 | 17 TC (29 executions) | 16 (28) | 1 (Bug #1) |
| TestNG (`Servlet` + `smoke`) | `com.demo.{success,fail}.testng` | ≥ 8 (≥ 3 `smoke`) | 11 TC (5 `smoke`) | 10 | 1 (Bug #2) |
| Selenium POM (`E2E UI`) | `com.demo.{success,fail}.selenium` | ≥ 8 | 9 TC (11 executions) | 8 (10) | 1 (Bug #3) |
| **Tổng cộng** | | **≥ 28** | **37 TC** | **34** | **3 Bugs** |

---

## 2. JUnit 5 Test Cases (`AuthService`, `ClinicService`, `BillingService`)
| ID | Tên Test Case | Điều kiện / Input | Expected Result (theo `BUSINESS_RULES.md`) | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :---: |
| TC_JU_01 | Đăng nhập thành công tài khoản active | `username="admin", password="Admin123"` | Trả về `User` có `role="ADMIN"`, `active=true` | Trả về đúng `User` admin | **Pass** |
| TC_JU_02 | Đăng nhập thất bại khi sai mật khẩu hoặc rỗng/null | `("admin","WrongPass1")`, `("nonexistent","Admin123")`, `(null,"Admin123")`, `("   ","Admin123")`, `("admin","")` | Trả về `null` | Trả về `null` cho cả 5 case | **Pass** |
| TC_JU_03 | Đăng nhập tài khoản bị khóa | `username="locked", password="Locked123"` | Ném `IllegalStateException("Tài khoản đã bị khóa")` | Ném `IllegalStateException` đúng thông báo | **Pass** |
| TC_JU_04 | Kiểm tra quy tắc mật khẩu theo giá trị biên (`@CsvSource`) | `"Abc123"`(6), `"Abc12"`(5), `"abcdef"`, `"123456"`, `"Abc 123"`, 32 ký tự, 33 ký tự | `true, false, false, false, false, true, false` | Khớp 7/7 giá trị biên | **Pass** |
| TC_JU_05 | Đăng ký tài khoản mới hợp lệ | `new_user01`, `newuser01@clinic.vn`, `Pass123`, `Pass123` | Tạo `User` với `role="USER"`, `active=true`, `id > 0` | Tạo thành công | **Pass** |
| TC_JU_06 | Đăng ký thất bại khi username sai định dạng hoặc trùng | `"ab"`, `"user@name"`, `"admin"` | Ném `IllegalArgumentException` | Ném `IllegalArgumentException` cả 3 case | **Pass** |
| TC_JU_07 | Đăng ký thất bại khi email sai định dạng hoặc confirmPassword không khớp | `"invalid-email"` hoặc `confirmPassword="Diff123"` | Ném `IllegalArgumentException` | Ném `IllegalArgumentException` | **Pass** |
| TC_JU_08 | Tạo dịch vụ mới và chuẩn hóa mã in hoa | `code="  dv-099 "`, `name="Đo Điện Tâm Đồ"`, `fee=250000`, `quota=30`, `dept="Tim mạch"` | Lưu thành công với `code="DV-099"` | Lưu đúng `code="DV-099"` | **Pass** |
| TC_JU_09 | Tạo dịch vụ trùng mã (không phân biệt hoa thường) | `code="dv-001"` (đã có `DV-001`) | Ném `IllegalArgumentException` | Ném `IllegalArgumentException` | **Pass** |
| TC_JU_10 | Kiểm tra giá trị biên `fee` và `quota` | Biên hợp lệ `(fee=1, quota=0)`, `(fee=50M, quota=200)`; vượt biên `(fee=0)`, `(fee=50M+1)`, `(quota=-1)`, `(quota=201)` | Biên hợp lệ lưu thành công; vượt biên ném `IllegalArgumentException` | Khớp toàn bộ giá trị biên | **Pass** |
| TC_JU_11 | Tìm kiếm dịch vụ theo từ khóa & rỗng | `keyword=""` -> 5 dịch vụ; `keyword="dv-001"` -> 1 dịch vụ `DV-001` | Lọc đúng không phân biệt hoa thường | Trả về đúng kết quả | **Pass** |
| TC_JU_12 | Cập nhật & xóa dịch vụ (hợp lệ và ID không tồn tại) | `update(1, ...)`, `delete(1)`, `update(999, ...)`, `delete(999)` | Cập nhật/xóa ID 1 thành công; ID 999 ném `IllegalArgumentException` | Khớp hoàn toàn | **Pass** |
| TC_JU_13 | Tính viện phí với đầu vào không hợp lệ | `fee=0`, `qty=0`, `qty=51`, `insuranceCode="INVALID_CODE"` | Ném `IllegalArgumentException` | Ném `IllegalArgumentException` | **Pass** |
| TC_JU_14 | Giảm giá gói lượt (0%, 10%, 15%) không dùng mã bảo hiểm | `fee=200000`, `qty ∈ {1, 2, 3, 5, 6}` | `200k, 400k, 540k, 900k, 1020k` | Khớp 5/5 biên | **Pass** |
| TC_JU_15 | Áp dụng `BHYT20` đủ điều kiện (`afterBulk >= 1M`) và trần 600k | `(500k, 2, "BHYT20")` -> `800k`; `(2M, 2, "bhyt20")` -> `3.4M` | `800_000` và `3_400_000` | Trả về đúng `800_000` và `3_400_000` | **Pass** |
| TC_JU_16 | Áp dụng `VIPCARE` (30%, không ngưỡng tối thiểu) và trần 1.2M | `(200k, 2, "VIPCARE")` -> `280k`; `(3M, 2, "vipcare")` -> `4.8M` | `280_000` và `4_800_000` | Trả về đúng `280_000` và `4_800_000` | **Pass** |
| TC_JU_17 | **[BUG #1]** `BHYT20` khi `subtotal >= 1M` nhưng `afterBulk < 1M` (`BR-BILL-03`) | `fee=350_000, qty=3, code="BHYT20"` (`subtotal=1_050_000`, `afterBulk=945_000`) | Không áp dụng `BHYT20` -> Expected `945_000` | DEV kiểm tra trên `subtotal` nên giảm thêm 20% -> trả về `756_000` | **Fail (Bug #1)** |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ServiceServlet`)
| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| TC_NG_01 | `smoke`, `regression` | `LoginServlet.doGet` khi chưa đăng nhập | `session == null` | Forward về `/WEB-INF/views/login.jsp` | Forward đúng | **Pass** |
| TC_NG_02 | `smoke`, `regression` | `LoginServlet.doPost` đăng nhập thành công | `authService.login` trả về `admin` | Lưu `currentUser` vào session, redirect `/services` | Redirect `/services` đúng | **Pass** |
| TC_NG_03 | `regression` | `LoginServlet.doPost` sai mật khẩu | `authService.login` trả về `null` | Gán `error`, forward `/WEB-INF/views/login.jsp` | Gán `error` & forward đúng | **Pass** |
| TC_NG_04 | `regression` | `LoginServlet.doPost` tài khoản bị khóa | `authService.login` ném `IllegalStateException` | Gán `error="Tài khoản đã bị khóa"`, forward `login.jsp` | Gán `error` & forward đúng | **Pass** |
| TC_NG_05 | `smoke`, `regression` | `RegisterServlet.doPost` hợp lệ | `authService.register` thành công | Redirect `/login?registered=true` | Redirect đúng | **Pass** |
| TC_NG_06 | `regression` | `RegisterServlet.doPost` không hợp lệ | `authService.register` ném `IllegalArgumentException` | Gán `error`, forward `/WEB-INF/views/register.jsp` | Gán `error` & forward đúng | **Pass** |
| TC_NG_07 | `smoke`, `regression` | `LogoutServlet.doGet` đăng xuất | `session != null` | Gọi `session.invalidate()`, redirect `/login` | Invalidate & redirect đúng | **Pass** |
| TC_NG_08 | `smoke`, `regression` | `ServiceServlet.doGet` khi chưa đăng nhập | `session == null` | Redirect `/login`, không gọi `clinicService` | Redirect `/login` đúng | **Pass** |
| TC_NG_09 | `regression` | `ServiceServlet.doGet` đã đăng nhập có `keyword` | `currentUser != null`, `keyword="DV-001"` | Gọi `clinicService.search("DV-001")`, forward `services.jsp` | Gọi `search` & forward đúng | **Pass** |
| TC_NG_10 | `regression` | `ServiceServlet.doPost` tạo mới dịch vụ khi đã đăng nhập | `currentUser != null`, `action="save"`, `id=""` | Gọi `clinicService.create(...)`, gán `success`, forward `services.jsp` | Gọi `create` & gán `success` đúng | **Pass** |
| TC_NG_11 | `regression` | **[BUG #2]** `ServiceServlet.doPost` khi chưa đăng nhập (`BR-SVC-01`) | `session == null`, `action="delete"`, `id="1"` | Redirect `/login` và tuyệt đối không gọi `clinicService.delete(1)` | DEV thiếu `isAuthenticated(req)` -> không redirect `/login` và vẫn gọi `delete(1)` | **Fail (Bug #2)** |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `services.jsp`)
| ID | Group | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| TC_SE_01 | `smoke`, `auth` | Đăng ký tài khoản mới thành công | Mở `/register` -> nhập `user_<ts>`, email, `Pass123`/`Pass123` -> bấm `#btn-register` | Chuyển hướng `/login?registered=true`, hiển thị `#success-msg` | Chuyển hướng & hiển thị thông báo thành công | **Pass** |
| TC_SE_02 | `regression`, `auth` | Đăng ký thất bại khi mật khẩu xác nhận không khớp | Mở `/register` -> nhập `Pass123` / `Other123` -> bấm `#btn-register` | Hiển thị `#error-msg` chứa `"không khớp"` | Hiển thị đúng lỗi | **Pass** |
| TC_SE_03 | `smoke`, `auth` | Đăng nhập thành công trên trình duyệt | Mở `/login` -> nhập `admin` / `Admin123` -> bấm `#btn-login` | Chuyển hướng `/services`, hiển thị `#welcome-user` có `admin` | Đăng nhập & hiển thị đúng | **Pass** |
| TC_SE_04 | `regression`, `auth` | Data-Driven đăng nhập thất bại (`@DataProvider`) | Thử `("admin","WrongPass1")` và `("locked","Locked123")` | Hiển thị `#error-msg` tương ứng (`không đúng` / `khóa`) | Khớp cả 2 bộ dữ liệu | **Pass** |
| TC_SE_05 | `smoke`, `crud` | Thêm mới dịch vụ khám hợp lệ | Đăng nhập -> nhập `DV-<6 số>`, tên, phí `350000`, quota `25`, `Tim mạch` -> bấm `#btn-save` | Hiển thị `#success-msg` và dòng mới xuất hiện trong `#service-table` | Thêm mới thành công | **Pass** |
| TC_SE_06 | `regression`, `crud` | Data-Driven tìm kiếm dịch vụ (`@DataProvider`, `dependsOnMethods`) | Tìm theo `"DV-001"` và `"Tim mạch"` trên `#search-input` -> bấm `#btn-search` | Bảng hiển thị ≥ 1 kết quả phù hợp | Lọc đúng cả 2 từ khóa | **Pass** |
| TC_SE_07 | `regression`, `crud` | Xóa dịch vụ vừa tạo (`dependsOnMethods`) | Bấm nút Xóa ở dòng `DV-<6 số>` vừa tạo | Hiển thị `#success-msg` `"Đã xóa dịch vụ thành công"`, dòng biến mất | Xóa thành công | **Pass** |
| TC_SE_08 | `smoke`, `auth` | Đăng xuất từ `/services` | Bấm `#btn-logout` | Chuyển hướng về `/login` | Quay về `/login` đúng | **Pass** |
| TC_SE_09 | `regression`, `crud` | **[BUG #3]** Sửa dịch vụ hiện có (`BR-SVC-07`) | Bấm `#btn-edit-1` -> đổi tên -> bấm `#btn-save` | Cập nhật bản ghi ID=1, hiển thị `#success-msg` | `services.jsp` dùng `name="serviceId"` thay vì `name="id"` -> báo lỗi `"Mã dịch vụ đã tồn tại: DV-001"` + tự động chụp screenshot | **Fail (Bug #3)** |
