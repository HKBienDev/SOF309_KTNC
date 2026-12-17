package com.demo.success.junit;

import com.demo.service.BillingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - BillingService Unit Tests (Success)")
class BillingServiceSuccessTest {

    private BillingService billingService;

    @BeforeEach
    void setUp() {
        billingService = new BillingService();
    }

    @Test
    @DisplayName("TC_JU_13: Kiểm tra đầu vào không hợp lệ (fee <= 0, qty <= 0, qty > 50, mã ưu đãi sai)")
    void testInvalidInputsThrowException() {
        assertThrows(IllegalArgumentException.class, () -> billingService.calculateBill(0, 1, null));
        assertThrows(IllegalArgumentException.class, () -> billingService.calculateBill(100_000, 0, null));
        assertThrows(IllegalArgumentException.class, () -> billingService.calculateBill(100_000, 51, null));
        assertThrows(IllegalArgumentException.class, () -> billingService.calculateBill(100_000, 2, "INVALID_CODE"));
    }

    @ParameterizedTest
    @DisplayName("TC_JU_14: Giảm giá theo gói số lượt (0%, 10%, 15%) không dùng mã bảo hiểm (BR-BILL-02)")
    @CsvSource({
            "200000, 1, 200000",
            "200000, 2, 400000",
            "200000, 3, 540000",
            "200000, 5, 900000",
            "200000, 6, 1020000"
    })
    void testBulkDiscountBoundaries(double fee, int qty, double expected) {
        assertEquals(expected, billingService.calculateBill(fee, qty, ""));
    }

    @Test
    @DisplayName("TC_JU_15: Áp dụng mã BHYT20 đủ điều kiện (afterBulk >= 1M) và trần giảm 600.000 VNĐ")
    void testBhyt20ValidAndCap() {
        // afterBulk = 500_000 * 2 = 1_000_000 -> giảm 20% = 200_000 -> còn 800_000
        assertEquals(800_000, billingService.calculateBill(500_000, 2, "BHYT20"));

        // afterBulk = 2_000_000 * 2 = 4_000_000 -> 20% = 800_000 -> trần 600_000 -> còn 3_400_000
        assertEquals(3_400_000, billingService.calculateBill(2_000_000, 2, "bhyt20"));
    }

    @Test
    @DisplayName("TC_JU_16: Áp dụng mã VIPCARE (30%, không ngưỡng tối thiểu) và trần giảm 1.200.000 VNĐ")
    void testVipCareValidAndCap() {
        // afterBulk = 200_000 * 2 = 400_000 -> giảm 30% = 120_000 -> còn 280_000
        assertEquals(280_000, billingService.calculateBill(200_000, 2, "VIPCARE"));

        // afterBulk = 3_000_000 * 2 = 6_000_000 -> 30% = 1_800_000 -> trần 1_200_000 -> còn 4_800_000
        assertEquals(4_800_000, billingService.calculateBill(3_000_000, 2, "vipcare"));
    }
}
