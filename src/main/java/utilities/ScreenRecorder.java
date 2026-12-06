package utilities;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.AndroidStartScreenRecordingOptions;
import io.appium.java_client.ios.IOSStartScreenRecordingOptions;
import io.appium.java_client.screenrecording.CanRecordScreen;
import io.qameta.allure.Allure;

import java.io.ByteArrayInputStream;
import java.time.Duration;
import java.util.Base64;

public final class ScreenRecorder {

    private static final Duration MAX_LENGTH = Duration.ofMinutes(10);

    private ScreenRecorder() {
    }

    public static void start(AppiumDriver driver) {
        if (!ConfigUtils.isVideoRecordingEnabled() || !(driver instanceof CanRecordScreen)) {
            return;
        }
        try {
            if (driver instanceof AndroidDriver) {
                ((CanRecordScreen) driver).startRecordingScreen(
                        new AndroidStartScreenRecordingOptions().withTimeLimit(MAX_LENGTH));
            } else {
                ((CanRecordScreen) driver).startRecordingScreen(
                        new IOSStartScreenRecordingOptions().withTimeLimit(MAX_LENGTH));
            }
        } catch (RuntimeException e) {
            logsUtils.warn("Screen recording not started: " + e.getMessage());
        }
    }

    public static byte[] stop(AppiumDriver driver) {
        if (!ConfigUtils.isVideoRecordingEnabled() || !(driver instanceof CanRecordScreen)) {
            return null;
        }
        try {
            String base64 = ((CanRecordScreen) driver).stopRecordingScreen();
            return (base64 == null || base64.isEmpty()) ? null : Base64.getMimeDecoder().decode(base64);
        } catch (RuntimeException e) {
            logsUtils.warn("Screen recording not stopped: " + e.getMessage());
            return null;
        }
    }

    public static void stopAndAttach(AppiumDriver driver, String name) {
        byte[] video = stop(driver);
        if (video != null) {
            Allure.addAttachment(name + " - video", "video/mp4", new ByteArrayInputStream(video), ".mp4");
        }
    }
}
