package api.endpoints;

import api.response.InstanceMeetingTypesResponse;
import io.restassured.response.Response;

public final class InstanceMeetingTypesEndpoint {

    public static final String PATH = "/calendar/instance-meeting-types";

    private InstanceMeetingTypesEndpoint() {
    }

    public static Response request(String token, int instanceId) {
        return MeetingPlatformRequest.get(token, PATH,
                "instance.id", instanceId,
                "meetingType.name", "",
                "order[meetingType.name]", "ASC",
                "mode.alias[]", new String[]{"single", "both"},
                "disablePagination", true);
    }

    public static InstanceMeetingTypesResponse get(String token, int instanceId) {
        return InstanceMeetingTypesResponse.from(request(token, instanceId));
    }
}
