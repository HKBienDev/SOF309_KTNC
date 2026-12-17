package com.demo.success.junit;

import com.demo.model.MedicalService;
import com.demo.repository.DataStore;
import com.demo.service.ClinicService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - ClinicService Unit Tests (Success)")
class ClinicServiceTest {

    private ClinicService clinicService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        clinicService = new ClinicService();
    }

    @Test
    @DisplayName("TC_JU_08: Tạo dịch vụ mới hợp lệ và chuẩn hóa mã in hoa (BR-SVC-02)")
    void testCreateServiceSuccessAndNormalizeCode() {
        MedicalService created = clinicService.create("  dv-099 ", "Đo Điện Tâm Đồ", 250_000, 30, "Tim mạch");
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("DV-099", created.getCode());
        assertEquals("Đo Điện Tâm Đồ", created.getName());
    }

    @Test
    @DisplayName("TC_JU_09: Tạo dịch vụ trùng mã (không phân biệt hoa thường) ném IllegalArgumentException")
    void testCreateDuplicateCodeThrows() {
        assertThrows(
                IllegalArgumentException.class,
                () -> clinicService.create("dv-001", "Dịch vụ trùng", 200_000, 10, "Nội tổng quát")
        );
    }

    @Test
    @DisplayName("TC_JU_10: Kiểm tra giá trị biên fee (0, 50_000_000, 50_000_001) và quota (-1, 0, 200, 201)")
    void testCreateFeeAndQuotaBoundaries() {
        // Hợp lệ tại biên
        MedicalService minQuota = clinicService.create("DV-B01", "Dịch vụ biên min", 1, 0, "Nội");
        assertEquals(0, minQuota.getQuota());

        MedicalService maxBoundary = clinicService.create("DV-B02", "Dịch vụ biên max", 50_000_000, 200, "Ngoại");
        assertEquals(50_000_000, maxBoundary.getFee());
        assertEquals(200, maxBoundary.getQuota());

        // Vượt biên -> ném ngoại lệ
        assertThrows(IllegalArgumentException.class,
                () -> clinicService.create("DV-E01", "Phí bằng 0", 0, 10, "Nội"));
        assertThrows(IllegalArgumentException.class,
                () -> clinicService.create("DV-E02", "Phí vượt 50M", 50_000_001, 10, "Nội"));
        assertThrows(IllegalArgumentException.class,
                () -> clinicService.create("DV-E03", "Quota âm", 100_000, -1, "Nội"));
        assertThrows(IllegalArgumentException.class,
                () -> clinicService.create("DV-E04", "Quota vượt 200", 100_000, 201, "Nội"));
    }

    @Test
    @DisplayName("TC_JU_11: Tìm kiếm dịch vụ theo từ khóa và khi từ khóa rỗng (BR-SVC-07)")
    void testSearchServices() {
        List<MedicalService> all = clinicService.search("");
        assertEquals(5, all.size());

        List<MedicalService> byCode = clinicService.search("dv-001");
        assertEquals(1, byCode.size());
        assertEquals("DV-001", byCode.get(0).getCode());
    }

    @Test
    @DisplayName("TC_JU_12: Cập nhật và xóa dịch vụ hợp lệ / ID không tồn tại")
    void testUpdateAndDeleteService() {
        MedicalService updated = clinicService.update(1, "DV-001", "Khám Tổng Quát VIP", 300_000, 50, "Nội tổng quát");
        assertEquals("Khám Tổng Quát VIP", updated.getName());

        clinicService.delete(1);
        assertNull(clinicService.findById(1));

        assertThrows(IllegalArgumentException.class,
                () -> clinicService.update(999, "DV-999", "Không tồn tại", 100_000, 10, "Nội"));
        assertThrows(IllegalArgumentException.class,
                () -> clinicService.delete(999));
    }
}
