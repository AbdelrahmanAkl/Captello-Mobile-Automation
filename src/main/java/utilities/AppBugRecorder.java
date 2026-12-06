package utilities;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Allure;
import mobile.actions.AppActions;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.logging.LogEntry;
import org.testng.ITestResult;
import org.testng.Reporter;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public final class AppBugRecorder {

    private static final Path BUGS_DIR = Path.of("Test-Outputs", "Bugs");
    private static final int DEVICE_LOG_LINES = 300;
    private static final DateTimeFormatter LOCAL_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss xxx");
    private static final DateTimeFormatter FOLDER_TIME = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private AppBugRecorder() {
    }

    public static String record(AppiumDriver driver, String bug, String step, String appMessage, Duration afterOpening) {
        ZonedDateTime now = ZonedDateTime.now();
        String shownAfter = afterOpening == null ? "unknown" : afterOpening.toSeconds() + "s";
        String test = currentTestName();
        String appVersion = new AppActions(driver).installedAppVersion();
        String slug = bug.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        Path folder = BUGS_DIR.resolve(slug).resolve(now.format(FOLDER_TIME) + "-" + test.replaceAll("[^A-Za-z0-9.]+", "_"));

        String summary = String.join(System.lineSeparator(),
                "Bug:            " + bug,
                "When (local):   " + now.format(LOCAL_TIME),
                "When (UTC):     " + now.withZoneSameInstant(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT),
                "Test:           " + test,
                "Step:           " + step,
                "Shown after:    " + shownAfter,
                "App message:    " + appMessage,
                "App version:    " + appVersion,
                "Device:         " + driver.getCapabilities().getCapability("appium:deviceName"),
                "Evidence:       " + folder.toAbsolutePath());

        try {
            Files.createDirectories(folder);
            Files.writeString(folder.resolve("summary.txt"), summary);
            save(folder.resolve("screenshot.png"), driver.getScreenshotAs(OutputType.BYTES), "screenshot", "image/png", ".png");
            save(folder.resolve("page-source.xml"), driver.getPageSource().getBytes(StandardCharsets.UTF_8),
                    "page source", "text/xml", ".xml");
            save(folder.resolve("device-log.txt"), deviceLog(driver).getBytes(StandardCharsets.UTF_8),
                    "device log", "text/plain", ".txt");
            byte[] video = ScreenRecorder.stop(driver);
            if (video != null) {
                save(folder.resolve("screen-recording.mp4"), video, "screen recording", "video/mp4", ".mp4");
                ScreenRecorder.start(driver);
            }
            Files.writeString(BUGS_DIR.resolve(slug + ".log"),
                    String.join(" | ", now.format(LOCAL_TIME), test, step, "shown after " + shownAfter,
                            "\"" + appMessage + "\"", "app " + appVersion, folder.toString()) + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save the evidence of '" + bug + "'", e);
        }
        Allure.addAttachment(bug + " - summary", "text/plain", summary);
        logsUtils.warn("App bug recorded: " + bug + " during " + step + " (" + test + "); evidence in " + folder);
        return bug + " - " + step + " (shown after " + shownAfter + "), at "
                + now.format(LOCAL_TIME) + " (app " + appVersion + "): \"" + appMessage + "\". Evidence: " + folder;
    }

    private static void save(Path file, byte[] content, String label, String type, String extension) throws IOException {
        Files.write(file, content);
        Allure.addAttachment(label, type, new ByteArrayInputStream(content), extension);
    }

    private static String currentTestName() {
        ITestResult result = Reporter.getCurrentTestResult();
        if (result == null || result.getMethod() == null) {
            return "unknown-test";
        }
        return result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
    }

    private static String deviceLog(AppiumDriver driver) {
        String logType = driver instanceof AndroidDriver ? "logcat" : "syslog";
        try {
            List<LogEntry> entries = driver.manage().logs().get(logType).getAll();
            return entries.stream()
                    .skip(Math.max(0, entries.size() - DEVICE_LOG_LINES))
                    .map(LogEntry::toString)
                    .collect(Collectors.joining(System.lineSeparator()));
        } catch (RuntimeException e) {
            return logType + " not available: " + e.getMessage();
        }
    }
}
