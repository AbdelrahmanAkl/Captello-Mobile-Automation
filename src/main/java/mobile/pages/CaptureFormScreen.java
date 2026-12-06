package mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static mobile.actions.Locators.text;

public class CaptureFormScreen extends BasePage {

    private static final String OPEN_DETAILS_PREFIX = "Open details for ";

    private final By firstNameField = field("First Name");
    private final By lastNameField = field("Last Name");
    private final By emailField = field("Email");
    private final By phoneField = field("Phone");
    private final By jobTitleField = field("Job Title");
    private final By scheduleMeetingButton = text("Schedule meeting");

    private final By meetingsDropdown = AppiumBy.xpath("//android.widget.Button[@content-desc='Meetings']");
    private final By anyMeetingCard = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionStartsWith(\"" + OPEN_DETAILS_PREFIX + "\")");

    public CaptureFormScreen(AppiumDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return elementActions.isElementDisplayed(firstNameField);
    }

    @Step("Fill the capture form for {firstName} {lastName}")
    public CaptureFormScreen fillForm(String firstName, String lastName, String email, String phone, String jobTitle) {
        elementActions.typeAndHideKeyboard(firstNameField, firstName);
        elementActions.typeAndHideKeyboard(lastNameField, lastName);
        elementActions.typeAndHideKeyboard(emailField, email);
        elementActions.typeAndHideKeyboard(phoneField, phone);
        elementActions.typeAndHideKeyboard(jobTitleField, jobTitle);
        return this;
    }

    @Step("Enter attendee email {email}")
    public CaptureFormScreen enterEmail(String email) {
        elementActions.typeAndHideKeyboard(emailField, email);
        return this;
    }

    public boolean isMeetingsDropdownDisplayed() {
        return elementActions.isElementDisplayed(meetingsDropdown);
    }

    @Step("Expand the attendee's Meetings list")
    public CaptureFormScreen expandMeetingsList() {
        elementActions.tap(meetingsDropdown);
        return this;
    }

    public int meetingCardsCount() {
        return meetingCards().size();
    }

    public List<MeetingCard> meetingCards() {
        waitActions.waitingForVisibility(anyMeetingCard);
        List<MeetingCard> cards = new ArrayList<>();
        for (CardLines card : cardLines()) {
            String dateTime = card.lines().stream().filter(line -> line.contains(" – ")).findFirst().orElse("");
            List<String> details = card.lines().stream().filter(line -> !line.equals(dateTime)).toList();
            cards.add(new MeetingCard(card.title(), dateTime, details));
        }
        return cards;
    }

    @Step("Check the attendee in to meeting {title}")
    public CaptureFormScreen checkInToMeeting(String title) {
        elementActions.tap(AppiumBy.xpath("//android.widget.Button[@content-desc='" + OPEN_DETAILS_PREFIX + title
                + "']/preceding-sibling::*[1][self::android.widget.Button][@content-desc='Check in']"));
        return this;
    }

    public boolean isCheckedInToMeeting(String title) {
        long deadline = System.currentTimeMillis() + Duration.ofSeconds(10).toMillis();
        do {
            boolean checkedIn = cardLines().stream().filter(card -> card.title().equals(title))
                    .flatMap(card -> card.controls().stream())
                    .anyMatch(control -> control.toLowerCase().contains("checked in"));
            if (checkedIn) {
                return true;
            }
        } while (System.currentTimeMillis() < deadline);
        return false;
    }

    @Step("Open meeting {title} from its card")
    public MeetingDetailsScreen openMeeting(String title) {
        elementActions.tap(AppiumBy.accessibilityId(OPEN_DETAILS_PREFIX + title));
        return new MeetingDetailsScreen(driver);
    }

    @Step("Tap Schedule meeting (instance {instanceName})")
    public ScheduleMeetingScreen tapScheduleMeeting(String instanceName) {
        elementActions.tap(scheduleMeetingButton);
        ScheduleMeetingScreen scheduler = new ScheduleMeetingScreen(driver);
        InstancesScreen instances = new InstancesScreen(driver);
        waitForMmpScreen("opening Schedule meeting from the capture form",
                () -> instances.isDisplayed() || scheduler.isDisplayed(), Duration.ofSeconds(120));
        if (instances.isDisplayed()) {
            instances.chooseInstance(instanceName);
            waitForMmpScreen("opening the scheduler for instance " + instanceName, scheduler::isDisplayed,
                    Duration.ofSeconds(120));
        }
        return scheduler;
    }

    private static By field(String label) {
        return AppiumBy.xpath("//android.widget.EditText[@content-desc='" + label + "']");
    }

    private record CardLines(String title, List<String> lines, List<String> controls) {
    }

    private List<CardLines> cardLines() {
        List<Element> nodes = pageNodesInOrder();
        List<CardLines> cards = new ArrayList<>();
        for (int end = 0; end < nodes.size(); end++) {
            String label = nodes.get(end).getAttribute("content-desc");
            if (!label.startsWith(OPEN_DETAILS_PREFIX)) {
                continue;
            }
            String title = label.substring(OPEN_DETAILS_PREFIX.length());
            int start = end - 1;
            while (start >= 0 && !(isText(nodes.get(start)) && title.equals(textOf(nodes.get(start))))) {
                start--;
            }
            List<String> lines = new ArrayList<>();
            List<String> controls = new ArrayList<>();
            for (int i = start + 1; i < end; i++) {
                Element node = nodes.get(i);
                boolean insideButton = node.getParentNode() instanceof Element parent
                        && parent.getTagName().endsWith("Button");
                if (node.getTagName().endsWith("Button")) {
                    controls.add(node.getAttribute("content-desc"));
                } else if (isText(node) && !textOf(node).isBlank()) {
                    (insideButton ? controls : lines).add(textOf(node));
                }
            }
            cards.add(new CardLines(title, lines, controls));
        }
        return cards;
    }

    private List<Element> pageNodesInOrder() {
        try {
            Document page = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                    .parse(new InputSource(new StringReader(driver.getPageSource())));
            NodeList all = page.getElementsByTagName("*");
            List<Element> nodes = new ArrayList<>(all.getLength());
            for (int i = 0; i < all.getLength(); i++) {
                nodes.add((Element) all.item(i));
            }
            return nodes;
        } catch (Exception e) {
            throw new IllegalStateException("Could not read the capture form's meeting cards from the page source", e);
        }
    }

    private static boolean isText(Element node) {
        return node.getTagName().endsWith("TextView");
    }

    private static String textOf(Element node) {
        return node.getAttribute("text").replace(' ', ' ').replace(' ', ' ');
    }
}
