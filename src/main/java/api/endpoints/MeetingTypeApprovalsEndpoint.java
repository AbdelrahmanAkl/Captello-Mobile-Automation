package api.endpoints;

import api.response.MeetingTypeApprovalsResponse;
import io.restassured.response.Response;

public final class MeetingTypeApprovalsEndpoint {

    public static final String PATH = "/instances/%d/meeting-types";

    private MeetingTypeApprovalsEndpoint() {
    }

    public static Response request(String token, int instanceId) {
        return MeetingPlatformRequest.get(token, PATH.formatted(instanceId), "disablePagination", true);
    }

    public static MeetingTypeApprovalsResponse get(String token, int instanceId) {
        return MeetingTypeApprovalsResponse.from(request(token, instanceId));
    }
}
