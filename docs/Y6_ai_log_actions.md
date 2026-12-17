# Y6 — Nhật ký Tương tác AI (AI Log Actions) — SOF309

> **Dự án:** Clinic Schedule Mini (`SOF309_KTNC`)  
> **Mục đích:** Lưu trữ đầy đủ lịch sử tương tác với AI qua 5 giai đoạn bắt buộc của Y6: (1) Thiết kế Test Case & Test Plan (Gen AI + RAG), (2) Viết Page Object & Test Script, (3) Xử lý lỗi & Debug, (4) Viết GitHub Actions, (5) Tối ưu & Review.

---

## Giai đoạn 1: Thiết kế Test Case & Test Plan (Gen AI + RAG)

### Prompt gốc
> Hãy đọc kỹ `BUSINESS_RULES.md` và `README.md` (nguồn đặc tả chuẩn duy nhất). Không sửa code DEV trong `src/main/`. Hãy:
> 1. Lập Test Plan ngắn gọn cho dự án Clinic Schedule Mini.
> 2. Thiết kế bộ ≥ 28 Test Cases chi tiết (phân vùng tương đương, giá trị biên, negative test) chia rõ 3 phần: JUnit 5 (Service), TestNG (Servlet + group `smoke`), Selenium POM (E2E UI).
> 3. Phân tách rõ test Pass vào `test/success/{junit,testng,selenium}` và test Fail (phát hiện Bug theo `BUSINESS_RULES.md`) vào `test/fail/{junit,testng,selenium}`.

