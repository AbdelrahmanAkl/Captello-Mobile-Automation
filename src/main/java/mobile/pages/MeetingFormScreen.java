package mobile.pages;

import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import mobile.actions.GestureActions.Direction;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.StringReader;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static mobile.actions.Locators.text;

public class MeetingFormScreen extends BasePage {

    private static final String FORM = "//*[@resource-id='ulcForm']";

    private final By stepTitle = text("Meeting Form");
    private static final String FIELD_LABELS = FORM + "//android.widget.TextView[normalize-space(@text) != '']"
            + "[following-sibling::android.view.View[1][.//android.widget.EditText]]";
    private final By summaryButton = text("Summary");

    public MeetingFormScreen(AppiumDriver driver) {
        super(driver);
    }

    public boolean isDisplayed(Duration timeout) {
        return elementActions.isElementDisplayed(stepTitle, timeout);
    }

    @Step("Fill every field of the meeting form")
    public MeetingFormScreen fillAllFields(Function<String, String> valueForLabel) {
        waitActions.waitingForVisibility(stepTitle);
        List<String> labels = fieldLabels();
        for (String label : labels) {
            String value = valueForLabel.apply(label);
            if (value == null) {
                continue;
            }
            By input = inputAfterLabel(FORM, label);
            gestureActions.scrollToElement(input, Direction.DOWN, 3);
            elementActions.type(input, value);
        }
        gestureActions.scrollToElement(stepTitle, Direction.UP, 5);
        dismissKeyboard(stepTitle);
        return this;
    }

    private List<String> fieldLabels() {
        List<List<String>> lastRead = new ArrayList<>(List.of(List.of()));
        try {
            return mobile.actions.WaitActions.waitTime(driver, Duration.ofSeconds(15)).until(d -> {
                List<String> labels = labelsIn(d.getPageSource());
                lastRead.set(0, labels);
                return labels.isEmpty() || labels.stream().anyMatch(MeetingFormScreen::isBlank) ? null : labels;
            });
        } catch (TimeoutException e) {
            return lastRead.get(0).stream().filter(label -> !isBlank(label)).toList();
        }
    }

    private static boolean isBlank(String label) {
        return label.replace('\u00A0', ' ').isBlank();
    }

    private static List<String> labelsIn(String pageSource) {
        try {
            Document page = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                    .parse(new InputSource(new StringReader(pageSource)));
            NodeList nodes = (NodeList) XPathFactory.newInstance().newXPath()
                    .evaluate(FIELD_LABELS, page, XPathConstants.NODESET);
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < nodes.getLength(); i++) {
                labels.add(((Element) nodes.item(i)).getAttribute("text"));
            }
            return labels;
        } catch (Exception e) {
            throw new IllegalStateException("Could not read the meeting form's fields from the page source", e);
        }
    }

    @Step("Tap Summary")
    public MeetingSummaryScreen tapSummary() {
        elementActions.tap(summaryButton);
        return new MeetingSummaryScreen(driver);
    }
}
