package utilities;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.remote.SupportsContextSwitching;
import io.qameta.allure.Allure;
import org.openqa.selenium.logging.LogEntry;

import java.util.List;
import java.util.stream.Collectors;

public final class FailureArtifacts {

    private static final int DEVICE_LOG_LINES = 300;

    private FailureArtifacts() {
    }

    public static void collect(AppiumDriver driver, String testName) {
        ScreenshotUtils.captureFailureScreenshot(driver, testName);
        attachContextAndSource(driver, testName);
        attachDeviceLog(driver, testName);
        ScreenRecorder.stopAndAttach(driver, testName);
    }

    private static void attachContextAndSource(AppiumDriver driver, String testName) {
        try {
            String context = ((SupportsContextSwitching) driver).getContext();
            Allure.addAttachment(testName + " - context", "text/plain", String.valueOf(context));
            String type = context != null && context.startsWith("WEBVIEW") ? "text/html" : "text/xml";
            String extension = type.equals("text/html") ? ".html" : ".xml";
            Allure.addAttachment(testName + " - page source", type,
                    new java.io.ByteArrayInputStream(driver.getPageSource().getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                    extension);
        } catch (RuntimeException e) {
            logsUtils.warn("Page source not captured: " + e.getMessage());
        }
    }

    private static void attachDeviceLog(AppiumDriver driver, String testName) {
        String logType = driver instanceof AndroidDriver ? "logcat" : "syslog";
        try {
            List<LogEntry> entries = driver.manage().logs().get(logType).getAll();
            String tail = entries.stream()
                    .skip(Math.max(0, entries.size() - DEVICE_LOG_LINES))
                    .map(LogEntry::toString)
                    .collect(Collectors.joining(System.lineSeparator()));
            Allure.addAttachment(testName + " - " + logType, "text/plain", tail);
        } catch (RuntimeException e) {
            logsUtils.warn(logType + " not captured: " + e.getMessage());
        }
    }
}
