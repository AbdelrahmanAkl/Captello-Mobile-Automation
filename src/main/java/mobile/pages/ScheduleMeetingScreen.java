package mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import mobile.actions.WaitActions;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

import static mobile.actions.Locators.text;

public class ScheduleMeetingScreen extends BasePage {

    private static final int MAX_DAYS_TO_SEARCH_FOR_SLOTS = 7;
    private static final int MAX_DAYS_TO_MOVE_TO_A_SLOT = 31;
    private static final DateTimeFormatter PICKER_DAY_FORMAT = DateTimeFormatter.ofPattern("EEE, MMMM d, yyyy", Locale.US);
    private static final DateTimeFormatter SLOT_TIME_FORMAT = DateTimeFormatter.ofPattern("h:mm a", Locale.US);
    private static final int MAX_SLOT_ATTEMPTS = 6;

    private String submittedDateAndTime;

    private final By stepTitle = text("Meeting Details");
    private static final String MEETING_TYPE_LABEL = "Meeting";
    private final By meetingTypeField = fieldButton(MEETING_TYPE_LABEL);
    private final By categoryField = fieldButton("Category");
    private final By dateAndTimeField = fieldButton("Date and time");
    private final By attendeesField = fieldButton("Attendees");
    private final By locationField = fieldButton("Location");
    private final By nextButton = text("Next");

