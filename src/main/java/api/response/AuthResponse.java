package api.response;

import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

public record AuthResponse(String token) {

    private static final List<String> TOKEN_KEYS =
            List.of("auth_info", "jwt", "token", "access_token", "accessToken", "auth_token");
    private static final List<String> WRAPPER_KEYS = List.of("data", "auth_info", "result", "records");

    public static AuthResponse from(Response response, String kind) {
        String raw = response.getBody().asString().trim();
        if (response.getStatusCode() >= 400 || !raw.startsWith("{")) {
            throw new IllegalStateException(kind + " auth failed: " + ResponseReader.failureSummary(response));
        }
        JSONObject json = new JSONObject(raw);
        String token = findToken(json);
        if (token == null) {
            throw new IllegalStateException(kind + " auth response has no token field; fields: "
                    + ResponseReader.describeKeys(json));
        }
        return new AuthResponse(token);
    }

    private static String findToken(JSONObject json) {
        for (String key : TOKEN_KEYS) {
            if (json.opt(key) instanceof String value && !value.isBlank()) {
                return value;
            }
        }
        for (String wrapper : WRAPPER_KEYS) {
            Object inner = json.opt(wrapper);
            if (inner instanceof JSONArray array && !array.isEmpty() && array.get(0) instanceof JSONObject first) {
                inner = first;
            }
            if (inner instanceof JSONObject object) {
                String token = findToken(object);
                if (token != null) {
                    return token;
                }
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return "AuthResponse[token length " + token.length() + "]";
    }
}
