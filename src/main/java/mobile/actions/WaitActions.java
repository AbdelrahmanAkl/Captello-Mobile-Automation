package mobile.actions;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class WaitActions {
    private final AppiumDriver driver;
    private final Duration timeoutInSeconds = Duration.ofSeconds(30);

    public WaitActions(AppiumDriver driver) {
        this.driver = driver;
    }

    public static WebDriverWait waitTime(AppiumDriver driver, Duration timeout) {
        return new WebDriverWait(driver, timeout);
    }

    public WebElement waitingForElement(By locator) {
        return waitTime(driver, timeoutInSeconds).until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public WebElement waitingForVisibility(By locator) {
        return waitTime(driver, timeoutInSeconds).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitingForVisibility(By locator, Duration timeout) {
        return waitTime(driver, timeout).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitingForClickability(By locator) {
        return waitTime(driver, timeoutInSeconds).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public void waitingForInvisibility(By locator) {
        waitTime(driver, timeoutInSeconds).until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public void waitingForTextToBe(By locator, String text) {
        waitTime(driver, timeoutInSeconds).until(ExpectedConditions.textToBe(locator, text));
    }

    public void waitingForTextToContain(By locator, String text) {
        waitTime(driver, timeoutInSeconds).until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    public void waitingForAttributeToBe(By locator, String attribute, String value) {
        waitTime(driver, timeoutInSeconds).until(ExpectedConditions.attributeToBe(locator, attribute, value));
    }
}
