package api.endpoints;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

final class MeetingPlatformRequest {

    static final String BASE_URL = "https://api2.leadliaison.com/api/v1/meeting-platform";

    private MeetingPlatformRequest() {
    }

    static Response get(String token, String path, Object... nameValuePairs) {
        RequestSpecification request = given().header("Authorization", "Bearer " + token);
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = (String) nameValuePairs[i];
            Object value = nameValuePairs[i + 1];
            request = value instanceof String[] values
                    ? request.queryParam(name, (Object[]) values)
                    : request.queryParam(name, value);
        }
        return request.get(BASE_URL + path);
    }
}
