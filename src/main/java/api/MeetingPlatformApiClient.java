package api;

import api.endpoints.DeviceFormsEndpoint;
import api.endpoints.InstanceBasicInfoEndpoint;
import api.endpoints.InstanceBlockedAvailabilitiesEndpoint;
import api.endpoints.InstanceMeetingTypesEndpoint;
import api.endpoints.InstanceSettingsEndpoint;
import api.endpoints.MeetingTypeApprovalsEndpoint;
import api.endpoints.RoomsEndpoint;
import api.endpoints.StaffBlockedAvailabilitiesEndpoint;
import api.endpoints.UlcInstancesEndpoint;
import api.response.BlockedAvailabilitiesResponse.BlockedInterval;
import api.response.DeviceFormsResponse;
import api.response.InstanceBasicInfoResponse;
import api.response.InstanceSettingsResponse;
import api.response.InstanceMeetingTypesResponse.InstanceMeetingType;
import api.response.MeetingTypeApprovalsResponse;
import api.response.RoomsResponse.Room;
import api.response.UlcInstancesResponse;
import org.json.JSONObject;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class MeetingPlatformApiClient {

    private final String token;

    public MeetingPlatformApiClient(String token) {
        this.token = token;
    }

    public static MeetingPlatformApiClient signIn() {
        return new MeetingPlatformApiClient(ApiAuth.webToken());
    }

    public static MeetingPlatformApiClient signInAsMobileUser() {
        return new MeetingPlatformApiClient(ApiAuth.mobileToken());
    }

    public DeviceFormsResponse getDeviceForms() {
        return DeviceFormsEndpoint.get(token);
    }

    public UlcInstancesResponse getUlcInstances() {
        return UlcInstancesEndpoint.get(token);
    }

    public int getInstanceIdForEvent(int eventId) {
        return getUlcInstances().forEvent(eventId)
                .orElseThrow(() -> new IllegalStateException("No Meeting Platform instance is linked to event " + eventId))
                .id();
    }

    public InstanceSettingsResponse getInstanceSettings(int instanceId) {
        return InstanceSettingsEndpoint.get(token, instanceId);
    }

    public List<InstanceMeetingType> getMeetingTypes(int instanceId) {
        return InstanceMeetingTypesEndpoint.get(token, instanceId).meetingTypes();
    }

    public MeetingTypeApprovalsResponse getMeetingTypeApprovals(int instanceId) {
        return MeetingTypeApprovalsEndpoint.get(token, instanceId);
    }

    public List<InstanceMeetingType> getMeetingTypesScheduledWithoutApproval(int instanceId) {
        MeetingTypeApprovalsResponse approvals = getMeetingTypeApprovals(instanceId);
        return getMeetingTypes(instanceId).stream()
                .filter(type -> approvals.byName(type.name()).isScheduledWithoutApproval())
                .toList();
    }

    public String getExpectedStatusForInternalMeeting(int instanceId, String meetingTypeName) {
        return getMeetingTypeApprovals(instanceId).byName(meetingTypeName).expectedStatusForInternalMeeting();
    }

    public List<Room> getRooms(int instanceId, int instanceMeetingTypeId) {
        return RoomsEndpoint.get(token, instanceId, instanceMeetingTypeId).rooms();
    }

    private static final int BUSINESS_HOUR_START = 9;
    private static final int BUSINESS_HOUR_END = 17;
    private static final int DAYS_TO_SEARCH = 14;

    public record AvailableSlot(ZonedDateTime start, int durationMinutes) {
    }

    public AvailableSlot findAvailableSlot(int instanceId, InstanceMeetingType meetingType, LocalDate searchFrom) {
        InstanceBasicInfoResponse basicInfo = InstanceBasicInfoEndpoint.get(token, instanceId);
        ZoneId zone = basicInfo.timeZone();
        int durationMinutes = meetingType.shortestDurationMinutes();
        int hostId = currentUserId();

        ZonedDateTime dayStart = searchFrom.atStartOfDay(zone);
        if (dayStart.isBefore(basicInfo.start())) {
            dayStart = basicInfo.start().toLocalDate().atStartOfDay(zone);
        }
        long notBefore = ZonedDateTime.now(zone).plusMinutes(durationMinutes).toEpochSecond();
        for (int day = 0; day < DAYS_TO_SEARCH; day++, dayStart = dayStart.plusDays(1)) {
            long from = dayStart.toEpochSecond();
            long to = dayStart.plusDays(1).toEpochSecond();
            List<BlockedInterval> busy = new ArrayList<>();
            busy.addAll(StaffBlockedAvailabilitiesEndpoint.get(token, hostId, instanceId, from, to).intervals());
            busy.addAll(InstanceBlockedAvailabilitiesEndpoint.get(token, instanceId, from, to).intervals());

            Long start = earliestFreeStart(busy, dayStart, durationMinutes, notBefore);
            if (start != null) {
                return new AvailableSlot(ZonedDateTime.ofInstant(Instant.ofEpochSecond(start), zone), durationMinutes);
            }
        }
        throw new IllegalStateException("No free " + durationMinutes + "-minute slot for '" + meetingType.name()
                + "' on instance " + instanceId + " in the " + DAYS_TO_SEARCH + " days from " + searchFrom);
    }

    private static Long earliestFreeStart(List<BlockedInterval> busy, ZonedDateTime dayStart, int durationMinutes,
                                          long notBefore) {
        long length = durationMinutes * 60L;
        long end = dayStart.withHour(BUSINESS_HOUR_END).toEpochSecond();
        for (long start = dayStart.withHour(BUSINESS_HOUR_START).toEpochSecond(); start + length <= end; start += 1800) {
            if (start < notBefore) {
                continue;
            }
            long candidate = start;
            if (busy.stream().noneMatch(interval -> interval.overlaps(candidate, candidate + length))) {
                return candidate;
            }
        }
        return null;
    }

    private int currentUserId() {
        String payload = token.split("\\.")[1];
        return new JSONObject(new String(Base64.getUrlDecoder().decode(payload))).getInt("uid");
    }
}
