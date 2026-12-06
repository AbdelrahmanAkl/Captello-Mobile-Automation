package mobile.tests;

import api.ApiAuth;
import api.MeetingPlatformApiClient;
import api.endpoints.DeviceFormsEndpoint;
import api.endpoints.InstanceMeetingTypesEndpoint;
import api.endpoints.MeetingTypeApprovalsEndpoint;
import api.endpoints.UlcInstancesEndpoint;
import api.response.DeviceFormsResponse;
import api.response.InstanceMeetingTypesResponse.InstanceMeetingType;
import api.response.InstanceSettingsResponse;
import api.response.ResponseReader;
import api.response.RoomsResponse.Room;
import api.response.UlcInstancesResponse;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import utilities.logsUtils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class ApiProbeTest {

    @Test(description = "Web (MMP) API sign-in returns a token")
    public void webAuth() {
        String token = ApiAuth.webToken();
        logsUtils.info("Web token OK, length " + token.length() + ", looks like a JWT: " + (token.split("\\.").length == 3));
    }

    @Test(description = "Mobile (Captello) API sign-in returns a token")
    public void mobileAuth() {
        String token = ApiAuth.mobileToken();
        logsUtils.info("Mobile token OK, length " + token.length() + ", looks like a JWT: " + (token.split("\\.").length == 3));
    }

    @Test(description = "Lists Meeting Platform instances with the Captello event each is linked to",
            dependsOnMethods = "mobileAuth")
    public void listInstancesWithMobileToken() {
        UlcInstancesResponse instances = UlcInstancesEndpoint.get(ApiAuth.mobileToken());
        Assert.assertFalse(instances.instances().isEmpty(), "No instances returned");
        writeLines("api-probe-instances.txt",
                instances.instances().stream().map(UlcInstancesResponse.Instance::toString).toList());
    }

    @Test(description = "Device forms (the app's events) with their ids, from forms.json",
            dependsOnMethods = "mobileAuth")
    public void deviceFormsWithMobileToken() {
        String token = ApiAuth.mobileToken();
        Response raw = DeviceFormsEndpoint.request(token);
        String body = raw.getBody().asString().trim();
        List<String> lines = new ArrayList<>();
        lines.add("HTTP " + raw.getStatusCode() + ", fields: " + (body.startsWith("{")
                ? ResponseReader.describeKeys(new org.json.JSONObject(body))
                : body.startsWith("[") ? "(a list)" : "(not JSON)"));
        writeLines("api-probe-device-forms.txt", lines);
        DeviceFormsResponse forms = DeviceFormsResponse.from(raw);
        Assert.assertFalse(forms.forms().isEmpty(), "No device forms returned");
        forms.forms().forEach(form -> lines.add(form.toString()));
        writeLines("api-probe-device-forms.txt", lines);
    }

    @Test(description = "Finds a meeting-types endpoint the mobile token is allowed to call",
            dependsOnMethods = "mobileAuth")
    public void meetingTypeEndpointsWithMobileToken() {
        String token = ApiAuth.mobileToken();
        int instanceId = probeInstanceId();
        List<String> lines = new ArrayList<>();
        lines.add("instanceId=" + instanceId);
        lines.add(MeetingTypeApprovalsEndpoint.PATH.formatted(instanceId) + " -> "
                + describe(MeetingTypeApprovalsEndpoint.request(token, instanceId)));
        lines.add(InstanceMeetingTypesEndpoint.PATH + " -> "
                + describe(InstanceMeetingTypesEndpoint.request(token, instanceId)));
        writeLines("api-probe-meeting-types.txt", lines);
    }

    @Test(description = "Meeting types of the instance, read as a list",
            dependsOnMethods = {"webAuth", "mobileAuth"})
    public void meetingTypesWithWebToken() {
        List<InstanceMeetingType> types = MeetingPlatformApiClient.signIn().getMeetingTypes(probeInstanceId());
        Assert.assertFalse(types.isEmpty(), "The instance has no meeting types");
        writeLines("api-probe-meeting-types-web.txt", types.stream().map(InstanceMeetingType::toString).toList());
    }

    @Test(description = "Each meeting type's approval workflow gives Scheduled or Pending, and at least one "
            + "type is scheduled without approval (setUp needs one)", dependsOnMethods = "meetingTypesWithWebToken")
    public void approvalStatusPerMeetingType() {
        MeetingPlatformApiClient api = MeetingPlatformApiClient.signIn();
        int instanceId = probeInstanceId();
        List<String> lines = new ArrayList<>();
        for (InstanceMeetingType type : api.getMeetingTypes(instanceId)) {
            String status = api.getExpectedStatusForInternalMeeting(instanceId, type.name());
            Assert.assertTrue(List.of("Scheduled", "Pending").contains(status), type.name() + " -> " + status);
            lines.add(type.name() + " -> " + status);
        }
        Assert.assertFalse(api.getMeetingTypesScheduledWithoutApproval(instanceId).isEmpty(),
                "No meeting type is scheduled without approval");
        writeLines("api-probe-approvals.txt", lines);
    }

    @Test(description = "Rooms for the instance's first meeting type, read as a list (it may be empty)",
            dependsOnMethods = "meetingTypesWithWebToken")
    public void roomsForMeetingType() {
        MeetingPlatformApiClient api = MeetingPlatformApiClient.signIn();
        int instanceId = probeInstanceId();
        InstanceMeetingType firstType = api.getMeetingTypes(instanceId).get(0);
        List<Room> rooms = api.getRooms(instanceId, firstType.id());
        writeLines("api-probe-rooms.txt", List.of(firstType.name() + ": " + rooms));
    }

    @Test(description = "A free slot from the instance's basic info and both blocked-availability endpoints",
            dependsOnMethods = "approvalStatusPerMeetingType")
    public void freeSlotFromBlockedTimes() {
        MeetingPlatformApiClient api = MeetingPlatformApiClient.signIn();
        int instanceId = probeInstanceId();
        InstanceMeetingType meetingType = api.getMeetingTypesScheduledWithoutApproval(instanceId).get(0);
        MeetingPlatformApiClient.AvailableSlot slot = api.findAvailableSlot(instanceId, meetingType, LocalDate.now());
        Assert.assertTrue(slot.start().isAfter(ZonedDateTime.now()), "Slot should be in the future: " + slot);
        Assert.assertTrue(slot.durationMinutes() > 0, "Slot should have a duration: " + slot);
        writeLines("api-probe-free-slot.txt", List.of(meetingType.name() + ": " + slot));
    }

    @Test(description = "Lists the instance's settings and whether the meeting details section is hidden",
            dependsOnMethods = {"webAuth", "mobileAuth"})
    public void meetingDetailsSectionSetting() {
        int instanceId = probeInstanceId();
        InstanceSettingsResponse settings = MeetingPlatformApiClient.signIn().getInstanceSettings(instanceId);
        List<String> lines = new ArrayList<>();
        lines.add("instanceId=" + instanceId);
        settings.settings().forEach((name, value) -> lines.add(name + " = " + value));
        writeLines("api-probe-instance-settings.txt", lines);
        lines.add("meeting details section hidden: " + settings.isMeetingDetailsSectionHidden());
        writeLines("api-probe-instance-settings.txt", lines);
    }

    private static int probeInstanceId() {
        return MeetingPlatformApiClient.signInAsMobileUser()
                .getInstanceIdForEvent(Integer.parseInt(System.getProperty("eventId", "93151")));
    }

    private static String describe(Response response) {
        if (response.getStatusCode() < 400) {
            try {
                return "HTTP " + response.getStatusCode() + " "
                        + ResponseReader.asList(response, "probe").length() + " items";
            } catch (IllegalStateException notAList) {
            }
        }
        return ResponseReader.failureSummary(response);
    }

    private static void writeLines(String fileName, List<String> lines) {
        try {
            Path file = Path.of("build", "tmp", fileName);
            Files.createDirectories(file.getParent());
            Files.write(file, lines);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
