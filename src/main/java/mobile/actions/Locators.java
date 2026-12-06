package mobile.actions;

import io.appium.java_client.AppiumBy;
import mobile.drivers.DriverFactory;
import mobile.drivers.DriverManager.Platform;
import org.openqa.selenium.By;

public class Locators {

    private static boolean isIos() {
        return DriverFactory.getPlatform() == Platform.IOS;
    }

    public static By testId(String id) {
        if (isIos()) {
            return AppiumBy.accessibilityId(id);
        }
        return AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"" + id + "\")");
    }

    public static By accessibilityLabel(String label) {
        return AppiumBy.accessibilityId(label);
    }

    public static By text(String text) {
        if (isIos()) {
            return AppiumBy.iOSNsPredicateString("label == \"" + text + "\" OR value == \"" + text + "\"");
        }
        return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + text + "\")");
    }

    public static By textContains(String text) {
        if (isIos()) {
            return AppiumBy.iOSNsPredicateString("label CONTAINS \"" + text + "\" OR value CONTAINS \"" + text + "\"");
        }
        return AppiumBy.androidUIAutomator("new UiSelector().textContains(\"" + text + "\")");
    }

    public static By platform(By android, By ios) {
        return isIos() ? ios : android;
    }
}
