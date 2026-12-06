package mobile.tests;

import mobile.actions.AppActions;
import mobile.pages.MeetingListItem;
import mobile.pages.MeetingsScreen;
import mobile.tests.data.Lead;
import mobile.tests.data.ScheduledMeeting;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import utilities.logsUtils;

import java.util.List;
import java.util.function.Predicate;

public class MyMeetingsTest extends MeetingTestBase {

    private static final List<String> STATUS_TABS = List.of("Live", "Upcoming", "Completed");
    private static final double PHONE_HEIGHT_FRACTION = 0.6;
    private static final int MAX_SWIPES_TO_FIND = 25;
    private static final int SWIPES_TO_SAMPLE = 2;

    @Test(priority = 7, description = "User sees their meetings from the Events screen: each status tab shows meetings of that "
            + "status, and All lists their upcoming meeting among meetings of those statuses")
    public void userCanViewHisMeetingsFromHomeScreen() {
        ScheduledMeeting meeting = scheduleMeeting(Lead.random());
        AppActions appActions = new AppActions(getDriver());
        String expectedStart = meeting.cardStart(appActions.deviceZoneOffset());
        Predicate<MeetingListItem> isScheduledMeeting = card -> card.meetingType().equals(meeting.meetingType())
                && card.dateTime().startsWith(expectedStart)
                && card.location().equals(meeting.locationName());
        String scheduledDescription = meeting.meetingType() + " meeting starting " + expectedStart
                + " at " + meeting.locationName();

        homeScreen = openAppSignedIn();
        appActions.shortenDisplay(PHONE_HEIGHT_FRACTION);
        MeetingsScreen meetings = homeScreen.openAllMeetings();
        Assert.assertTrue(meetings.isDisplayed(), "Meetings screen was not shown");

        SoftAssert softAssert = new SoftAssert();

        for (String tab : STATUS_TABS) {
            meetings.openTab(tab);
            if (meetings.isEmpty()) {
                softAssert.assertNotEquals(tab, "Upcoming", "Upcoming should not be empty: " + scheduledDescription);
                continue;
            }
            List<MeetingListItem> cards = tab.equals("Upcoming")
                    ? meetings.readCardsUntil(read -> read.stream().anyMatch(isScheduledMeeting), MAX_SWIPES_TO_FIND)
                    : meetings.readCardsUntil(read -> false, SWIPES_TO_SAMPLE);
            for (MeetingListItem card : cards) {
                softAssert.assertEquals(card.status(), tab, "Status of " + card + " in the " + tab + " tab");
            }
            if (tab.equals("Upcoming")) {
                softAssert.assertTrue(cards.stream().anyMatch(isScheduledMeeting),
                        "Upcoming should list the scheduled " + scheduledDescription + "; read " + cards);
            }
        }

        List<MeetingListItem> all = meetings.openTab("All")
                .readCardsUntil(read -> read.stream().anyMatch(isScheduledMeeting), MAX_SWIPES_TO_FIND);
        softAssert.assertTrue(all.stream().anyMatch(isScheduledMeeting),
                "All should list the scheduled " + scheduledDescription + "; read " + all);
        for (MeetingListItem card : all) {
            softAssert.assertTrue(STATUS_TABS.contains(card.status()), "Unexpected status in All: " + card);
        }
        softAssert.assertAll();
    }

    @AfterMethod(alwaysRun = true)
    public void restoreDisplaySize() {
        try {
            new AppActions(getDriver()).resetDisplaySize();
        } catch (RuntimeException e) {
            logsUtils.warn("Could not reset the display size: " + e.getMessage());
        }
    }
}
