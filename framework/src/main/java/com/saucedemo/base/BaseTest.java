package com.saucedemo.base;

import com.saucedemo.config.Config;
import com.saucedemo.config.TestUser;
import com.saucedemo.driver.DriverFactory;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.Reporter;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Base class for every UI test.
 * <p>
 * A fresh browser is opened before each test method and closed after it, so tests are
 * independent of each other (no shared cart, cookies or login state). The driver is kept
 * in a ThreadLocal, which makes the suite safe to run with TestNG {@code parallel="methods"}.
 */
public abstract class BaseTest {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    @BeforeMethod(alwaysRun = true)
    public void openBrowser() {
        DRIVER.set(DriverFactory.create(Config.browser(), Config.headless()));
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser(ITestResult result) {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            return;
        }
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                saveScreenshot(driver, result);
            }
        } finally {
            driver.quit();
            DRIVER.remove();
        }
    }

    protected WebDriver driver() {
        return DRIVER.get();
    }

    protected LoginPage openLoginPage() {
        return new LoginPage(driver()).open();
    }

    protected InventoryPage loginAs(TestUser user) {
        return openLoginPage().loginAs(user.username(), user.password());
    }

    private static void saveScreenshot(WebDriver driver, ITestResult result) {
        try {
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path target = Path.of("target", "screenshots",
                    result.getTestClass().getRealClass().getSimpleName()
                            + "_" + result.getMethod().getMethodName()
                            + "_" + System.currentTimeMillis() + ".png");
            Files.createDirectories(target.getParent());
            Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            Reporter.log("Screenshot saved: " + target.toAbsolutePath(), true);
        } catch (IOException | RuntimeException e) {
            // A failed screenshot must never hide the real test failure.
            Reporter.log("Could not save screenshot: " + e.getMessage(), true);
        }
    }
}
