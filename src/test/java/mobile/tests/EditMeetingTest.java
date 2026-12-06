package mobile.tests;

import api.MeetingPlatformApiClient;
import mobile.pages.MeetingCalendarScreen;
import mobile.pages.MeetingDetailsScreen;
import mobile.pages.MeetingSummaryScreen;
import mobile.pages.ScheduleMeetingScreen;
import mobile.tests.data.Lead;
import mobile.tests.data.ScheduledMeeting;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class EditMeetingTest extends MeetingTestBase {

    @Test(priority = 6, description = "User edits a meeting from the instance calendar (time, location, attendees, title, agenda; "
            + "not meeting type or category) and the details page shows the edited values")
    public void userCanEditMeetingSuccessfully() {
        Lead originalAttendee = Lead.random();
        ScheduledMeeting original = scheduleMeeting(originalAttendee);

        homeScreen = openAppSignedIn();
        MeetingCalendarScreen calendar = homeScreen.openMeetingsFromSideMenu().selectInstance(instance.name());
        MeetingDetailsScreen details = calendar.goToDate(original.date()).openMeeting(original.title());
        Assert.assertTrue(details.isDisplayed(), "Details of " + original.title() + " were not shown");

        MeetingPlatformApiClient.AvailableSlot newSlot = api.findAvailableSlot(instance.id(), meetingType,
                original.date());

        ScheduleMeetingScreen edit = details.tapEdit();
        Assert.assertEquals(edit.selectedMeetingType(), original.meetingType(), "Meeting type before editing");
        edit.selectTimeSlot(newSlot.start(), newSlot.durationMinutes())
                .selectLocationOtherThan(original.location());
        Lead addedAttendee = Lead.random();
        edit.addNewAttendee(addedAttendee.firstName(), addedAttendee.lastName(), addedAttendee.email(),
                FAKER.company().name().replaceAll("[^A-Za-z0-9 ]", ""), addedAttendee.jobTitle());

        String newDateAndTime = edit.selectedDateAndTime();
        String newLocation = edit.selectedLocation();
        String attendees = edit.selectedAttendees();
        assertAttendeesKept(attendees, originalAttendee, addedAttendee);
        Assert.assertNotEquals(newDateAndTime, original.dateAndTime(), "Date and time should have changed");
        Assert.assertNotEquals(newLocation, original.location(), "Location should have changed");

        String newTitle = "QA edited " + FAKER.lorem().word() + " " + FAKER.number().digits(6);
        String newAgenda = FAKER.lorem().sentence();
        MeetingSummaryScreen summary = edit.tapNextAndFillFormIfAny(label -> null);
        summary.setTitleAndAgenda(newTitle, newAgenda)
                .tapSchedule();
        ScheduledMeeting edited = new ScheduledMeeting(attendees, newTitle, newAgenda,
                original.meetingType(), original.category(), newDateAndTime, newLocation);

        MeetingDetailsScreen editedDetails = new MeetingDetailsScreen(getDriver());
        if (!editedDetails.isDisplayed(Duration.ofSeconds(10))) {
            editedDetails = new MeetingCalendarScreen(getDriver())
                    .goToDate(edited.date())
                    .openMeeting(edited.title());
        }

        assertDetailsMatch(editedDetails, edited, originalAttendee, addedAttendee);
    }

    private static void assertAttendeesKept(String attendees, Lead original, Lead added) {
        Assert.assertTrue(attendees.contains(original.fullName()) && attendees.contains(added.fullName()),
                "Attendees should list " + original.fullName() + " and " + added.fullName() + " but were " + attendees);
    }
}
