# Bug Report

## BUG-01: Mã ưu đãi BHYT20 kiểm tra ngưỡng trên `subtotal` thay vì `afterBulk` (vi phạm BR-BILL-03)

| Trường | Nội dung |
|---|---|
| **Bug ID** | BUG-01 (Seeded Bug #1) |
| **Tiêu đề** | `BillingService.calculateBill()` áp dụng giảm giá `BHYT20` sai điều kiện ngưỡng `1_000_000` |
| **Mức độ nghiêm trọng (Severity)** | High (Sai lệch tính toán tiền thanh toán) |
| **Độ ưu tiên (Priority)** | High |
| **Trạng thái (Status)** | Open |
| **Module / Thành phần** | Billing (`com.demo.service.BillingService`) |
| **File & Dòng lỗi** | `src/main/java/com/demo/service/BillingService.java` (dòng 48) |
| **Test case phát hiện** | `TC_JU_17` – `com.demo.fail.junit.BillingServiceFailTest#testBhyt20ShouldCheckAfterBulkNotSubtotal` |
| **Ngày phát hiện** | 2026-12-17 |

### 1. Mô tả lỗi
Theo đặc tả nghiệp vụ **BR-BILL-03**, mã bảo hiểm `BHYT20` (giảm 20%, tối đa `600_000`) chỉ được áp dụng khi số tiền **sau khi trừ giảm giá gói lượt** (`afterBulk`) đạt ngưỡng `>= 1_000_000`.

Tuy nhiên, trong `BillingService.calculateBill()` dòng 48, mã nguồn hiện đang kiểm tra điều kiện trên `subtotal` (trước khi trừ giảm giá gói lượt):

```java
case "BHYT20":
    if (subtotal >= MIN_AFTER_BULK_FOR_BHYT20) {
        insuranceDiscount = Math.min(afterBulk * 0.20, MAX_BHYT20_DISCOUNT);
    }
    break;
```

### 2. Các bước tái hiện (Steps to Reproduce)
1. Gọi `new BillingService().calculateBill(350_000, 3, "BHYT20")`, hoặc chạy test:
   ```bash
   mvn test -Dtest=BillingServiceFailTest
   ```
2. Hệ thống tính:
   - `subtotal` = `350_000 * 3` = `1_050_000`
   - `bulkDiscountRate` = `10%` (vì `qty = 3 >= 3`) → `afterBulk` = `945_000`

### 3. Kết quả mong đợi (Expected Result)
Vì `afterBulk = 945_000 < 1_000_000`, `BHYT20` **không** được áp dụng. Hàm phải trả về **`945000.0`**.

### 4. Kết quả thực tế (Actual Result)
Do kiểm tra `subtotal >= 1_000_000` (`1_050_000 >= 1_000_000` là đúng), hệ thống vẫn áp dụng giảm thêm 20% và trả về **`756000.0`**.

Log lỗi JUnit:
```text
BillingServiceFailTest.testBhyt20ShouldCheckAfterBulkNotSubtotal:26
Theo BR-BILL-03, BHYT20 chỉ áp dụng khi afterBulk >= 1_000_000 (expected 945_000, không phải 756_000)
==> expected: <945000.0> but was: <756000.0>
```

### 5. Đề xuất hướng sửa (Suggested Fix)
Tại `src/main/java/com/demo/service/BillingService.java` dòng 48, đổi `subtotal` thành `afterBulk`:

```java
if (afterBulk >= MIN_AFTER_BULK_FOR_BHYT20) {
```
