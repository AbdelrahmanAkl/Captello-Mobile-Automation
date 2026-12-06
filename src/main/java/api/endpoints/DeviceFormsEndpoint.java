package api.endpoints;

import api.response.DeviceFormsResponse;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public final class DeviceFormsEndpoint {

    public static final String URL = "https://api.leadliaison.com/v1.0/forms.json";
    private static final int PAGE_SIZE = 100;

    private DeviceFormsEndpoint() {
    }

    public static Response request(String mobileToken) {
        return given()
                .header("Authorization", "Bearer " + mobileToken)
                .queryParam("form_type", "device")
                .queryParam("mode", "device_sync")
                .queryParam("limit", PAGE_SIZE)
                .get(URL);
    }

    public static DeviceFormsResponse get(String mobileToken) {
        return DeviceFormsResponse.from(request(mobileToken));
    }
}
