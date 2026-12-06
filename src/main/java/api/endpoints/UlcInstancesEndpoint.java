package api.endpoints;

import api.response.UlcInstancesResponse;
import io.restassured.response.Response;

public final class UlcInstancesEndpoint {

    public static final String PATH = "/calendar/ulc/instances";

    private UlcInstancesEndpoint() {
    }

    public static Response request(String token) {
        return MeetingPlatformRequest.get(token, PATH);
    }

    public static UlcInstancesResponse get(String token) {
        return UlcInstancesResponse.from(request(token));
    }
}
