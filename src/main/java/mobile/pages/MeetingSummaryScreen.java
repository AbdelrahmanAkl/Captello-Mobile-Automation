package mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import mobile.actions.GestureActions.Direction;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import mobile.actions.WaitActions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.time.Duration;

public class MeetingSummaryScreen extends BasePage {

    private final By stepTitle = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.TextView\").textMatches(\"(Meeting )?Summary\")");
    private final By titleField = labelledInput("Title");
    private final By agendaField = labelledInput("Description/Agenda");
    private final By scheduleButton = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").textMatches(\"Schedule( Meeting)?\")");
    private final By invitationConfirmation = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.app.AlertDialog\").textContains(\"send updated invitation\")");
    private final By doNotSendOption = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.RadioButton\").text(\"Do not send\")");
    private final By confirmButton = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").text(\"Confirm\")");

    public MeetingSummaryScreen(AppiumDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return elementActions.isElementDisplayed(stepTitle) && elementActions.isElementDisplayed(titleField);
    }

    @Step("Set title {title} and agenda")
    public MeetingSummaryScreen setTitleAndAgenda(String title, String agenda) {
        WaitActions.waitTime(driver, Duration.ofSeconds(15))
                .until(d -> !d.findElement(titleField).getText().isBlank());
        replaceText(agendaField, agenda);
        replaceText(titleField, title);
        dismissKeyboard(stepTitle);
        return this;
    }

    private void replaceText(By field, String text) {
        AndroidDriver android = (AndroidDriver) driver;
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement input = waitActions.waitingForClickability(field);
            input.click();
            android.pressKey(new KeyEvent(AndroidKey.MOVE_END));
            int length = driver.findElement(field).getText().length();
            for (int i = 0; i < length + 2; i++) {
                android.pressKey(new KeyEvent(AndroidKey.DEL));
            }
            input.sendKeys(text);
            if (driver.findElement(field).getText().equals(text)) {
                return;
            }
        }
        throw new IllegalStateException("Could not set the field to '" + text + "'; it shows '"
                + driver.findElement(field).getText() + "'");
    }

    @Step("Tap Schedule")
    public MeetingCalendarScreen tapSchedule() {
        gestureActions.scrollToElement(scheduleButton, Direction.DOWN, 5).click();
        boolean asked;
        try {
            asked = WaitActions.waitTime(driver, Duration.ofSeconds(15)).until(d -> {
                if (!d.findElements(invitationConfirmation).isEmpty()) {
                    return true;
                }
                return d.findElements(titleField).isEmpty() ? false : null;
            });
        } catch (org.openqa.selenium.TimeoutException e) {
            asked = false;
        }
        if (asked) {
            elementActions.tap(doNotSendOption);
            elementActions.tap(confirmButton);
        }
        return new MeetingCalendarScreen(driver);
    }
}