    private final By selectButton = text("Select");
    private final By gotItButton = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").textMatches(\"(?i)got it\")");
    private final By firstCategory = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.CheckBox\").instance(0)");
    private final By noCategoriesMessage = text("No Categories");
    private final By cancelButton = text("Cancel");
    private final By timeSlotsTab = text("Time slots");
    private final By firstDuration = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").textMatches(\"\\d+ Minutes\").instance(0)");
    private final By timeSlots = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").textMatches(\"\\d{1,2}:\\d{2} (AM|PM)\")");
    private final By nextDayButton = AppiumBy.xpath(
            "(//android.widget.Button[@text='Today']/following-sibling::android.widget.Button)[1]");
    private final By shownDay = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").textMatches(\"\\w{3}, \\w+ \\d{1,2}, \\d{4}\")");
    private final By firstRoomCard = AppiumBy.xpath("(//android.view.ViewGroup[android.view.View[@text='Room'] "
            + "and android.view.View[@text='Virtual']]/../following-sibling::*//android.widget.Button"
            + "[not(@text='Select') and not(@text='Cancel')])[1]");
    private final By noRoomsMessage = AppiumBy.androidUIAutomator(
            "new UiSelector().textStartsWith(\"No rooms available\")");
    private final By firstLocationOption = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.CheckBox\").instance(0)");
    private final By addAttendeeButton = AppiumBy.xpath("//android.widget.Button[@text='+ Add Attendee']");
    private final By addAttendeeHeading = AppiumBy.xpath("//android.widget.TextView[@text='Add Attendee']");
    private final By addButton = AppiumBy.xpath("//android.widget.Button[@text='Add']");
    private final By meetingFormTitle = text("Meeting Form");
    private final By meetingSummaryTitle = text("Meeting Summary");
    private final By toastMessage = AppiumBy.xpath("//android.widget.Toast");
    private final By rejectionMessage = AppiumBy.androidUIAutomator(
            "new UiSelector().textMatches(\"(?i).*(unavailable|not available|invalid|error|failed|conflict).*\")");

    public ScheduleMeetingScreen(AppiumDriver driver) {
        super(driver);
    }

    private static By fieldButton(String label) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().className(\"android.widget.Button\").textStartsWith(\"" + label + "\")");
    }

    public boolean isDisplayed() {
        return elementActions.isElementDisplayed(stepTitle) && elementActions.isElementDisplayed(meetingTypeField);
    }

    public String selectedAttendees() {
        return fieldValue(attendeesField, "Attendees");
    }

    public String selectedMeetingType() {
        return fieldValue(meetingTypeField, MEETING_TYPE_LABEL);
    }

    public String selectedCategory() {
        try {
            return fieldValue(categoryField, "Category", Duration.ofSeconds(5));
        } catch (TimeoutException e) {
            return "";
        }
    }

    public String selectedDateAndTime() {
        return fieldValue(dateAndTimeField, "Date and time");
    }

    public String selectedLocation() {
        try {
            return fieldValue(locationField, "Location", Duration.ofSeconds(5));
        } catch (TimeoutException e) {
            return "";
        }
    }

    @Step("Add new attendee {firstName} {lastName}")
    public ScheduleMeetingScreen addNewAttendee(String firstName, String lastName, String email, String company,
                                                String jobTitle) {
        elementActions.tap(attendeesField);
        elementActions.tap(addAttendeeButton);
        elementActions.type(labelledInput("First name"), firstName);
        elementActions.type(labelledInput("Last name"), lastName);
        elementActions.type(labelledInput("Email"), email);
        elementActions.type(labelledInput("Company"), company);
        elementActions.type(labelledInput("Job title"), jobTitle);
        dismissKeyboard(addAttendeeHeading);
        elementActions.tap(addButton);
        waitActions.waitingForVisibility(AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.CheckBox\")"
                + ".textStartsWith(\"" + firstName + " " + lastName + "\")"));
        elementActions.tap(selectButton);
        return this;
    }

    @Step("Select meeting type {meetingType}")
    public ScheduleMeetingScreen selectMeetingType(String meetingType) {
        elementActions.tap(meetingTypeField);
        By option = AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.RadioButton\")"
                + ".description(\"" + meetingType + "\")");
        gestureActions.scrollToElement(option, mobile.actions.GestureActions.Direction.DOWN, 5).click();
        elementActions.tap(selectButton);
        acknowledgeInternalInstructionsIfShown();
        return this;
    }

    private void acknowledgeInternalInstructionsIfShown() {
        if (elementActions.isElementDisplayed(gotItButton, Duration.ofSeconds(5))) {
            elementActions.tap(gotItButton);
            waitActions.waitingForInvisibility(gotItButton);
        }
    }

    @Step("Select the first category, if the meeting type has any")
    public ScheduleMeetingScreen selectFirstCategoryIfAny() {
        elementActions.tap(categoryField);
        WaitActions.waitTime(driver, Duration.ofSeconds(30)).until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(firstCategory),
                ExpectedConditions.visibilityOfElementLocated(noCategoriesMessage)));
        if (elementActions.countElements(firstCategory) > 0) {
            elementActions.tap(firstCategory);
            elementActions.tap(selectButton);
        } else {
            elementActions.tap(cancelButton);
        }
        return this;
    }

    @Step("Select the first available time slot")
    public ScheduleMeetingScreen selectFirstAvailableTimeSlot() {
        return selectAvailableTimeSlot(0);
    }

    @Step("Select a time slot other than {currentDateAndTime}")
    public ScheduleMeetingScreen selectTimeSlotOtherThan(String currentDateAndTime) {
        selectAvailableTimeSlot(0);
        if (selectedDateAndTime().equals(currentDateAndTime)) {
            selectAvailableTimeSlot(1);
        }
        return this;
    }

    @Step("Select the {durationMinutes}-minute time slot starting {start}")
    public ScheduleMeetingScreen selectTimeSlot(ZonedDateTime start, int durationMinutes) {
        elementActions.tap(dateAndTimeField);
        elementActions.tap(timeSlotsTab);
        By duration = text(durationMinutes + " Minutes");
        elementActions.tap(elementActions.countElements(duration) > 0 ? duration : firstDuration);

        for (int i = 0; i <= MAX_DAYS_TO_MOVE_TO_A_SLOT; i++) {
            String shownText = elementActions.elementText(shownDay);
            LocalDate shown = LocalDate.parse(shownText, PICKER_DAY_FORMAT);
            if (!shown.isBefore(start.toLocalDate())) {
                break;
            }
            elementActions.tap(nextDayButton);
            WaitActions.waitTime(driver, Duration.ofSeconds(15))
                    .until(d -> !d.findElement(shownDay).getText().equals(shownText));
        }
        String startText = start.format(SLOT_TIME_FORMAT);
        By slot = AppiumBy.xpath("//android.widget.Button[@text='" + startText + "']");
        if (!elementActions.isElementDisplayed(slot, Duration.ofSeconds(10))) {
            throw new IllegalStateException("The picker doesn't offer " + startText + " on " + elementActions.elementText(shownDay)
                    + "; it offers " + driver.findElements(timeSlots).stream().map(WebElement::getText).toList());
        }
        elementActions.tap(slot);
        elementActions.tap(selectButton);
        return this;
    }

    private ScheduleMeetingScreen selectAvailableTimeSlot(int index) {
        elementActions.tap(dateAndTimeField);
        elementActions.tap(timeSlotsTab);
        elementActions.tap(firstDuration);

        String firstDay = elementActions.elementText(shownDay);
        String day = firstDay;
        for (int i = 0; i < MAX_DAYS_TO_SEARCH_FOR_SLOTS; i++) {
            if (elementActions.isElementDisplayed(timeSlots, Duration.ofSeconds(10))
                    && driver.findElements(timeSlots).size() > index) {
                driver.findElements(timeSlots).get(index).click();
                elementActions.tap(selectButton);
                return this;
            }
            String previousDay = day;
            elementActions.tap(nextDayButton);
            day = WaitActions.waitTime(driver, Duration.ofSeconds(15)).until(d -> {
                String shown = d.findElement(shownDay).getText();
                return shown.equals(previousDay) ? null : shown;
            });
        }
        throw new IllegalStateException("No free time slot for " + selectedMeetingType() + " from " + firstDay
                + " to " + day + " (" + MAX_DAYS_TO_SEARCH_FOR_SLOTS + " days)");
    }

    @Step("Select the first available location")
    public ScheduleMeetingScreen selectFirstAvailableLocation() {
        return selectFirstLocation(List.of("Room", "Offsite", "Virtual"), null);
    }

    @Step("Select a location other than {currentLocation}")
    public ScheduleMeetingScreen selectLocationOtherThan(String currentLocation) {
        return selectFirstLocation(List.of("Offsite", "Virtual", "Room"), currentLocation);
    }

    private ScheduleMeetingScreen selectFirstLocation(List<String> tabs, String notThis) {
        elementActions.tap(locationField);
        for (String tab : tabs) {
            elementActions.tap(text(tab));
            if (pickFirstOptionIn(tab)) {
                if (notThis == null || !selectedLocation().equals(notThis)) {
                    return this;
                }
                elementActions.tap(locationField);
            }
        }
        throw new IllegalStateException(notThis == null
                ? "The meeting type offers no location in " + tabs
                : "The meeting type offers no location other than " + notThis);
    }

    private boolean pickFirstOptionIn(String tab) {
        if (tab.equals("Room")) {
            WaitActions.waitTime(driver, Duration.ofSeconds(30)).until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(firstRoomCard),
                    ExpectedConditions.visibilityOfElementLocated(noRoomsMessage)));
            if (elementActions.countElements(noRoomsMessage) > 0) {
                return false;
            }
            Rectangle card = waitActions.waitingForVisibility(firstRoomCard).getRect();
            gestureActions.tapAt(card.getX() + 66, card.getY() + card.getHeight() / 2);
        } else if (elementActions.isElementDisplayed(firstLocationOption, Duration.ofSeconds(5))) {
            elementActions.tap(firstLocationOption);
        } else {
            return false;
        }
        elementActions.tap(selectButton);
        return true;
    }

    @Step("Tap Next and fill the meeting form, if the meeting type has one")
    public MeetingSummaryScreen tapNextAndFillFormIfAny(Function<String, String> valueForLabel) {
        String rejection = tapNextAndAwaitStep2();
        if (!rejection.isEmpty()) {
            throw new AssertionError("Next was rejected on step 1 (" + selectedDateAndTime() + ", "
                    + selectedLocation() + "): " + rejection);
        }
        return fillFormIfAny(valueForLabel);
    }

    @Step("Select a time slot other than {currentDateAndTime} that the server accepts, then tap Next")
    public MeetingSummaryScreen tapNextWithTimeSlotOtherThan(String currentDateAndTime,
                                                            Function<String, String> valueForLabel) {
        List<String> rejected = new java.util.ArrayList<>();
        for (int index = -1; index < MAX_SLOT_ATTEMPTS; index++) {
            if (index >= 0) {
                selectAvailableTimeSlot(index);
            }
            String chosen = selectedDateAndTime();
            if (chosen.equals(currentDateAndTime)) {
                continue;
            }
            String rejection = tapNextAndAwaitStep2();
            if (rejection.isEmpty()) {
                submittedDateAndTime = chosen;
                return fillFormIfAny(valueForLabel);
            }
            if (!rejection.toLowerCase().contains("unavailable")) {
                throw new AssertionError("Next was rejected on step 1 (" + chosen + ", " + selectedLocation() + "): "
                        + rejection);
            }
            rejected.add(chosen + ": " + rejection);
        }
        throw new AssertionError("The server rejected every time slot tried (" + MAX_SLOT_ATTEMPTS + "): " + rejected);
    }

    public String submittedDateAndTime() {
        return submittedDateAndTime;
    }

    private String tapNextAndAwaitStep2() {
        WaitActions.waitTime(driver, Duration.ofSeconds(10)).until(d ->
                d.findElements(toastMessage).isEmpty() && d.findElements(rejectionMessage).isEmpty());
        elementActions.tap(nextButton);
        try {
            return WaitActions.waitTime(driver, Duration.ofSeconds(30)).until(d -> {
                if (!d.findElements(meetingFormTitle).isEmpty() || !d.findElements(meetingSummaryTitle).isEmpty()) {
                    return "";
                }
                for (By message : List.of(toastMessage, rejectionMessage)) {
                    for (WebElement shown : d.findElements(message)) {
                        String text = shown.getText();
                        if (text != null && !text.isBlank()) {
                            return text.trim();
                        }
                    }
                }
                return null;
            });
        } catch (TimeoutException e) {
            throw new TimeoutException("Tapping Next left the app on step 1 for 30s with no Meeting Form, Meeting "
                    + "Summary or error message - the server may be slow or the rejection message went unnoticed", e);
        }
    }

    private MeetingSummaryScreen fillFormIfAny(Function<String, String> valueForLabel) {
        WaitActions.waitTime(driver, Duration.ofSeconds(30)).until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(meetingFormTitle),
                ExpectedConditions.visibilityOfElementLocated(meetingSummaryTitle)));
        if (elementActions.countElements(meetingFormTitle) > 0) {
            return new MeetingFormScreen(driver).fillAllFields(valueForLabel).tapSummary();
        }
        return new MeetingSummaryScreen(driver);
    }

    private String fieldValue(By field, String label) {
        return fieldValue(field, label, Duration.ofSeconds(30));
    }

    private String fieldValue(By field, String label, Duration timeout) {
        return WaitActions.waitTime(driver, timeout).until(d -> {
            String value = d.findElement(field).getText().substring(label.length()).trim();
            return value.isEmpty() ? null : value;
        });
    }
}
