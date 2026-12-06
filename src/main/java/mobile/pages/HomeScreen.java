package mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

import java.time.Duration;

import static mobile.actions.Locators.accessibilityLabel;
import static mobile.actions.Locators.text;

public class HomeScreen extends BasePage {

    private final By menuButton = accessibilityLabel("Menu");
    private final By eventsCount = AppiumBy.androidUIAutomator(
            "new UiSelector().textMatches(\"(?i)\\d+ events?\")");
    private final By sortButton = accessibilityLabel("Sort events by");
    private static final String EVENT_CARD_LABEL_PREFIX = "Actions for ";
    private final By firstEventCard = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionStartsWith(\"" + EVENT_CARD_LABEL_PREFIX + "\")");
    private final By noEventsMessage = text("No events");
    private final By meetingsBannerViewLink = AppiumBy.xpath("//android.widget.TextView[@text='View']");
    private final By viewAllMeetingsButton = AppiumBy.xpath("//android.widget.Button[@text='View all meetings']");

    public HomeScreen(AppiumDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        long deadline = System.currentTimeMillis() + Duration.ofSeconds(30).toMillis();
        while (System.currentTimeMillis() < deadline) {
            dismissSystemPromptIfShown(Duration.ofSeconds(1));
            if (isDisplayed(Duration.ofSeconds(2))) {
                return true;
            }
        }
        return false;
    }

    public boolean isDisplayed(Duration timeout) {
        return elementActions.isElementDisplayed(eventsCount, timeout)
                && elementActions.isElementDisplayed(menuButton);
    }

    public String firstEventName() {
        String label = elementActions.attribute(firstEventCard, "content-desc");
        return label.substring(EVENT_CARD_LABEL_PREFIX.length());
    }

    @Step("Open all my meetings from the meetings banner")
    public MeetingsScreen openAllMeetings() {
        elementActions.tap(meetingsBannerViewLink);
        elementActions.tap(viewAllMeetingsButton);
        return new MeetingsScreen(driver);
    }

    @Step("Open the Capture form of event {eventName}")
    public CaptureFormScreen openCaptureForm(String eventName) {
        elementActions.tap(text(eventName));
        elementActions.tap(text("Capture"));
        return new CaptureFormScreen(driver);
    }

    public String eventsCountText() {
        return elementActions.elementText(eventsCount);
    }

    public boolean isNoEventsMessageDisplayed() {
        return elementActions.isElementDisplayed(noEventsMessage);
    }

    @Step("Wait for the Events screen")
    public HomeScreen waitUntilShown(Duration timeout) {
        long deadline = System.currentTimeMillis() + timeout.toMillis();
        while (System.currentTimeMillis() < deadline) {
            dismissSystemPromptIfShown(Duration.ofSeconds(1));
            if (isDisplayed(Duration.ofSeconds(2))) {
                break;
            }
        }
        dismissSystemPromptIfShown(Duration.ofSeconds(8));
        return this;
    }

    @Step("Dismiss the notification permission prompt if it is shown")
    public HomeScreen dismissNotificationPromptIfShown() {
        dismissSystemPromptIfShown(Duration.ofSeconds(10));
        return this;
    }

    @Step("Open the side menu")
    public void openMenu() {
        elementActions.tap(menuButton);
    }

    @Step("Open Meetings from the side menu")
    public InstancesScreen openMeetingsFromSideMenu() {
        openMenu();
        elementActions.tap(accessibilityLabel("Meetings"));
        return new InstancesScreen(driver);
    }

    @Step("Tap sort")
    public void tapSort() {
        elementActions.tap(sortButton);
    }
}
