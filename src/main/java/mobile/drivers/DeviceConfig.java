package mobile.drivers;

import mobile.drivers.DriverManager.Platform;
import utilities.ConfigUtils;

public class DeviceConfig {

    private Platform platform;
    private String appiumUrl;
    private String deviceName;
    private String udid;
    private String platformVersion;
    private String appPath;
    private String appPackage;
    private String appActivity;
    private Integer systemPort;
    private Integer chromedriverPort;
    private String bundleId;
    private Integer wdaLocalPort;

    public static DeviceConfig fromConfig() {
        return forPlatform(ConfigUtils.getPlatform());
    }

    public static DeviceConfig forPlatform(String platformName) {
        DeviceConfig c = new DeviceConfig();
        c.platform = parsePlatform(isSet(platformName) ? platformName : ConfigUtils.getPlatform());
        c.appiumUrl = ConfigUtils.getAppiumUrl();
        if (c.platform == Platform.IOS) {
            c.deviceName = ConfigUtils.getIosDeviceName();
            c.udid = ConfigUtils.getIosUdid();
            c.platformVersion = ConfigUtils.getIosPlatformVersion();
            c.appPath = ConfigUtils.getIosAppPath();
            c.bundleId = ConfigUtils.getIosBundleId();
        } else {
            c.deviceName = ConfigUtils.getAndroidDeviceName();
            c.udid = ConfigUtils.getAndroidUdid();
            c.platformVersion = ConfigUtils.getAndroidPlatformVersion();
            c.appPath = ConfigUtils.getAndroidAppPath();
            c.appPackage = ConfigUtils.getAndroidAppPackage();
            c.appActivity = ConfigUtils.getAndroidAppActivity();
        }
        return c;
    }

    static Platform parsePlatform(String value) {
        try {
            return Platform.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unsupported platform: " + value + " (use android or ios)", e);
        }
    }

    static boolean isSet(String value) {
        return value != null && !value.isBlank() && !"null".equalsIgnoreCase(value.trim());
    }

    private static Integer toInt(String value) {
        return isSet(value) ? Integer.valueOf(value.trim()) : null;
    }

    public DeviceConfig withAppiumUrl(String v) { if (isSet(v)) appiumUrl = v; return this; }
    public DeviceConfig withDeviceName(String v) { if (isSet(v)) deviceName = v; return this; }
    public DeviceConfig withUdid(String v) { if (isSet(v)) udid = v; return this; }
    public DeviceConfig withPlatformVersion(String v) { if (isSet(v)) platformVersion = v; return this; }
    public DeviceConfig withSystemPort(String v) { if (isSet(v)) systemPort = toInt(v); return this; }
    public DeviceConfig withChromedriverPort(String v) { if (isSet(v)) chromedriverPort = toInt(v); return this; }
    public DeviceConfig withWdaLocalPort(String v) { if (isSet(v)) wdaLocalPort = toInt(v); return this; }

    public Platform getPlatform() { return platform; }
    public String getAppiumUrl() { return appiumUrl; }
    public String getDeviceName() { return deviceName; }
    public String getUdid() { return udid; }
    public String getPlatformVersion() { return platformVersion; }
    public String getAppPath() { return appPath; }
    public String getAppPackage() { return appPackage; }
    public String getAppActivity() { return appActivity; }
    public Integer getSystemPort() { return systemPort; }
    public Integer getChromedriverPort() { return chromedriverPort; }
    public String getBundleId() { return bundleId; }
    public Integer getWdaLocalPort() { return wdaLocalPort; }

    @Override
    public String toString() {
        return platform + " | device=" + deviceName + (udid != null ? " (" + udid + ")" : "")
                + (platformVersion != null ? " | os=" + platformVersion : "") + " | server=" + appiumUrl;
    }
}
