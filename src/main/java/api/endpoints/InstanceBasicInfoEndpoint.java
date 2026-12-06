package api.endpoints;

import api.response.InstanceBasicInfoResponse;
import io.restassured.response.Response;

public final class InstanceBasicInfoEndpoint {

    public static final String PATH = "/instances/%d/basic-info";

    private InstanceBasicInfoEndpoint() {
    }

    public static Response request(String token, int instanceId) {
        return MeetingPlatformRequest.get(token, PATH.formatted(instanceId));
    }

    public static InstanceBasicInfoResponse get(String token, int instanceId) {
        return InstanceBasicInfoResponse.from(request(token, instanceId));
    }
}
