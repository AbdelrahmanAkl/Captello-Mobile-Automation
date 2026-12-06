package mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import mobile.actions.GestureActions.Direction;
import org.openqa.selenium.By;

import java.time.Duration;

import static mobile.actions.Locators.text;

public class InstancesScreen extends BasePage {

    private final By prompt = text("Select an instance");

    public InstancesScreen(AppiumDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return elementActions.isElementDisplayed(prompt);
    }

    @Step("Open the calendar of instance {instanceName}")
    public MeetingCalendarScreen selectInstance(String instanceName) {
        chooseInstance(instanceName);
        MeetingCalendarScreen calendar = new MeetingCalendarScreen(driver);
        waitForMmpScreen("opening the calendar of instance " + instanceName, calendar::isDisplayed,
                Duration.ofSeconds(120));
        return calendar;
    }

    @Step("Choose instance {instanceName}")
    public void chooseInstance(String instanceName) {
        waitActions.waitingForVisibility(prompt);
        By instance = AppiumBy.xpath("//android.widget.TextView[@text='" + instanceName + "']");
        gestureActions.scrollToElement(instance, Direction.DOWN, 10).click();
    }
}
