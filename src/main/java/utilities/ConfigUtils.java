package utilities;

import io.github.cdimascio.dotenv.Dotenv;

public class ConfigUtils {

    private static final Dotenv DOTENV = Dotenv.configure().ignoreIfMissing().load();

    private static String get(String sysProp, String envKey, String defaultValue) {
        String value = System.getProperty(sysProp);
        if (value == null || value.isBlank()) {
            value = DOTENV.get(envKey);
        }
        return (value == null || value.isBlank()) ? defaultValue : value.trim();
    }

    private static String get(String envKey) {
        return get(envKey, envKey, null);
    }

    public static String getPlatform() {
        return get("platform", "PLATFORM", "android");
    }

    public static String getAppiumUrl() {
        return get("appiumUrl", "APPIUM_URL", "http://127.0.0.1:4723");
    }

    public static String getAppiumAutostart() {
        return get("appiumAutostart", "APPIUM_AUTOSTART", "auto");
    }

    public static int getRetryCount() {
        return Integer.parseInt(get("retryCount", "RETRY_COUNT", "1"));
    }

    public static boolean isVideoRecordingEnabled() {
        return Boolean.parseBoolean(get("recordVideo", "RECORD_VIDEO", "true"));
    }

    public static String getAndroidDeviceName() {
        return get("deviceName", "ANDROID_DEVICE_NAME", null);
    }

    public static String getAndroidUdid() {
        return get("udid", "ANDROID_UDID", null);
    }

    public static String getAndroidPlatformVersion() {
        return get("ANDROID_PLATFORM_VERSION");
    }

    public static String getAndroidAppPath() {
        return get("appPath", "ANDROID_APP_PATH", null);
    }

    public static String getAndroidAppPackage() {
        return get("ANDROID_APP_PACKAGE");
    }

    public static String getAndroidAppActivity() {
        return get("ANDROID_APP_ACTIVITY");
    }

    public static String getIosDeviceName() {
        return get("deviceName", "IOS_DEVICE_NAME", null);
    }

    public static String getIosPlatformVersion() {
        return get("IOS_PLATFORM_VERSION");
    }

    public static String getIosUdid() {
        return get("udid", "IOS_UDID", null);
    }

    public static String getIosAppPath() {
        return get("appPath", "IOS_APP_PATH", null);
    }

    public static String getIosBundleId() {
        return get("IOS_BUNDLE_ID");
    }

    public static String getAppUsername() {
        return get("APP_USERNAME");
    }

    public static String getAppPassword() {
        return get("APP_PASSWORD");
    }

    public static String getMmpUsername() {
        return get("MMP_USERNAME");
    }

    public static String getMmpPassword() {
        return get("MMP_PASSWORD");
    }

    public static String getMmpWebToken() {
        return get("mmpWebToken", "MMP_WEB_TOKEN", null);
    }

    public static String getAppVersion() {
        return get("appVersion", "APP_VERSION", "11.24.0");
    }
}
