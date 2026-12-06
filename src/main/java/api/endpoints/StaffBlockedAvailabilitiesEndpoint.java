package api.endpoints;

import api.response.BlockedAvailabilitiesResponse;
import io.restassured.response.Response;

public final class StaffBlockedAvailabilitiesEndpoint {

    public static final String PATH = "/calendar/instance-staff-members/blocked-availabilities";

    private StaffBlockedAvailabilitiesEndpoint() {
    }

    public static Response request(String token, int hostId, int instanceId, long startTimestamp, long endTimestamp) {
        return MeetingPlatformRequest.get(token, PATH,
                "host.id", hostId,
                "instance.id", instanceId,
                "startTimestamp", startTimestamp,
                "endTimestamp", endTimestamp);
    }

    public static BlockedAvailabilitiesResponse get(String token, int hostId, int instanceId,
                                                    long startTimestamp, long endTimestamp) {
        return BlockedAvailabilitiesResponse.from(request(token, hostId, instanceId, startTimestamp, endTimestamp));
    }
}
