package mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.HasOnScreenKeyboard;
import mobile.actions.AppActions;
import mobile.actions.ContextActions;
import mobile.actions.ElementActions;
import mobile.actions.GestureActions;
import mobile.actions.WaitActions;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;
import utilities.AppBugRecorder;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.List;
import java.util.function.BooleanSupplier;

public abstract class BasePage {

    private static final double SWITCH_ON_RED_SHARE = 0.02;
    private static final By SYSTEM_PROMPT_DECLINE_BUTTON = AppiumBy.xpath(
            "//*[starts-with(@resource-id, 'com.android.permissioncontroller:id/permission_deny')"
                    + " or @resource-id='android:id/autofill_save_no']");
    private static final By MMP_LOAD_ERROR = AppiumBy.xpath("//android.widget.TextView[@text='MMP could not load']");
    private static final By MMP_LOAD_ERROR_DETAILS = AppiumBy.xpath(
            "//android.widget.TextView[@text='MMP could not load']/following::android.widget.TextView[1]");

    protected final AppiumDriver driver;
    protected final ElementActions elementActions;
    protected final WaitActions waitActions;
    protected final GestureActions gestureActions;
    protected final ContextActions contextActions;
    protected final AppActions appActions;

    protected BasePage(AppiumDriver driver) {
        this.driver = driver;
        this.elementActions = new ElementActions(driver);
        this.waitActions = new WaitActions(driver);
        this.gestureActions = new GestureActions(driver);
        this.contextActions = new ContextActions(driver);
        this.appActions = new AppActions(driver);
    }

    public boolean dismissSystemPromptIfShown(Duration timeout) {
        if (elementActions.isElementDisplayed(SYSTEM_PROMPT_DECLINE_BUTTON, timeout)) {
            elementActions.tap(SYSTEM_PROMPT_DECLINE_BUTTON);
            return true;
        }
        return false;
    }

    protected boolean waitForMmpScreen(String step, BooleanSupplier shown, Duration timeout) {
        long started = System.currentTimeMillis();
        long deadline = started + timeout.toMillis();
        while (System.currentTimeMillis() < deadline) {
            if (shown.getAsBoolean()) {
                return true;
            }
            if (!driver.findElements(MMP_LOAD_ERROR).isEmpty()) {
                List<WebElement> details = driver.findElements(MMP_LOAD_ERROR_DETAILS);
                String appMessage = details.isEmpty() ? "" : details.get(0).getText();
                String record = AppBugRecorder.record(driver, "MMP could not load", step, appMessage,
                        Duration.ofMillis(System.currentTimeMillis() - started));
                throw new AssertionError("Captello bug: " + record + " (Retry not pressed)");
            }
        }
        return false;
    }

    protected void dismissKeyboard(By neutralElement) {
        if (driver instanceof HasOnScreenKeyboard keyboard && !keyboard.isKeyboardShown()) {
            return;
        }
        elementActions.tap(neutralElement);
    }

    protected boolean isSwitchOn(By toggle) {
        WebElement element = gestureActions.scrollToElement(toggle, GestureActions.Direction.DOWN, 5);
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(element.getScreenshotAs(OutputType.BYTES)));
            int red = 0;
            int total = 0;
            for (int x = 0; x < image.getWidth(); x += 2) {
                for (int y = 0; y < image.getHeight(); y += 2) {
                    Color color = new Color(image.getRGB(x, y));
                    total++;
                    if (color.getRed() > 180 && color.getGreen() < 100 && color.getBlue() < 100) {
                        red++;
                    }
                }
            }
            return total > 0 && (double) red / total > SWITCH_ON_RED_SHARE;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read the switch's screenshot", e);
        }
    }

    protected static By inputAfterLabel(String label) {
        return inputAfterLabel("", label);
    }

    protected static By inputAfterLabel(String scope, String label) {
        return AppiumBy.xpath("(" + scope + "//android.widget.TextView[@text='" + label + "']"
                + "/following-sibling::android.view.View[1]//android.widget.EditText)[1]");
    }

    protected static By labelledInput(String label) {
        return AppiumBy.xpath("(//*[@text='" + label + "' and substring(@resource-id, string-length(@resource-id) - 5) = '-label']"
                + "/following-sibling::*[1]//android.widget.EditText)[1]");
    }

    protected static By valueAfterLabel(String label) {
        return AppiumBy.xpath("(//android.widget.TextView[@text='" + label + "']/following-sibling::*[1]"
                + "/descendant-or-self::android.widget.TextView[normalize-space(@text) != ''])[1]");
    }
}
