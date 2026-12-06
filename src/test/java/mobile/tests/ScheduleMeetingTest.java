package mobile.tests;

import mobile.actions.AppActions;
import mobile.pages.CaptureFormScreen;
import mobile.pages.MeetingCalendarScreen;
import mobile.pages.MeetingCard;
import mobile.pages.MeetingDetailsScreen;
import mobile.tests.data.Lead;
import mobile.tests.data.ScheduledMeeting;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

public class ScheduleMeetingTest extends MeetingTestBase {

    private static final int MEETINGS_TO_SCHEDULE = 2;

    @Test(priority = 2, description = "Lead captured from the event form gets a meeting scheduled with them as the attendee")
    public void userCanScheduleMeetingFromEventForm() {
        Lead lead = Lead.random();

        ScheduledMeeting meeting = scheduleMeeting(lead);
        MeetingDetailsScreen details = new MeetingCalendarScreen(getDriver())
                .goToDate(meeting.date())
                .openMeeting(meeting.title());

        assertDetailsMatch(details, meeting, lead);
    }

    @Test(priority = 3, description = "Entering an attendee's email on the event form lists their existing meetings")
    public void checkMeetingDisplayedForAttendeeEmailSearchedFromtheEventForm() {
        Lead lead = Lead.random();
        List<ScheduledMeeting> scheduled = new ArrayList<>();
        for (int i = 0; i < MEETINGS_TO_SCHEDULE; i++) {
            if (i > 0) {
                homeScreen = openAppSignedIn();
            }
            scheduled.add(scheduleMeeting(lead));
        }

        homeScreen = openAppSignedIn();
        CaptureFormScreen captureForm = homeScreen.openCaptureForm(homeScreen.firstEventName());
        captureForm.enterEmail(lead.email());
        Assert.assertTrue(captureForm.isMeetingsDropdownDisplayed(), "Meetings dropdown should appear for " + lead.email());

        List<MeetingCard> cards = captureForm.expandMeetingsList().meetingCards();

        Assert.assertEquals(cards.size(), scheduled.size(), "Number of meeting cards for " + lead.email());
        ZoneOffset deviceOffset = new AppActions(getDriver()).deviceZoneOffset();
        SoftAssert softAssert = new SoftAssert();
        for (ScheduledMeeting meeting : scheduled) {
            MeetingCard card = cards.stream().filter(c -> c.title().equals(meeting.title())).findFirst().orElse(null);
            softAssert.assertNotNull(card, "No card titled " + meeting.title() + " in " + cards);
            if (card == null) {
                continue;
            }
            softAssert.assertTrue(card.dateTime().startsWith(meeting.cardStart(deviceOffset)),
                    "Date and time of " + card + " should start with " + meeting.cardStart(deviceOffset));
            if (!meeting.location().isEmpty()) {
                softAssert.assertTrue(card.details().contains(meeting.locationName()),
                        "Card " + card + " should show location " + meeting.locationName());
            }
        }
        softAssert.assertAll();
    }
}
