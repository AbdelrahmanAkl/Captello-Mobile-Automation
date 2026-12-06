package api.endpoints;

import api.response.AuthResponse;
import io.restassured.response.Response;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static io.restassured.RestAssured.given;

public final class MobileAuthEndpoint {

    public static final String URL = "https://api.leadliaison.com/v1.0/auth.json";

    private MobileAuthEndpoint() {
    }

    public static Response request(String email, String authCode, String osVersion, String appVersion) {
        JSONObject body = new JSONObject()
                .put("auth_type", "device_form")
                .put("cordova", 1)
                .put("device_platform", "android")
                .put("device_model", "Android Emulator")
                .put("device_manufacture", "Google")
                .put("device_os_version", osVersion)
                .put("device_uuid", UUID.nameUUIDFromBytes(("mmp-mobile-automation:" + email)
                        .getBytes(StandardCharsets.UTF_8)).toString())
                .put("bundle_id", "com.leadliaison.captello")
                .put("localization", "en")
                .put("app_version", appVersion)
                .put("device_name", email)
                .put("invitation_code", authCode);
        return given()
                .contentType("application/json")
                .body(body.toString())
                .post(URL);
    }

    public static AuthResponse get(String email, String authCode, String osVersion, String appVersion) {
        return AuthResponse.from(request(email, authCode, osVersion, appVersion), "mobile");
    }
}
