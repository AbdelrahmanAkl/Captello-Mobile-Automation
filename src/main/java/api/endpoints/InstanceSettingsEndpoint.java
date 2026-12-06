package api.endpoints;

import api.response.InstanceSettingsResponse;
import io.restassured.response.Response;

public final class InstanceSettingsEndpoint {

    public static final String PATH = "/instances/%d/settings";

    private InstanceSettingsEndpoint() {
    }

    public static Response request(String token, int instanceId) {
        return MeetingPlatformRequest.get(token, PATH.formatted(instanceId));
    }

    public static InstanceSettingsResponse get(String token, int instanceId) {
        return InstanceSettingsResponse.from(request(token, instanceId));
    }
}
