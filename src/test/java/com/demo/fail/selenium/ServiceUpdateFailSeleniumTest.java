package com.demo.fail.selenium;

import com.demo.selenium.pages.BaseSeleniumTest;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ServicesPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Test phát hiện Seeded Bug #3 trong services.jsp theo đặc tả BR-SVC-07:
 * Khi bấm nút Sửa (#btn-edit-1), form nạp id vào #service-id, bấm Lưu (#btn-save)
 * phải cập nhật đúng bản ghi đó.
 * Thực tế DEV: input hidden đặt name="serviceId" trong khi ServiceServlet đọc req.getParameter("id")
 * -> bị hiểu nhầm là tạo mới -> lỗi trùng mã "Mã dịch vụ đã tồn tại: DV-001" -> FAIL + chụp screenshot!
 */
public class ServiceUpdateFailSeleniumTest extends BaseSeleniumTest {

    @Test(groups = {"regression", "crud"}, description = "TC_SE_09 [BUG #3]: Sửa dịch vụ hiện có phải cập nhật bản ghi thay vì báo lỗi trùng mã (BR-SVC-07)")
    public void testUpdateExistingServiceMustSucceed() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin123");

        ServicesPage servicesPage = new ServicesPage(driver);
        servicesPage.clickEditById(1);
        servicesPage.updateNameAndSave("Khám Tổng Quát (Đã Sửa)");

        // Theo BR-SVC-07: phải hiển thị thông báo cập nhật thành công
        // Thực tế DEV: hiển thị #error-msg "Mã dịch vụ đã tồn tại: DV-001" -> FAIL!
        Assert.assertTrue(servicesPage.hasSuccessMessage(),
                "Theo BR-SVC-07, bấm Sửa rồi Lưu phải cập nhật thành công (thực tế gặp lỗi: "
                        + (servicesPage.hasSuccessMessage() ? "" : servicesPage.getErrorMessage()) + ")");
    }
}
