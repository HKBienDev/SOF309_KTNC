# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan Ngắn gọn (Y2)
- **Mục tiêu:** Đảm bảo chất lượng phần mềm *Clinic Schedule Mini* ở cả 3 tầng (Unit/Service, Controller/Servlet, E2E UI) bám sát đặc tả `BUSINESS_RULES.md`, phát hiện trung thực các lỗi tiềm ẩn mà không chỉnh sửa code DEV (`src/main/`).
- **Phạm vi kiểm thử:**
  - **JUnit 5 (`com.demo.{success,fail}.junit`):** `AuthService`, `ClinicService`, `BillingService` (phân vùng tương đương, giá trị biên, negative test).
  - **TestNG + Mockito (`com.demo.{success,fail}.testng`):** `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ServiceServlet` + phân nhóm `smoke` / `regression`.
  - **Selenium WebDriver POM (`com.demo.{success,fail}.selenium`):** Luồng E2E `register.jsp`, `login.jsp`, `services.jsp` (CRUD + Search + `@DataProvider` + `dependsOnMethods` + Screenshot on failure + ExtentReports).
- **Môi trường & Công cụ:** Java 17 (chạy trên JDK 25 local / JDK 17 CI), Maven 3.10+, Embedded Tomcat 10.1, JUnit 5.11.4, TestNG 7.10.2, Mockito 5.14.2, Selenium 4.27.0 (Chrome Headless), ExtentReports 5.1.2, GitHub Actions.
- **Chiến lược dữ liệu test:**
  - Unit Test gọi `DataStore.getInstance().reset()` trong `@BeforeEach` để cô lập trạng thái.
  - Selenium sinh dữ liệu động gắn timestamp (`user_<6 số>`, `DV-<6 số>` đúng regex `^[A-Z0-9-]{3,15}$`) để chạy lại nhiều lần không trùng lặp.
- **Tiêu chí hoàn thành (Exit Criteria):** ≥ 28 Test Cases (thực hiện 37 TC), xuất đầy đủ Surefire/TestNG/Extent Report + Screenshot lỗi, workflow GitHub Actions chạy tự động và upload Artifacts.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

> Xem đầy đủ lịch sử tương tác chi tiết tại [docs/Y6_ai_log_actions.md](docs/Y6_ai_log_actions.md).

### Giai đoạn 1: Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case (Gen AI + RAG)
- **Prompt đã dùng:** Nạp toàn bộ `BUSINESS_RULES.md` và `README.md` làm ngữ cảnh RAG, yêu cầu AI thiết kế Test Plan ngắn gọn và ≥ 28 Test Case chia 3 nhóm JUnit 5, TestNG (`smoke`/`regression`), Selenium POM áp dụng phân vùng tương đương và giá trị biên.
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - *AI làm tốt:* Phủ đủ tất cả quy tắc `BR-AUTH-01..04`, `BR-SVC-01..07`, `BR-BILL-01..04`, đặc biệt xác định đúng điểm biên giữa `subtotal` và `afterBulk` của `BHYT20`.
  - *Hiệu chỉnh của sinh viên:* Bổ sung phân tách rõ cấu trúc `success/` và `fail/` cho từng công cụ, chuẩn hóa mã dịch vụ động `DV-<6 số>` cho Selenium để chạy lặp lại nhiều lần không lỗi trùng mã.

