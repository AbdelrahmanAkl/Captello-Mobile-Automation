package api.endpoints;

import api.response.RoomsResponse;
import io.restassured.response.Response;

public final class RoomsEndpoint {

    public static final String PATH = "/calendar/rooms";

    private RoomsEndpoint() {
    }

    public static Response request(String token, int instanceId, int instanceMeetingTypeId) {
        return MeetingPlatformRequest.get(token, PATH,
                "instance.id", instanceId,
                "meetingTypes.id", instanceMeetingTypeId,
                "disablePagination", true,
                "onlyLoadAvailable", 0,
                "flowType", "internal");
    }

    public static RoomsResponse get(String token, int instanceId, int instanceMeetingTypeId) {
        return RoomsResponse.from(request(token, instanceId, instanceMeetingTypeId));
    }
}
