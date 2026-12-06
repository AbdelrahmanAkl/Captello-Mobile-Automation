package utilities;

import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ScreenshotUtils {

    public static void captureFailureScreenshot(WebDriver driver, String screenshotName) {
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Path destination = Paths.get("./screenshots", screenshotName + ".png");
            Files.createDirectories(destination.getParent());
            Files.write(destination, png);
            Allure.addAttachment(screenshotName, "image/png", new ByteArrayInputStream(png), ".png");
        } catch (IOException | RuntimeException e) {
            logsUtils.error("Could not capture screenshot: " + e.getMessage());
        }
    }
}
