package com.demo.fail.junit;

import com.demo.service.BillingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Test phát hiện Seeded Bug #1 trong BillingService.calculateBill() theo đặc tả BR-BILL-03:
 * Điều kiện áp dụng BHYT20 là afterBulk >= 1_000_000 (sau khi đã trừ giảm giá gói lượt),
 * nhưng code DEV đang kiểm tra subtotal >= 1_000_000.
 */
@DisplayName("JUnit 5 - BillingService Defect Detection (Fail - Bug #1)")
class BillingServiceFailTest {

    @Test
    @DisplayName("TC_JU_17 [BUG #1]: BHYT20 không được áp dụng khi subtotal >= 1M nhưng afterBulk < 1M (BR-BILL-03)")
    void testBhyt20ShouldCheckAfterBulkNotSubtotal() {
        BillingService billingService = new BillingService();
        // fee = 350_000, qty = 3 -> subtotal = 1_050_000 (>= 1M)
        // bulkDiscount = 10% -> afterBulk = 945_000 (< 1M)
        // Theo BR-BILL-03: afterBulk < 1_000_000 nên KHÔNG giảm thêm BHYT20 -> expected = 945_000
        // Thực tế DEV: kiểm tra subtotal >= 1M nên giảm thêm 20% -> trả về 756_000 -> FAIL!
        double actual = billingService.calculateBill(350_000, 3, "BHYT20");
        assertEquals(945_000, actual,
                "Theo BR-BILL-03, BHYT20 chỉ áp dụng khi afterBulk >= 1_000_000 (expected 945_000, không phải 756_000)");
    }
}
