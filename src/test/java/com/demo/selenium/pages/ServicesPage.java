package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ServicesPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By welcomeUser = By.id("welcome-user");
    private final By logoutButton = By.id("btn-logout");
    private final By codeInput = By.id("code");
    private final By nameInput = By.id("name");
    private final By feeInput = By.id("fee");
    private final By quotaInput = By.id("quota");
    private final By departmentInput = By.id("department");
    private final By saveButton = By.id("btn-save");
    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By successMsg = By.id("success-msg");
    private final By errorMsg = By.id("error-msg");
    private final By tableRows = By.cssSelector("#service-table tbody tr");

    public ServicesPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String getWelcomeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser)).getText();
    }

    public void fillAndSaveService(String code, String name, String fee, String quota, String department) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(codeInput)).clear();
        driver.findElement(codeInput).sendKeys(code);
        driver.findElement(nameInput).clear();
        driver.findElement(nameInput).sendKeys(name);
        driver.findElement(feeInput).clear();
        driver.findElement(feeInput).sendKeys(fee);
        driver.findElement(quotaInput).clear();
        driver.findElement(quotaInput).sendKeys(quota);
        driver.findElement(departmentInput).clear();
        driver.findElement(departmentInput).sendKeys(department);
        driver.findElement(saveButton).click();
    }

    public void search(String keyword) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput)).clear();
        driver.findElement(searchInput).sendKeys(keyword);
        driver.findElement(searchButton).click();
    }

    public void clickEditById(int id) {
        By editBtn = By.id("btn-edit-" + id);
        wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
    }

    public void updateNameAndSave(String newName) {
        WebElement nameEl = wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput));
        nameEl.clear();
        nameEl.sendKeys(newName);
        driver.findElement(saveButton).click();
    }

    public void clickDeleteByCode(String code) {
        By deleteBtn = By.cssSelector("tr[data-service-code='" + code + "'] button.btn-danger");
        wait.until(ExpectedConditions.elementToBeClickable(deleteBtn)).click();
    }

    public boolean hasServiceCode(String code) {
        List<WebElement> rows = driver.findElements(By.cssSelector("tr[data-service-code='" + code + "']"));
        return !rows.isEmpty();
    }

    public int getRowCount() {
        return driver.findElements(tableRows).size();
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMsg)).getText();
    }

    public boolean hasSuccessMessage() {
        return !driver.findElements(successMsg).isEmpty();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMsg)).getText();
    }

    public void logout() {
        wait.until(ExpectedConditions.elementToBeClickable(logoutButton)).click();
    }
}
