package mobile.drivers;

import io.appium.java_client.AppiumDriver;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;

public abstract class DriverManager {

    protected final DeviceConfig config;
    protected AppiumDriver driver;

    protected DriverManager(DeviceConfig config) {
        this.config = config;
    }

    protected abstract void createDriver() throws MalformedURLException;

    public abstract Platform getPlatform();

    public abstract String getAppId();

    public DeviceConfig getConfig() {
        return config;
    }

    protected URL appiumServerUrl() throws MalformedURLException {
        return URI.create(config.getAppiumUrl()).toURL();
    }

    public void quitDriver() {
        if (null != driver) {
            driver.quit();
            driver = null;
        }
    }

    public AppiumDriver getDriver() throws MalformedURLException {
        if (null == driver) {
            createDriver();
        }
        return driver;
    }

    protected Object capability(String name) {
        Object value = driver.getCapabilities().getCapability(name);
        return value != null ? value : driver.getCapabilities().getCapability("appium:" + name);
    }

    public enum Platform {
        ANDROID,
        IOS
    }
}
