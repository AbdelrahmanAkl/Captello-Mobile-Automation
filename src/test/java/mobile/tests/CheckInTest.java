package mobile.tests;

import mobile.pages.CaptureFormScreen;
import mobile.pages.MeetingDetailsScreen;
import mobile.tests.data.Lead;
import mobile.tests.data.ScheduledMeeting;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

public class CheckInTest extends MeetingTestBase {

    @Test(priority = 4, description = "Attendee searched by email on the event form is checked in from their meeting card, "
            + "and the meeting's details show them checked in")
    public void userCanCheckinAttendeesInsideMeetingAfterSearchFromEventForm() {
        Lead attendee = Lead.random();
        ScheduledMeeting meeting = scheduleMeeting(attendee);

        homeScreen = openAppSignedIn();
        CaptureFormScreen captureForm = homeScreen.openCaptureForm(homeScreen.firstEventName());
        captureForm.enterEmail(attendee.email());
        Assert.assertTrue(captureForm.isMeetingsDropdownDisplayed(), "Meetings dropdown should appear for " + attendee.email());

        captureForm.expandMeetingsList().checkInToMeeting(meeting.title());
        Assert.assertTrue(captureForm.isCheckedInToMeeting(meeting.title()),
                "The card of " + meeting.title() + " should show Checked In");

        MeetingDetailsScreen details = captureForm.openMeeting(meeting.title());
        Assert.assertTrue(details.isDisplayed(), "Meeting details page was not shown");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(details.isAttendeeCheckedIn(attendee.fullName()),
                attendee.fullName() + "'s Check in switch should be on");
        if (details.attendeesCount() == 1) {
            softAssert.assertTrue(details.isCheckAllInOnForAttendees(),
                    "With one attendee, the Attendees' Check all in switch should be on");
        }
        softAssert.assertAll();
    }
}