### Phiên bản AI sinh ra (tóm tắt)
- AI phân tích 3 module: `AuthService`, `ClinicService`, `BillingService`, 4 Servlet (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ServiceServlet`) và 3 trang JSP (`login.jsp`, `register.jsp`, `services.jsp`).
- AI đối chiếu code DEV với `BUSINESS_RULES.md` và phát hiện 3 sai khác (Seeded Bugs):
  1. `BillingService.java:48` — `BHYT20` kiểm tra ngưỡng `subtotal >= 1_000_000` thay vì `afterBulk >= 1_000_000` (`BR-BILL-03`).
  2. `ServiceServlet.java:47` — `doPost()` thiếu kiểm tra `isAuthenticated(req)` (`BR-SVC-01`).
  3. `services.jsp:53` — `<input type="hidden" id="service-id" name="serviceId">` sai tên tham số `id` (`BR-SVC-07`).
- Đề xuất 37 Test Cases (17 JUnit, 11 TestNG, 9 Selenium).

### Phiên bản chỉnh sửa của sinh viên
- Chuẩn hóa lại cấu trúc package `com.demo.success.{junit,testng,selenium}` và `com.demo.fail.{junit,testng,selenium}` để vừa đúng yêu cầu phân loại `success/fail`, vừa khớp hoàn toàn pattern `**/junit/**/*Test*.java`, `**/testng/**/*Test*.java`, `**/selenium/**/*Test*.java` trong `pom.xml`.
- Bổ sung dữ liệu động theo timestamp (`user_<6 số>`, `DV-<6 số>`) cho Selenium để chạy lặp lại nhiều lần không lỗi trùng dữ liệu trên RAM.
- Cập nhật đầy đủ vào [testcase.md](../testcase.md) và [AI_EVIDENCE.md](../AI_EVIDENCE.md).

---

## Giai đoạn 2: Viết Page Object & Test Script

### Prompt gốc
> Hãy viết code kiểm thử hoàn chỉnh cho 3 công cụ:
> - **JUnit 5:** `AuthServiceTest`, `ClinicServiceTest`, `BillingServiceSuccessTest`, `BillingServiceFailTest` (dùng `@BeforeEach` gọi `DataStore.getInstance().reset()`, `@ParameterizedTest`).
> - **TestNG + Mockito:** `AuthServletTestNG`, `ServiceServletSuccessTestNG`, `ServiceServletFailTestNG` + cấu hình `testng.xml`, phân nhóm `smoke` và `regression`.
> - **Selenium POM:** `LoginPage`, `RegisterPage`, `ServicesPage`, `BaseSeleniumTest` (hỗ trợ headless Chrome, `@DataProvider`, `dependsOnMethods`, tự động chụp screenshot khi fail vào `docs/screenshots/`, xuất Extent Report vào `docs/reports/extent-selenium-report.html`).

### Code AI sinh ra vs Code cuối
- **JUnit 5:**
  - `src/test/java/com/demo/success/junit/AuthServiceTest.java` (15 executions — Pass)
  - `src/test/java/com/demo/success/junit/ClinicServiceTest.java` (5 executions — Pass)
  - `src/test/java/com/demo/success/junit/BillingServiceSuccessTest.java` (8 executions — Pass)
  - `src/test/java/com/demo/fail/junit/BillingServiceFailTest.java` (1 execution — Fail phát hiện Bug #1)
- **TestNG:**
  - `src/test/java/com/demo/success/testng/AuthServletTestNG.java` (7 TC, 4 `smoke` — Pass)
  - `src/test/java/com/demo/success/testng/ServiceServletSuccessTestNG.java` (3 TC, 1 `smoke` — Pass)
  - `src/test/java/com/demo/fail/testng/ServiceServletFailTestNG.java` (1 TC — Fail phát hiện Bug #2)
  - `testng.xml`: cập nhật `<packages>` trỏ tới cả `com.demo.success.testng` và `com.demo.fail.testng`.
- **Selenium POM:**
  - `src/test/java/com/demo/selenium/pages/{LoginPage,RegisterPage,ServicesPage,BaseSeleniumTest}.java`
  - `src/test/java/com/demo/success/selenium/{AuthSeleniumTest,ServiceCrudSeleniumTest}.java`
  - `src/test/java/com/demo/fail/selenium/ServiceUpdateFailSeleniumTest.java` (Fail phát hiện Bug #3 + chụp ảnh màn hình lỗi).

---

## Giai đoạn 3: Xử lý lỗi & Debug

### Log lỗi thực tế gặp phải khi chạy TestNG trên JDK 25
```text
org.mockito.exceptions.base.MockitoException:
Mockito cannot mock this class: class com.demo.service.AuthService.
Java : 25
Underlying exception : org.mockito.exceptions.base.MockitoException: Could not modify all classes [class com.demo.service.AuthService, class java.lang.Object]
```

### Phân tích & Cách AI hỗ trợ
- **Nguyên nhân:** Máy local cài JDK 25.0.1 trong khi `pom.xml` dùng `mockito-core:5.14.2` (kèm `byte-buddy-agent:1.15.4`), vốn chưa bật hỗ trợ bytecode version của JDK 25 theo mặc định.
- **Giải pháp AI đề xuất:** Truyền cờ JVM `-DargLine="-Dnet.bytebuddy.experimental=true"` khi chạy `mvn test -Ptestng` trên JDK 25 (còn trên GitHub Actions CI chạy JDK 17 chuẩn theo `pom.xml` nên không gặp lỗi này).
- **Kết quả sau khi áp dụng:**
  - `mvn test -Ptestng -Dgroups=smoke "-DargLine=-Dnet.bytebuddy.experimental=true"` -> **5/5 Passed (BUILD SUCCESS)**.
  - `mvn test -Ptestng "-DargLine=-Dnet.bytebuddy.experimental=true"` -> **10 Passed, 1 Failed (đúng Bug #2)**.

---

## Giai đoạn 4: Viết GitHub Actions Workflow (Y5)

### File YAML đã tạo: `.github/workflows/ci.yml`
- **Trigger:** Tự động kích hoạt khi `push` / `pull_request` vào `main`/`master`, hỗ trợ chạy tay qua `workflow_dispatch`.
- **Giải thích từng bước:**
  1. `actions/checkout@v4` & `actions/setup-java@v4` (Temurin JDK 17 + Maven cache).
  2. **Smoke Gate:** Chạy `mvn test -Ptestng -Dgroups=smoke` bắt buộc xanh để xác nhận luồng cốt lõi ổn định.
  3. **JUnit 5 & Full TestNG:** Chạy full suite (có `continue-on-error: true` vì chứa các test cố tình bắt Seeded Bug #1 và #2 theo `BUSINESS_RULES.md`) và gom Surefire/TestNG HTML reports vào `docs/reports/`.
  4. **Embedded Tomcat + Selenium Headless:** Khởi chạy nền `mvn compile exec:java`, poll `http://localhost:8080/login` đến khi sẵn sàng rồi chạy `mvn test -Pselenium -Dheadless=true`.
  5. **Upload Artifacts (`if: always()`):** Dùng `actions/upload-artifact@v4` đẩy toàn bộ `target/surefire-reports/`, `docs/reports/` (gồm Extent Report) và `docs/screenshots/` lên GitHub Actions Artifacts.

---

## Giai đoạn 5: Tối ưu & Review Code

| # | Đề xuất cải tiến từ AI | Quyết định của sinh viên | Lý do |
| :---: | :--- | :---: | :--- |
| 1 | Sử dụng `WebDriverWait` + `ExpectedConditions` trong toàn bộ Page Objects thay cho `Thread.sleep` | **Chấp nhận** | Giảm flaky test trên CI và tăng tốc độ thực thi Selenium. |
| 2 | Lưu báo cáo theo thư mục `docs/reports/{junit,testng,selenium}` và ảnh lỗi vào `docs/screenshots/` | **Chấp nhận** | Dễ kiểm tra khi bảo vệ và upload gọn lên GitHub Actions Artifacts. |
| 3 | Tách `smoke` group thành bước gate riêng trên CI trước khi chạy full suite có seeded bugs | **Chấp nhận** | Đảm bảo CI kiểm soát được luồng smoke phải Pass 100% trong khi vẫn thu thập đủ báo cáo cho 3 Bug phát hiện được. |
| 4 | Không sửa `src/main/` dù đã biết chính xác 3 vị trí lỗi | **Chấp nhận** | Tuân thủ tuyệt đối nguyên tắc đề bài SOF309 trong `README.md`. |
