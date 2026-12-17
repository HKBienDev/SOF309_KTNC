package com.demo.success.selenium;

import com.demo.selenium.pages.BaseSeleniumTest;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import com.demo.selenium.pages.ServicesPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class AuthSeleniumTest extends BaseSeleniumTest {

    @Test(groups = {"smoke", "auth"}, description = "TC_SE_01: Đăng ký tài khoản mới thành công chuyển hướng về /login?registered=true")
    public void testRegisterSuccess() {
        String suffix = String.valueOf(System.currentTimeMillis() % 1_000_000L);
        String username = "user_" + suffix;
        String email = username + "@clinic.vn";

        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register(username, email, "Pass123", "Pass123");

        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"), "Phải chuyển hướng về /login");
        Assert.assertTrue(loginPage.getSuccessMessage().contains("thành công"));
    }

    @Test(groups = {"regression", "auth"}, description = "TC_SE_02: Đăng ký thất bại khi mật khẩu xác nhận không khớp")
    public void testRegisterMismatchPassword() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register("bad_confirm_user", "badconfirm@clinic.vn", "Pass123", "Other123");

        Assert.assertTrue(registerPage.getErrorMessage().contains("không khớp"));
    }

    @Test(groups = {"smoke", "auth"}, description = "TC_SE_03: Đăng nhập thành công với tài khoản admin")
    public void testLoginSuccess() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin123");

        ServicesPage servicesPage = new ServicesPage(driver);
        Assert.assertTrue(driver.getCurrentUrl().contains("/services"), "Phải chuyển hướng sang /services");
        Assert.assertTrue(servicesPage.getWelcomeText().contains("admin"));
        servicesPage.logout();
    }

    @DataProvider(name = "invalidLoginData")
    public Object[][] invalidLoginData() {
        return new Object[][]{
                {"admin", "WrongPass1", "không đúng"},
                {"locked", "Locked123", "khóa"}
        };
    }

    @Test(groups = {"regression", "auth"}, dataProvider = "invalidLoginData",
            description = "TC_SE_04: Data-Driven đăng nhập thất bại (sai mật khẩu & tài khoản bị khóa)")
    public void testLoginInvalidDataDriven(String username, String password, String expectedErrorFragment) {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login(username, password);

        String actualError = loginPage.getErrorMessage();
        Assert.assertTrue(actualError.toLowerCase().contains(expectedErrorFragment.toLowerCase()),
                "Thông báo lỗi thực tế: " + actualError);
    }
}
