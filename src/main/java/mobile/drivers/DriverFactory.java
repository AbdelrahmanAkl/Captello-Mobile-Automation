package mobile.drivers;

import io.appium.java_client.AppiumDriver;
import mobile.drivers.DriverManager.Platform;

import java.net.MalformedURLException;

public final class DriverFactory {

    private static final ThreadLocal<DriverManager> MANAGER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static AppiumDriver start(DeviceConfig config) throws MalformedURLException {
        quit();
        DriverManager manager = DriverManagerFactory.getManager(config);
        MANAGER.set(manager);
        return manager.getDriver();
    }

    public static AppiumDriver getDriver() {
        DriverManager manager = MANAGER.get();
        if (manager == null || manager.driver == null) {
            throw new IllegalStateException("No Appium session on this thread. Did TestBase start one?");
        }
        return manager.driver;
    }

    public static boolean hasDriver() {
        DriverManager manager = MANAGER.get();
        return manager != null && manager.driver != null;
    }

    public static DriverManager getManager() {
        return MANAGER.get();
    }

    public static Platform getPlatform() {
        DriverManager manager = MANAGER.get();
        return manager != null ? manager.getPlatform() : Platform.ANDROID;
    }

    public static void quit() {
        DriverManager manager = MANAGER.get();
        if (manager != null) {
            try {
                manager.quitDriver();
            } finally {
                MANAGER.remove();
            }
        }
    }
}
