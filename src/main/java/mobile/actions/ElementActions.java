package mobile.actions;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.HasOnScreenKeyboard;
import io.appium.java_client.HidesKeyboard;
import org.openqa.selenium.*;

import java.time.Duration;

public class ElementActions {

    private final AppiumDriver driver;
    private final WaitActions waitActions;

    public ElementActions(AppiumDriver driver) {
        this.driver = driver;
        waitActions = new WaitActions(driver);
    }

    public WebElement findElement(By locator) {
        return driver.findElement(locator);
    }

    public void tap(By locator) {
        waitActions.waitingForClickability(locator).click();
    }

    public void type(By locator, String text) {
        for (int attempt = 1; ; attempt++) {
            try {
                WebElement element = waitActions.waitingForVisibility(locator);
                element.clear();
                element.sendKeys(text);
                return;
            } catch (StaleElementReferenceException e) {
                if (attempt == 3) {
                    throw e;
                }
            }
        }
    }

    public void typeAndHideKeyboard(By locator, String text) {
        type(locator, text);
        hideKeyboard();
    }

    public void clear(By locator) {
        waitActions.waitingForVisibility(locator).clear();
    }

    public String elementText(By locator) {
        return waitActions.waitingForVisibility(locator).getText();
    }

    public String attribute(By locator, String name) {
        return waitActions.waitingForElement(locator).getAttribute(name);
    }

    public void tapIfExists(By locator) {
        try {
            waitActions.waitingForVisibility(locator, Duration.ofSeconds(3)).click();
        } catch (StaleElementReferenceException | TimeoutException | NoSuchElementException
                 | ElementNotInteractableException ignored) {
        }
    }

    public boolean isElementDisplayed(By locator) {
        try {
            return waitActions.waitingForVisibility(locator).isDisplayed();
        } catch (TimeoutException | NoSuchElementException | StaleElementReferenceException e) {
            return false;
        } catch (WebDriverException e) {
            if (isScreenBusy(e)) {
                return false;
            }
            throw e;
        }
    }

    public boolean isElementDisplayed(By locator, Duration timeout) {
        try {
            return waitActions.waitingForVisibility(locator, timeout).isDisplayed();
        } catch (TimeoutException | NoSuchElementException | StaleElementReferenceException e) {
            return false;
        } catch (WebDriverException e) {
            if (isScreenBusy(e)) {
                return false;
            }
            throw e;
        }
    }

    public int countElements(By locator) {
        return driver.findElements(locator).size();
    }

    public void hideKeyboard() {
        try {
            if (driver instanceof HasOnScreenKeyboard keyboard && !keyboard.isKeyboardShown()) {
                return;
            }
            if (driver instanceof HidesKeyboard) {
                ((HidesKeyboard) driver).hideKeyboard();
            }
        } catch (WebDriverException ignored) {
        }
    }

    private static boolean isScreenBusy(WebDriverException e) {
        return e.getMessage() != null && e.getMessage().contains("root AccessibilityNodeInfo");
    }
}
