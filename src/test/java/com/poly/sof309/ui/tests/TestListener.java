package com.poly.sof309.ui.tests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

public final class TestListener implements ITestListener {
    @Override
    public void onTestFailure(ITestResult result) {
        if (!(result.getInstance() instanceof UiTestSupport test)
                || !(test.driver instanceof TakesScreenshot camera)) {
            Reporter.log("Không có phiên Chrome để chụp ảnh cho " + result.getName(), true);
            return;
        }

        try {
            byte[] png = camera.getScreenshotAs(OutputType.BYTES);
            Path directory = Files.createDirectories(
                    Path.of(System.getProperty("gearastral.ui.screenshotDir", "screenshots")));
            String name = result.getTestClass().getRealClass().getSimpleName()
                    + "." + result.getName() + "-" + UUID.randomUUID() + ".png";
            Path screenshot = Files.write(directory.resolve(name), png, StandardOpenOption.CREATE_NEW);
            Reporter.log("Ảnh khi test thất bại: " + screenshot, true);
        } catch (IOException | WebDriverException | SecurityException e) {
            Reporter.log("Không lưu được ảnh cho " + result.getName() + ": " + e.getMessage(), true);
        }
    }
}
