package mobile.tests;

import api.MeetingPlatformApiClient;
import api.response.InstanceMeetingTypesResponse.InstanceMeetingType;
import api.response.MeetingTypeApprovalsResponse;
import api.response.UlcInstancesResponse.Instance;
import com.github.javafaker.Faker;
import mobile.pages.CaptureFormScreen;
import mobile.pages.HomeScreen;
import mobile.pages.MeetingDetailsScreen;
import mobile.pages.MeetingSummaryScreen;
import mobile.pages.ScheduleMeetingScreen;
import mobile.tests.data.Lead;
import mobile.tests.data.ScheduledMeeting;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.asserts.SoftAssert;

import java.time.LocalDate;
import java.time.ZoneId;

public abstract class MeetingTestBase extends TestBase {

    protected static final Faker FAKER = new Faker();

    protected MeetingPlatformApiClient api;
    protected HomeScreen homeScreen;
    protected Instance instance;
    protected InstanceMeetingType meetingType;
    protected MeetingTypeApprovalsResponse approvals;
    protected boolean meetingDetailsHidden;

    @BeforeClass(alwaysRun = true)
    public void signInToApi() {
        api = MeetingPlatformApiClient.signIn();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        homeScreen = openAppSignedIn();
        if (instance == null) {
            String eventName = homeScreen.firstEventName();
            MeetingPlatformApiClient mobileApi = MeetingPlatformApiClient.signInAsMobileUser();
            int eventId = mobileApi.getDeviceForms().byName(eventName).id();
            instance = mobileApi.getUlcInstances().forEvent(eventId)
                    .orElseThrow(() -> new IllegalStateException("No Meeting Platform instance is linked to event '"
                            + eventName + "' (" + eventId + ")"));
            approvals = api.getMeetingTypeApprovals(instance.id());
            meetingType = api.getMeetingTypes(instance.id()).stream()
                    .filter(type -> approvals.byName(type.name()).isScheduledWithoutApproval())
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Instance " + instance.name()
                            + " has no meeting type that is scheduled without approval"));
            meetingDetailsHidden = api.getInstanceSettings(instance.id()).isMeetingDetailsSectionHidden();
        }
    }

    protected ScheduledMeeting scheduleMeeting(Lead lead) {
        String eventName = homeScreen.firstEventName();
        CaptureFormScreen captureForm = homeScreen.openCaptureForm(eventName);
        Assert.assertTrue(captureForm.isDisplayed(), "Capture form of " + eventName + " was not shown");

        ScheduleMeetingScreen scheduleMeeting = captureForm
                .fillForm(lead.firstName(), lead.lastName(), lead.email(), lead.phone(), lead.jobTitle())
                .tapScheduleMeeting(instance.name());
        Assert.assertTrue(scheduleMeeting.isDisplayed(), "Schedule Meeting screen was not shown");
        Assert.assertEquals(scheduleMeeting.selectedAttendees(), lead.fullName(),
                "The captured lead should be pre-selected as the attendee");

        chooseMeetingOptions(scheduleMeeting);
        return finishScheduling(scheduleMeeting, lead);
    }

    protected void chooseMeetingOptions(ScheduleMeetingScreen scheduleMeeting) {
        LocalDate today = LocalDate.now(instance.timeZone() != null ? instance.timeZone() : ZoneId.systemDefault());
        MeetingPlatformApiClient.AvailableSlot slot = api.findAvailableSlot(instance.id(), meetingType, today);
        scheduleMeeting.selectMeetingType(meetingType.name())
                .selectFirstCategoryIfAny()
                .selectTimeSlot(slot.start(), slot.durationMinutes())
                .selectFirstAvailableLocation();
    }

    protected ScheduledMeeting finishScheduling(ScheduleMeetingScreen scheduleMeeting, Lead attendee) {
        String chosenType = scheduleMeeting.selectedMeetingType();
        String category = scheduleMeeting.selectedCategory();
        String dateAndTime = scheduleMeeting.selectedDateAndTime();
        String location = scheduleMeeting.selectedLocation();

        MeetingSummaryScreen summary = scheduleMeeting.tapNextAndFillFormIfAny(MeetingTestBase::formValueFor);
        String title;
        String agenda;
        if (meetingDetailsHidden) {
            title = chosenType;
            agenda = "";
        } else {
            title = "QA " + FAKER.lorem().word() + " " + FAKER.number().digits(6);
            agenda = FAKER.lorem().sentence();
            summary.setTitleAndAgenda(title, agenda);
        }
        summary.tapSchedule();

        return new ScheduledMeeting(attendee.fullName(), title, agenda, chosenType, category, dateAndTime, location);
    }

    protected void assertDetailsMatch(MeetingDetailsScreen details, ScheduledMeeting meeting, Lead... attendees) {
        Assert.assertTrue(details.isDisplayed(), "Meeting details page was not shown");
        SoftAssert softAssert = new SoftAssert();
        if (!meetingDetailsHidden) {
            softAssert.assertEquals(details.title(), meeting.title(), "Title");
            softAssert.assertEquals(details.agenda(), meeting.agenda(), "Description/Agenda");
        }
        softAssert.assertEquals(details.status(), approvals.byName(meeting.meetingType()).expectedStatusForInternalMeeting(),
                "Status");
        softAssert.assertEquals(details.dateAndTime(), meeting.dateAndTime(), "Date and time");
        if (meeting.category().isEmpty()) {
            softAssert.assertFalse(details.hasCategory(), "A meeting without a category should show no Category row");
        } else {
            softAssert.assertEquals(details.category(), meeting.category(), "Category");
        }
        softAssert.assertTrue(details.location().endsWith(orDash(meeting.locationName())),
                "Location should end with " + orDash(meeting.locationName()) + " but was " + details.location());
        for (Lead attendee : attendees) {
            softAssert.assertTrue(details.isAttendeeListed(attendee.fullName()), "Attendee " + attendee.fullName() + " not listed");
            softAssert.assertTrue(details.isAttendeeListed(attendee.email()), "Attendee email " + attendee.email() + " not listed");
        }
        softAssert.assertAll();
    }

    private static String formValueFor(String label) {
        String l = label.toLowerCase();
        if (l.contains("date") || l.contains("time")) {
            return null;
        }
        if (l.matches(".*(price|amount|number|qty|quantity|phone|count|age).*")) {
            return String.valueOf(FAKER.number().numberBetween(10, 1000));
        }
        return FAKER.company().name().replaceAll("[^A-Za-z0-9 ]", "");
    }

    protected static String orDash(String value) {
        return value.isEmpty() ? "-" : value;
    }
}
