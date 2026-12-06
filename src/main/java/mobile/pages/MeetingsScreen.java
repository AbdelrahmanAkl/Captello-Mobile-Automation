package mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import mobile.actions.GestureActions.Direction;
import mobile.actions.WaitActions;
import org.openqa.selenium.By;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.StringReader;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import static mobile.actions.Locators.text;

public class MeetingsScreen extends BasePage {

    private static final String CARDS = "//android.view.View[android.widget.TextView[@text='More >']]";
    private static final Pattern DATE_RANGE = Pattern.compile("\\d{1,2}:\\d{2} – \\d{1,2}:\\d{2}");

    private final By heading = text("Meetings");
    private final By cards = AppiumBy.xpath(CARDS);
    private final By noMeetingsMessage = text("No meetings");

    public MeetingsScreen(AppiumDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return elementActions.isElementDisplayed(heading) && elementActions.isElementDisplayed(tab("All"));
    }

    private static By tab(String name) {
        return AppiumBy.xpath("//android.view.View[@text='" + name + "']");
    }

    @Step("Open the {name} tab")
    public MeetingsScreen openTab(String name) {
        elementActions.tap(tab(name));
        WaitActions.waitTime(driver, Duration.ofSeconds(15)).until(d ->
                !d.findElements(cards).isEmpty() || !d.findElements(noMeetingsMessage).isEmpty());
        return this;
    }

    public boolean isEmpty() {
        return elementActions.countElements(noMeetingsMessage) > 0;
    }

    public List<MeetingListItem> readCardsUntil(Predicate<List<MeetingListItem>> done, int maxSwipes) {
        Set<MeetingListItem> seen = new LinkedHashSet<>(cardsInPage());
        int swipesWithoutNewCards = 0;
        for (int i = 0; i < maxSwipes && swipesWithoutNewCards < 2 && !done.test(new ArrayList<>(seen)); i++) {
            gestureActions.scroll(Direction.DOWN);
            swipesWithoutNewCards = waitForNewCards(seen, Duration.ofSeconds(3)) ? 0 : swipesWithoutNewCards + 1;
        }
        if (seen.isEmpty() && !isEmpty()) {
            throw new IllegalStateException("The tab shows meetings but none of their cards could be read");
        }
        return new ArrayList<>(seen);
    }

    private boolean waitForNewCards(Set<MeetingListItem> seen, Duration timeout) {
        long deadline = System.currentTimeMillis() + timeout.toMillis();
        do {
            if (seen.addAll(cardsInPage())) {
                return true;
            }
        } while (System.currentTimeMillis() < deadline);
        return false;
    }

    private List<MeetingListItem> cardsInPage() {
        try {
            Document page = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                    .parse(new InputSource(new StringReader(driver.getPageSource())));
            XPath xpath = XPathFactory.newInstance().newXPath();
            NodeList cardNodes = (NodeList) xpath.evaluate(CARDS, page, XPathConstants.NODESET);
            List<MeetingListItem> items = new ArrayList<>();
            for (int i = 0; i < cardNodes.getLength(); i++) {
                NodeList textNodes = (NodeList) xpath.evaluate(".//android.widget.TextView", cardNodes.item(i),
                        XPathConstants.NODESET);
                List<String> texts = new ArrayList<>();
                for (int j = 0; j < textNodes.getLength(); j++) {
                    String text = ((Element) textNodes.item(j)).getAttribute("text");
                    if (!text.isBlank() && !text.equals("More >")) {
                        texts.add(text);
                    }
                }
                MeetingListItem item = toItem(texts);
                if (item != null) {
                    items.add(item);
                }
            }
            return items;
        } catch (Exception e) {
            throw new IllegalStateException("Could not read the meeting cards from the page source", e);
        }
    }

    private static MeetingListItem toItem(List<String> texts) {
        int dateLine = -1;
        for (int i = 0; i < texts.size(); i++) {
            if (DATE_RANGE.matcher(texts.get(i)).find()) {
                dateLine = i;
                break;
            }
        }
        if (dateLine != 2) {
            return null;
        }
        return new MeetingListItem(texts.get(0), texts.get(1), texts.get(2), texts.subList(3, texts.size()));
    }
}
