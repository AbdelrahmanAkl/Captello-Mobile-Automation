package api.endpoints;

import api.response.AuthResponse;
import io.restassured.response.Response;
import org.json.JSONObject;

import static io.restassured.RestAssured.given;

public final class WebAuthEndpoint {

    public static final String URL = "https://api2.leadliaison.com/api/v1/auth";

    private WebAuthEndpoint() {
    }

    public static Response request(String apiKey, String userName, String password) {
        JSONObject body = new JSONObject()
                .put("userName", userName)
                .put("password", password);
        return given()
                .auth().preemptive().basic(apiKey, "")
                .contentType("application/json")
                .body(body.toString())
                .post(URL);
    }

    public static AuthResponse get(String apiKey, String userName, String password) {
        return AuthResponse.from(request(apiKey, userName, password), "web");
    }
}
