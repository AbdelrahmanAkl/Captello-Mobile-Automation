package mobile.drivers;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import utilities.logsUtils;

import java.net.MalformedURLException;
import java.nio.file.Paths;
import java.time.Duration;

public class AndroidDriverManager extends DriverManager {

    public AndroidDriverManager(DeviceConfig config) {
        super(config);
    }

    @Override
    protected void createDriver() throws MalformedURLException {
        UiAutomator2Options options = new UiAutomator2Options()
                .setNewCommandTimeout(Duration.ofSeconds(120))
                .setAutoGrantPermissions(true)
                .setEnsureWebviewsHavePages(true)
                .setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(120))
                .setUiautomator2ServerInstallTimeout(Duration.ofSeconds(120))
                .setAdbExecTimeout(Duration.ofSeconds(60));

        if (config.getDeviceName() != null) {
            options.setDeviceName(config.getDeviceName());
        }
        String udid = config.getUdid() != null ? config.getUdid() : config.getDeviceName();
        if (udid != null) {
            options.setUdid(udid);
        }
        if (config.getPlatformVersion() != null) {
            options.setPlatformVersion(config.getPlatformVersion());
        }
        if (config.getSystemPort() != null) {
            options.setSystemPort(config.getSystemPort());
        }
        if (config.getChromedriverPort() != null) {
            options.setChromedriverPort(config.getChromedriverPort());
        }

        if (config.getAppPath() != null) {
            options.setApp(Paths.get(config.getAppPath()).toAbsolutePath().toString());
        } else {
            if (config.getAppPackage() == null) {
                throw new IllegalStateException("Set ANDROID_APP_PATH or ANDROID_APP_PACKAGE in .env");
            }
            options.setAppPackage(config.getAppPackage());
            if (config.getAppActivity() != null) {
                options.setAppActivity(config.getAppActivity());
            }
            options.setNoReset(true);
            options.amend("appium:autoLaunch", false);
        }

        logsUtils.info("Starting Android session: " + config);
        driver = new AndroidDriver(appiumServerUrl(), options);
    }

    @Override
    public Platform getPlatform() {
        return Platform.ANDROID;
    }

    @Override
    public String getAppId() {
        if (config.getAppPackage() != null) {
            return config.getAppPackage();
        }
        Object fromSession = capability("appPackage");
        return fromSession != null ? fromSession.toString() : null;
    }
}
