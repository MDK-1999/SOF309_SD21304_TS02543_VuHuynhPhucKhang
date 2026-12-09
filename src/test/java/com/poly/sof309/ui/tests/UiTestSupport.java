package com.poly.sof309.ui.tests;

import java.time.Duration;
import java.util.UUID;
import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.RegisterPage.Registration;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import static org.testng.Assert.assertEquals;

abstract class UiTestSupport {
    protected final String baseUrl = System.getProperty("gearastral.ui.baseUrl", "http://127.0.0.1:8080")
            .replaceFirst("/+$", "");
    protected final String staffUser = System.getProperty("gearastral.ui.staffUser", "demostaff");
    protected final String staffPassword = System.getProperty("gearastral.ui.staffPassword", "GearDemo123");
    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public final void openChrome() {
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments("--window-size=1440,1000");
        if (Boolean.getBoolean("gearastral.ui.headless")) {
            options.addArguments("--headless=new", "--disable-dev-shm-usage");
        }
        String chromeBinary = System.getProperty("gearastral.ui.chromeBinary");
        if (chromeBinary != null && !chromeBinary.isBlank()) {
            options.setBinary(chromeBinary);
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
    }

    @AfterMethod(alwaysRun = true)
    public final void closeChrome() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }

    protected Registration sampleAccount() {
        String username = "gearqa" + runId();
        return new Registration("Khách kiểm thử", username, "GearUiTest123",
                username + "@example.test", "0901234567", "123 Đường Kiểm Thử");
    }

    protected void loginAsStaff() {
        LoginPage login = new LoginPage(driver, baseUrl);
        login.open();
        login.login(staffUser, staffPassword);

        String dashboard = baseUrl + "/dashboard";
        assertEquals(login.waitForLoginResult(dashboard), dashboard,
                "Đăng nhập nhân viên phải chuyển đến dashboard");
    }

    protected String runId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