### Giai đoạn 2: Sinh code JUnit 5 (Service & Biên)
- **Prompt đã dùng:** Yêu cầu sinh Unit Test JUnit 5 gọn nhẹ cho `AuthService`, `ClinicService`, `BillingService` sử dụng `@BeforeEach` (`DataStore.getInstance().reset()`) và `@ParameterizedTest` (`@CsvSource`, `@ValueSource`).
- **Kết quả AI & Hiệu chỉnh của sinh viên:** Sinh 4 class test (`AuthServiceTest`, `ClinicServiceTest`, `BillingServiceSuccessTest`, `BillingServiceFailTest`) với 29 test executions (28 Pass, 1 Fail phát hiện Bug #1).

### Giai đoạn 3: Sinh code TestNG + Mockito (Servlet & `smoke`)
- **Prompt đã dùng:** Yêu cầu sinh TestNG test cho 4 Servlet dùng Mockito mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher`, gắn `groups = {"smoke", "regression"}` và cấu hình `testng.xml`.
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - *Xử lý lỗi & Debug với AI:* Khi chạy trên máy local dùng JDK 25, Mockito 5.14.2 (ByteBuddy 1.15.4) báo `MockitoException: Could not modify all classes [AuthService]`. Sau khi đưa stack trace cho AI phân tích, nguyên nhân là ByteBuddy 1.15.4 chưa bật hỗ trợ classfile JDK 25 mặc định -> khắc phục bằng `-DargLine="-Dnet.bytebuddy.experimental=true"` (trên CI chạy JDK 17 chuẩn không cần cờ này). Kết quả: `smoke` 5/5 Pass; full TestNG 10 Pass, 1 Fail (Bug #2).

### Giai đoạn 4: Sinh code Selenium POM + Screenshot/ExtentReport
- **Prompt đã dùng:** Yêu cầu xây dựng Page Object Model (`LoginPage`, `RegisterPage`, `ServicesPage`, `BaseSeleniumTest`), áp dụng `@DataProvider`, `dependsOnMethods`, headless Chrome, tự động chụp ảnh màn hình khi fail vào `docs/screenshots/` và xuất `docs/reports/extent-selenium-report.html`.
- **Kết quả AI & Hiệu chỉnh của sinh viên:** Tách riêng `ServiceUpdateFailSeleniumTest` vào package `com.demo.fail.selenium` để bắt đúng Bug #3 (`services.jsp` dùng `name="serviceId"` thay vì `name="id"`) và tự động lưu screenshot bằng chứng vào `docs/screenshots/`.

### Giai đoạn 5: Đối soát Bug thực tế, CI/CD & AI Code Review
- **Các bug phát hiện được (Fail đúng theo `BUSINESS_RULES.md`):**
  1. **Bug #1 (`BillingService.java:48` — vi phạm `BR-BILL-03`):** Kiểm tra ngưỡng `>= 1_000_000` của `BHYT20` trên `subtotal` thay vì `afterBulk`. Input `(350_000, 3, "BHYT20")` có `afterBulk = 945_000 < 1M`, lẽ ra trả `945_000` nhưng DEV trả `756_000`.
  2. **Bug #2 (`ServiceServlet.java:47` — vi phạm `BR-SVC-01`):** `doPost()` thiếu kiểm tra `isAuthenticated(req)`, cho phép request chưa đăng nhập vẫn thực hiện xóa/thêm/sửa dịch vụ thay vì redirect `/login`.
  3. **Bug #3 (`services.jsp:53` — vi phạm `BR-SVC-07`):** Input hidden `#service-id` đặt `name="serviceId"` trong khi `ServiceServlet.doPost()` đọc `req.getParameter("id")`, khiến thao tác Sửa bị hiểu nhầm thành Tạo mới và báo lỗi trùng mã.
- **GitHub Actions CI (`.github/workflows/ci.yml`):** Tự động chạy `smoke` gate, chạy JUnit/TestNG/Selenium (khởi động nền `AppServer` + headless Chrome) và upload toàn bộ report + screenshot lên GitHub Actions Artifacts.
- **AI Code Review & Quyết định:**
  - *Đề xuất 1:* Dùng `WebDriverWait` thay `Thread.sleep` trong Page Objects -> **Chấp nhận** (đã áp dụng ở toàn bộ `*Page.java`).
  - *Đề xuất 2:* Thêm `continue-on-error: true` cho các job chạy full suite có chứa seeded bug test trên CI để vẫn upload được đủ Artifacts (Surefire, Extent Report, Screenshot) trong khi giữ `smoke` group là gate bắt buộc xanh -> **Chấp nhận**.
