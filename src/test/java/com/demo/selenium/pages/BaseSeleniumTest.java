package com.demo.selenium.pages;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class BaseSeleniumTest {
    protected static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:8080");
    protected static ExtentReports extent;
    protected WebDriver driver;
    protected ExtentTest test;

    @BeforeSuite(alwaysRun = true)
    public void initExtentReport() {
        if (extent == null) {
            Path reportDir = Paths.get("docs", "reports");
            try {
                Files.createDirectories(reportDir);
            } catch (IOException ignored) {
            }
            ExtentSparkReporter spark = new ExtentSparkReporter(
                    reportDir.resolve("extent-selenium-report.html").toString());
            spark.config().setReportName("Clinic Schedule Mini - Selenium E2E Report");
            spark.config().setDocumentTitle("SOF309 Selenium Test Report");
            extent = new ExtentReports();
            extent.attachReporter(spark);
        }
    }

    @BeforeClass(alwaysRun = true)
    public void setUpDriver() {
        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1280,900");
        driver = new ChromeDriver(options);
    }

    @BeforeMethod(alwaysRun = true)
    public void startExtentTest(Method method) {
        if (extent != null) {
            test = extent.createTest(getClass().getSimpleName() + "." + method.getName());
        }
    }

    @AfterMethod(alwaysRun = true)
    public void captureResultAndScreenshotOnFailure(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            String screenshotPath = takeScreenshot("FAIL_" + result.getName());
            if (test != null) {
                test.fail(result.getThrowable());
                if (screenshotPath != null) {
                    test.addScreenCaptureFromPath(screenshotPath);
                }
            }
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            if (test != null) {
                test.pass("Test passed");
            }
        } else if (result.getStatus() == ITestResult.SKIP) {
            if (test != null) {
                test.skip("Test skipped");
            }
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDownDriver() {
        if (driver != null) {
            driver.quit();
        }
    }

    @AfterSuite(alwaysRun = true)
    public void flushExtentReport() {
        if (extent != null) {
            extent.flush();
        }
    }

    protected String takeScreenshot(String prefix) {
        if (driver == null) {
            return null;
        }
        try {
            Path dir = Paths.get("docs", "screenshots");
            Files.createDirectories(dir);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path dest = dir.resolve(prefix + "_" + timestamp + ".png");
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            return dest.toAbsolutePath().toString();
        } catch (Exception e) {
            return null;
        }
    }
}
