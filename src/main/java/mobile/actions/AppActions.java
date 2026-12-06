package mobile.actions;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.InteractsWithApps;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.connection.ConnectionState;
import io.appium.java_client.android.connection.ConnectionStateBuilder;
import io.appium.java_client.android.connection.HasNetworkConnection;
import io.appium.java_client.appmanagement.ApplicationState;
import io.appium.java_client.remote.SupportsRotation;
import mobile.drivers.DriverFactory;
import mobile.drivers.DriverManager.Platform;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.ScreenOrientation;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utilities.logsUtils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class AppActions {

    private final AppiumDriver driver;

    public AppActions(AppiumDriver driver) {
        this.driver = driver;
    }

    private InteractsWithApps apps() {
        return (InteractsWithApps) driver;
    }

    private boolean isAndroid() {
        return DriverFactory.getPlatform() == Platform.ANDROID;
    }

    public String appId() {
        String id = DriverFactory.getManager().getAppId();
        if (id == null) {
            throw new IllegalStateException("App id unknown - set ANDROID_APP_PACKAGE / IOS_BUNDLE_ID in .env");
        }
        return id;
    }

    public void restartApp() {
        String id = appId();
        apps().terminateApp(id);
        apps().activateApp(id);
        logsUtils.info("Restarted " + id);
    }

    public void resetAppData() {
        String id = appId();
        if (!isAndroid()) {
            throw new UnsupportedOperationException(
                    "iOS cannot clear app data in place - reinstall with IOS_APP_PATH and noReset=false instead");
        }
        apps().terminateApp(id);
        driver.executeScript("mobile: clearApp", Map.of("appId", id));
        apps().activateApp(id);
        logsUtils.info("Cleared data and relaunched " + id);
    }

    public void terminateApp() {
        apps().terminateApp(appId());
    }

    public void activateApp() {
        apps().activateApp(appId());
    }

    public void sendToBackground(Duration duration) {
        apps().runAppInBackground(duration);
    }

    public ApplicationState appState() {
        return apps().queryAppState(appId());
    }

    public boolean isAppInForeground() {
        return appState() == ApplicationState.RUNNING_IN_FOREGROUND;
    }

    public void openDeepLink(String url) {
        String key = isAndroid() ? "package" : "bundleId";
        driver.executeScript("mobile: deepLink", Map.of("url", url, key, appId()));
        logsUtils.info("Opened deep link " + url);
    }

    public void pressBack() {
        driver.navigate().back();
    }

    public boolean isAlertPresent(Duration timeout) {
        try {
            new WebDriverWait(driver, timeout).until(ExpectedConditions.alertIsPresent());
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public String alertText() {
        return driver.switchTo().alert().getText();
    }

    public void acceptAlert() {
        try {
            driver.switchTo().alert().accept();
        } catch (NoAlertPresentException ignored) {
        }
    }

    public void dismissAlert() {
        try {
            driver.switchTo().alert().dismiss();
        } catch (NoAlertPresentException ignored) {
        }
    }

    public void setOrientation(ScreenOrientation orientation) {
        ((SupportsRotation) driver).rotate(orientation);
    }

    public ScreenOrientation orientation() {
        return ((SupportsRotation) driver).getOrientation();
    }

    public void setNetwork(boolean wifiOn, boolean dataOn) {
        if (!(driver instanceof AndroidDriver)) {
            throw new UnsupportedOperationException("Network toggling is only supported on Android");
        }
        ConnectionStateBuilder builder = new ConnectionStateBuilder();
        builder = wifiOn ? builder.withWiFiEnabled() : builder.withWiFiDisabled();
        builder = dataOn ? builder.withDataEnabled() : builder.withDataDisabled();
        ConnectionState state = ((HasNetworkConnection) driver).setConnection(builder.build());
        logsUtils.info("Network now: wifi=" + state.isWiFiEnabled() + ", data=" + state.isDataEnabled());
    }

    public void goOffline() {
        setNetwork(false, false);
    }

    public void goOnline() {
        setNetwork(true, true);
    }

    public ZoneOffset deviceZoneOffset() {
        Object offset = driver.executeScript("mobile: getDeviceTime", Map.of("format", "Z"));
        return ZoneOffset.of(offset.toString().trim());
    }

    public void shortenDisplay(double heightFraction) {
        Dimension size = driver.manage().window().getSize();
        adbShell("wm", "size", size.getWidth() + "x" + (int) (size.getHeight() * heightFraction));
        logsUtils.info("Display shortened to " + (int) (heightFraction * 100) + "% of its height");
    }

    public void resetDisplaySize() {
        adbShell("wm", "size", "reset");
    }

    public String installedAppVersion() {
        try {
            String dump = adbShell("dumpsys", "package", appId());
            java.util.regex.Matcher version = java.util.regex.Pattern.compile("versionName=(\\S+)").matcher(dump);
            return version.find() ? version.group(1) : "unknown";
        } catch (RuntimeException e) {
            return "unknown";
        }
    }

    private String adbShell(String... command) {
        if (!isAndroid()) {
            throw new UnsupportedOperationException("adb is Android only");
        }
        String androidHome = System.getenv("ANDROID_HOME");
        String adb = androidHome != null ? Paths.get(androidHome, "platform-tools", "adb").toString() : "adb";
        Object udid = driver.getCapabilities().getCapability("appium:udid");
        List<String> args = new ArrayList<>(List.of(adb, "-s", String.valueOf(udid), "shell"));
        args.addAll(List.of(command));
        try {
            Process process = new ProcessBuilder(args).redirectErrorStream(true).start();
            String output = new String(process.getInputStream().readAllBytes());
            if (!process.waitFor(30, TimeUnit.SECONDS) || process.exitValue() != 0) {
                throw new IllegalStateException("adb " + String.join(" ", command) + " failed: " + output);
            }
            return output;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
