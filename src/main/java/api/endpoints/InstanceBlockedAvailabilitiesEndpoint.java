package api.endpoints;

import api.response.BlockedAvailabilitiesResponse;
import io.restassured.response.Response;

public final class InstanceBlockedAvailabilitiesEndpoint {

    public static final String PATH = "/calendar/instances/blocked-availabilities";

    private InstanceBlockedAvailabilitiesEndpoint() {
    }

    public static Response request(String token, int instanceId, long startTimestamp, long endTimestamp) {
        return MeetingPlatformRequest.get(token, PATH,
                "instance.id", instanceId,
                "startTimestamp", startTimestamp,
                "endTimestamp", endTimestamp);
    }

    public static BlockedAvailabilitiesResponse get(String token, int instanceId, long startTimestamp, long endTimestamp) {
        return BlockedAvailabilitiesResponse.from(request(token, instanceId, startTimestamp, endTimestamp));
    }
}
