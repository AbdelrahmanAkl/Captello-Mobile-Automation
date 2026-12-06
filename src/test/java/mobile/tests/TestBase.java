package mobile.tests;

import io.appium.java_client.AppiumDriver;
import listeners.FailureEvidenceListener;
import mobile.actions.AppActions;
import mobile.drivers.AppiumServerManager;
import mobile.drivers.DeviceConfig;
import mobile.drivers.DriverFactory;
import mobile.pages.HomeScreen;
import mobile.pages.LoginScreen;
import org.openqa.selenium.Capabilities;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import utilities.AllureEnvironment;
import utilities.ConfigUtils;
import utilities.FailureArtifacts;
import utilities.ScreenRecorder;
import utilities.logsUtils;

import java.net.MalformedURLException;
import java.time.Duration;

@Listeners(FailureEvidenceListener.class)
public class TestBase {

    private static final Duration APP_START_TIMEOUT = Duration.ofSeconds(60);

    @BeforeSuite(alwaysRun = true)
    public void startAppiumServer() {
        AppiumServerManager.startIfNeeded();
    }

    @BeforeMethod(alwaysRun = true)
    @Parameters({"platform", "deviceName", "udid", "platformVersion", "appiumUrl",
            "systemPort", "chromedriverPort", "wdaLocalPort"})
    public void startDriver(@Optional String platform, @Optional String deviceName, @Optional String udid,
                            @Optional String platformVersion, @Optional String appiumUrl,
                            @Optional String systemPort, @Optional String chromedriverPort,
                            @Optional String wdaLocalPort) throws MalformedURLException {
        DeviceConfig config = DeviceConfig.forPlatform(platform)
                .withDeviceName(deviceName)
                .withUdid(udid)
                .withPlatformVersion(platformVersion)
                .withAppiumUrl(appiumUrl)
                .withSystemPort(systemPort)
                .withChromedriverPort(chromedriverPort)
                .withWdaLocalPort(wdaLocalPort);

        AppiumServerManager.startIfNeeded();
        AppiumDriver driver = DriverFactory.start(config);
        recordEnvironment(config, driver.getCapabilities());
        ScreenRecorder.start(driver);
    }

    protected AppiumDriver getDriver() {
        return DriverFactory.getDriver();
    }

    protected HomeScreen openAppSignedIn() {
        new AppActions(getDriver()).restartApp();
        HomeScreen homeScreen = new HomeScreen(getDriver());
        LoginScreen loginScreen = new LoginScreen(getDriver());
        long deadline = System.currentTimeMillis() + APP_START_TIMEOUT.toMillis();
        while (System.currentTimeMillis() < deadline) {
            homeScreen.dismissSystemPromptIfShown(Duration.ofSeconds(1));
            if (homeScreen.isDisplayed(Duration.ofSeconds(2))) {
                return homeScreen.waitUntilShown(Duration.ofSeconds(2));
            }
            if (loginScreen.isDisplayed(Duration.ofSeconds(2))) {
                return loginScreen.login(ConfigUtils.getAppUsername(), ConfigUtils.getAppPassword());
            }
        }
        throw new IllegalStateException("Captello showed neither the Events screen nor the sign-in screen within "
                + APP_START_TIMEOUT.toSeconds() + "s of starting");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        try {
            if (DriverFactory.hasDriver()) {
                AppiumDriver driver = DriverFactory.getDriver();
                boolean collected = Boolean.TRUE.equals(result.getAttribute(FailureEvidenceListener.ARTIFACTS_COLLECTED));
                if (collected) {
                    ScreenRecorder.stop(driver);
                } else if (result.getStatus() == ITestResult.FAILURE || result.getStatus() == ITestResult.SKIP) {
                    FailureArtifacts.collect(driver, result.getName());
                } else {
                    ScreenRecorder.stop(driver);
                }
            }
        } catch (RuntimeException e) {
            logsUtils.warn("Collecting test artifacts failed: " + e.getMessage());
        } finally {
            closeApp();
            DriverFactory.quit();
        }
    }

    private void closeApp() {
        if (!DriverFactory.hasDriver()) {
            return;
        }
        try {
            new AppActions(DriverFactory.getDriver()).terminateApp();
        } catch (RuntimeException e) {
            logsUtils.warn("Closing the app failed: " + e.getMessage());
        }
    }

    @AfterSuite(alwaysRun = true)
    public void stopAppiumServer() {
        AllureEnvironment.write();
        AppiumServerManager.stop();
    }

    private void recordEnvironment(DeviceConfig config, Capabilities caps) {
        String prefix = config.getPlatform().name();
        AllureEnvironment.put(prefix + ".device", config.getDeviceName());
        Object version = caps.getCapability("platformVersion");
        AllureEnvironment.put(prefix + ".os", version != null ? version.toString() : config.getPlatformVersion());
        AllureEnvironment.put(prefix + ".app", DriverFactory.getManager().getAppId());
        AllureEnvironment.put(prefix + ".app.version", new AppActions(DriverFactory.getDriver()).installedAppVersion());
        AllureEnvironment.put("Appium server", config.getAppiumUrl());
    }
}
