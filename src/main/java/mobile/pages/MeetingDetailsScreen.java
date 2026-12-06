package mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import mobile.actions.GestureActions.Direction;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;

import static mobile.actions.Locators.text;

public class MeetingDetailsScreen extends BasePage {

    private static final String ATTENDEES_SECTION = "//android.view.View[android.view.View[starts-with(@text,'Attendees (')]]";

    private static final int MAX_SCROLLS_UP = 6;

    private final By startMeetingButton = text("Start meeting");
    private final By returnToCalendarButton = text("Return to calendar");
    private final By editButton = AppiumBy.xpath("//android.widget.Button[@text='Edit']");
    private final By attendeesHeader = AppiumBy.xpath("//android.view.View[starts-with(@text,'Attendees (')]");

    public MeetingDetailsScreen(AppiumDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return elementActions.isElementDisplayed(startMeetingButton)
                && elementActions.isElementDisplayed(returnToCalendarButton);
    }

    public boolean isDisplayed(Duration timeout) {
        return elementActions.isElementDisplayed(startMeetingButton, timeout)
                && elementActions.isElementDisplayed(returnToCalendarButton);
    }

    @Step("Tap Edit")
    public ScheduleMeetingScreen tapEdit() {
        elementActions.tap(editButton);
        return new ScheduleMeetingScreen(driver);
    }

    public String title() {
        return detail("Title");
    }

    public String agenda() {
        return detail("Description/Agenda");
    }

    public String dateAndTime() {
        return detail("Date and time");
    }

    public String status() {
        return detail("Status");
    }

    public String category() {
        return detail("Category");
    }

    public boolean hasCategory() {
        location();
        return !driver.findElements(AppiumBy.xpath("//android.widget.TextView[@text='Category']")).isEmpty();
    }

    public String location() {
        return detail("Location");
    }

    private String detail(String label) {
        By value = valueAfterLabel(label);
        for (int i = 0; i <= MAX_SCROLLS_UP; i++) {
            List<WebElement> found = driver.findElements(value);
            if (!found.isEmpty() && found.get(0).isDisplayed()) {
                return found.get(0).getText();
            }
            scrollContentUp();
        }
        throw new NoSuchElementException("'" + label + "' not found on the details page after " + MAX_SCROLLS_UP
                + " scrolls up");
    }

    private void scrollContentUp() {
        Dimension size = driver.manage().window().getSize();
        int x = size.getWidth() / 2;
        gestureActions.swipe(new Point(x, (int) (size.getHeight() * 0.45)), new Point(x, (int) (size.getHeight() * 0.85)),
                Duration.ofMillis(600));
    }

    public int attendeesCount() {
        String header = gestureActions.scrollToElement(attendeesHeader, Direction.DOWN, 4).getText();
        return Integer.parseInt(header.replaceAll("\\D+", ""));
    }

    public boolean isAttendeeCheckedIn(String attendeeName) {
        return isSwitchOn(AppiumBy.xpath("(" + ATTENDEES_SECTION + "//android.widget.TextView[@text='" + attendeeName
                + "']/following::android.widget.Switch[@text='Check in'])[1]"));
    }

    public boolean isCheckAllInOnForAttendees() {
        return isSwitchOn(AppiumBy.xpath(ATTENDEES_SECTION + "//android.widget.Switch[@text='Check all in']"));
    }

    public boolean isAttendeeListed(String nameOrEmail) {
        try {
            return gestureActions.scrollToElement(text(nameOrEmail), Direction.DOWN, 4).isDisplayed();
        } catch (org.openqa.selenium.NoSuchElementException e) {
            return false;
        }
    }
}
