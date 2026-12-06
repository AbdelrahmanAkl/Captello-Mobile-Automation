package mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import mobile.actions.GestureActions.Direction;
import mobile.actions.WaitActions;
import org.openqa.selenium.By;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static mobile.actions.Locators.accessibilityLabel;
import static mobile.actions.Locators.text;

public class MeetingCalendarScreen extends BasePage {

    private static final Duration DETAILS_TIMEOUT = Duration.ofSeconds(15);

    private static final int MAX_DAYS_TO_MOVE = 60;
    private static final DateTimeFormatter SHOWN_DAY_FORMAT = DateTimeFormatter.ofPattern("EEE, MMMM d, yyyy", Locale.US);

    private final By todayButton = text("Today");
    private final By shownDay = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").textMatches(\"\\w{3}, \\w+ \\d{1,2}, \\d{4}\")");
    private final By nextDayButton = AppiumBy.xpath(
            "(//android.widget.Button[@text='Today']/following-sibling::android.widget.Button)[1]");
    private final By previousDayButton = AppiumBy.xpath(
            "(//android.widget.Button[@text='Today']/preceding-sibling::android.widget.Button)[last()]");
    private final By createButton = accessibilityLabel("Create");
    private final By addNewMeetingButton = accessibilityLabel("Add new meeting");

    public MeetingCalendarScreen(AppiumDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return elementActions.isElementDisplayed(todayButton);
    }

    @Step("Go to {date} on the calendar")
    public MeetingCalendarScreen goToDate(LocalDate date) {
        for (int i = 0; i < MAX_DAYS_TO_MOVE; i++) {
            String shownText = elementActions.elementText(shownDay);
            LocalDate shown = LocalDate.parse(shownText, SHOWN_DAY_FORMAT);
            if (shown.equals(date)) {
                return this;
            }
            elementActions.tap(shown.isBefore(date) ? nextDayButton : previousDayButton);
            WaitActions.waitTime(driver, Duration.ofSeconds(15))
                    .until(d -> !d.findElement(shownDay).getText().equals(shownText));
        }
        throw new IllegalStateException("Could not reach " + date + " on the calendar within " + MAX_DAYS_TO_MOVE + " days");
    }

    @Step("Open the meeting titled {title}")
    public MeetingDetailsScreen openMeeting(String title) {
        waitActions.waitingForVisibility(todayButton);
        MeetingDetailsScreen details = new MeetingDetailsScreen(driver);
        for (int attempt = 1; attempt <= 2; attempt++) {
            gestureActions.scrollToElement(text(title), Direction.DOWN, 6).click();
            if (details.isDisplayed(DETAILS_TIMEOUT)) {
                return details;
            }
        }
        throw new IllegalStateException("The details of meeting '" + title + "' did not open");
    }

    @Step("Tap + and Add new meeting")
    public ScheduleMeetingScreen addNewMeeting() {
        elementActions.tap(createButton);
        elementActions.tap(addNewMeetingButton);
        ScheduleMeetingScreen scheduler = new ScheduleMeetingScreen(driver);
        waitForMmpScreen("opening the scheduler from the calendar (+ > Add new meeting)", scheduler::isDisplayed,
                Duration.ofSeconds(120));
        return scheduler;
    }
}
