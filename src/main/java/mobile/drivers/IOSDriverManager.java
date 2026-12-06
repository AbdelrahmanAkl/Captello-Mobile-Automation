package mobile.drivers;

import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import utilities.logsUtils;

import java.net.MalformedURLException;
import java.nio.file.Paths;
import java.time.Duration;

public class IOSDriverManager extends DriverManager {

    public IOSDriverManager(DeviceConfig config) {
        super(config);
    }

    @Override
    protected void createDriver() throws MalformedURLException {
        XCUITestOptions options = new XCUITestOptions()
                .setNewCommandTimeout(Duration.ofSeconds(120))
                .setAutoAcceptAlerts(true)
                .setWebviewConnectTimeout(Duration.ofSeconds(20));

        if (config.getDeviceName() != null) {
            options.setDeviceName(config.getDeviceName());
        }
        if (config.getPlatformVersion() != null) {
            options.setPlatformVersion(config.getPlatformVersion());
        }
        if (config.getUdid() != null) {
            options.setUdid(config.getUdid());
        }
        if (config.getWdaLocalPort() != null) {
            options.setWdaLocalPort(config.getWdaLocalPort());
        }

        if (config.getAppPath() != null) {
            options.setApp(Paths.get(config.getAppPath()).toAbsolutePath().toString());
        } else {
            if (config.getBundleId() == null) {
                throw new IllegalStateException("Set IOS_APP_PATH or IOS_BUNDLE_ID in .env");
            }
            options.setBundleId(config.getBundleId());
            options.setNoReset(true);
        }

        logsUtils.info("Starting iOS session: " + config);
        driver = new IOSDriver(appiumServerUrl(), options);
    }

    @Override
    public Platform getPlatform() {
        return Platform.IOS;
    }

    @Override
    public String getAppId() {
        if (config.getBundleId() != null) {
            return config.getBundleId();
        }
        Object fromSession = capability("bundleId");
        return fromSession != null ? fromSession.toString() : null;
    }
}
