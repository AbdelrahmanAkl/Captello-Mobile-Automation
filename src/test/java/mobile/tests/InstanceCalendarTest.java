package mobile.tests;

import mobile.pages.MeetingCalendarScreen;
import mobile.pages.MeetingDetailsScreen;
import mobile.pages.ScheduleMeetingScreen;
import mobile.tests.data.Lead;
import mobile.tests.data.ScheduledMeeting;
import org.testng.Assert;
import org.testng.annotations.Test;

public class InstanceCalendarTest extends MeetingTestBase {

    @Test(priority = 5, description = "User schedules a meeting from an instance's calendar (Side menu > Meetings > instance > + > "
            + "Add new meeting) with a new attendee, and the details page shows it")
    public void userCanScheduleMeetingFromInstanceCalendar() {
        MeetingCalendarScreen calendar = homeScreen.openMeetingsFromSideMenu().selectInstance(instance.name());
        Assert.assertTrue(calendar.isDisplayed(), "Calendar of instance " + instance.name() + " was not shown");

        ScheduleMeetingScreen scheduleMeeting = calendar.addNewMeeting();
        Assert.assertTrue(scheduleMeeting.isDisplayed(), "Schedule Meeting screen was not shown");

        chooseMeetingOptions(scheduleMeeting);
        Lead attendee = Lead.random();
        scheduleMeeting.addNewAttendee(attendee.firstName(), attendee.lastName(), attendee.email(),
                FAKER.company().name().replaceAll("[^A-Za-z0-9 ]", ""), attendee.jobTitle());
        Assert.assertEquals(scheduleMeeting.selectedAttendees(), attendee.fullName(),
                "The new attendee should be selected");

        ScheduledMeeting meeting = finishScheduling(scheduleMeeting, attendee);
        MeetingDetailsScreen details = new MeetingCalendarScreen(getDriver())
                .goToDate(meeting.date())
                .openMeeting(meeting.title());

        assertDetailsMatch(details, meeting, attendee);
    }
}
