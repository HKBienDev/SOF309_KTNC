package com.demo.success.selenium;

import com.demo.selenium.pages.BaseSeleniumTest;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ServicesPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class ServiceCrudSeleniumTest extends BaseSeleniumTest {

    private String createdCode;

    private ServicesPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin123");
        return new ServicesPage(driver);
    }

    @Test(groups = {"smoke", "crud"}, description = "TC_SE_05: Thêm mới dịch vụ khám thành công trên giao diện /services")
    public void testCreateServiceSuccess() {
        ServicesPage servicesPage = loginAsAdmin();
        String suffix = String.valueOf(System.currentTimeMillis() % 1_000_000L);
        createdCode = "DV-" + suffix;

        servicesPage.fillAndSaveService(createdCode, "Siêu Âm Tim 4D", "350000", "25", "Tim mạch");

        Assert.assertTrue(servicesPage.getSuccessMessage().contains("Thêm dịch vụ mới thành công"));
        Assert.assertTrue(servicesPage.hasServiceCode(createdCode), "Bảng phải hiển thị dịch vụ mới tạo");
    }

    @DataProvider(name = "searchKeywords")
    public Object[][] searchKeywords() {
        return new Object[][]{
                {"DV-001", "DV-001"},
                {"Tim mạch", "DV-00"}
        };
    }

    @Test(groups = {"regression", "crud"}, dependsOnMethods = "testCreateServiceSuccess",
            dataProvider = "searchKeywords", description = "TC_SE_06: Data-Driven tìm kiếm dịch vụ trên /services")
    public void testSearchServiceDataDriven(String keyword, String expectedCodePrefix) {
        ServicesPage servicesPage = new ServicesPage(driver);
        servicesPage.search(keyword);

        Assert.assertTrue(servicesPage.getRowCount() >= 1,
                "Kết quả tìm kiếm cho '" + keyword + "' (kỳ vọng có " + expectedCodePrefix + ") phải >= 1 dòng");
    }

    @Test(groups = {"regression", "crud"}, dependsOnMethods = "testSearchServiceDataDriven",
            description = "TC_SE_07: Xóa dịch vụ vừa tạo thành công")
    public void testDeleteServiceSuccess() {
        ServicesPage servicesPage = new ServicesPage(driver);
        servicesPage.search("");
        Assert.assertTrue(servicesPage.hasServiceCode(createdCode));

        servicesPage.clickDeleteByCode(createdCode);

        Assert.assertTrue(servicesPage.getSuccessMessage().contains("Đã xóa dịch vụ thành công"));
        Assert.assertFalse(servicesPage.hasServiceCode(createdCode), "Dịch vụ đã xóa không còn trong bảng");
    }

    @Test(groups = {"smoke", "auth"}, dependsOnMethods = "testDeleteServiceSuccess",
            description = "TC_SE_08: Đăng xuất từ /services chuyển hướng về /login")
    public void testLogoutRedirectsToLogin() {
        ServicesPage servicesPage = new ServicesPage(driver);
        servicesPage.logout();

        Assert.assertTrue(driver.getCurrentUrl().contains("/login"), "Sau khi đăng xuất phải quay về /login");
    }
}
