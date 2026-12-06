package api;

import api.endpoints.MobileAuthEndpoint;
import api.endpoints.WebAuthEndpoint;
import utilities.ConfigUtils;

public final class ApiAuth {

    private ApiAuth() {
    }

    public static String webToken() {
        return WebAuthEndpoint.get(
                required(ConfigUtils.getMmpWebToken(), "MMP_WEB_TOKEN"),
                required(ConfigUtils.getMmpUsername(), "MMP_USERNAME"),
                required(ConfigUtils.getMmpPassword(), "MMP_PASSWORD")).token();
    }

    public static String mobileToken() {
        String osVersion = ConfigUtils.getAndroidPlatformVersion();
        return MobileAuthEndpoint.get(
                required(ConfigUtils.getAppUsername(), "APP_USERNAME"),
                required(ConfigUtils.getAppPassword(), "APP_PASSWORD"),
                osVersion != null ? osVersion : "16",
                ConfigUtils.getAppVersion()).token();
    }

    private static String required(String value, String key) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set " + key + " in .env");
        }
        return value;
    }
}
