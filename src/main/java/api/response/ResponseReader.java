package api.response;

import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

public final class ResponseReader {

    private static final List<String> MESSAGE_KEYS =
            List.of("message", "error", "error_description", "errors", "status", "detail", "title");

    private ResponseReader() {
    }

    public static JSONArray asList(Response response, String what) {
        String body = response.getBody().asString().trim();
        if (body.startsWith("[")) {
            return new JSONArray(body);
        }
        if (body.startsWith("{") && new JSONObject(body).has("data")) {
            return new JSONObject(body).getJSONArray("data");
        }
        throw new IllegalStateException("Unexpected response for " + what + ": " + failureSummary(response));
    }

    public static JSONObject asObject(Response response, String what) {
        String body = response.getBody().asString().trim();
        if (response.getStatusCode() >= 400 || !body.startsWith("{")) {
            throw new IllegalStateException("Unexpected response for " + what + ": " + failureSummary(response));
        }
        return new JSONObject(body);
    }

    public static String failureSummary(Response response) {
        String raw = response.getBody().asString().trim();
        String reason = "(no JSON body)";
        if (raw.startsWith("{")) {
            JSONObject json = new JSONObject(raw);
            StringBuilder messages = new StringBuilder();
            for (String key : MESSAGE_KEYS) {
                if (json.has(key)) {
                    messages.append(key).append("=").append(json.get(key)).append("; ");
                }
            }
            reason = messages.isEmpty() ? "fields: " + describeKeys(json) : messages.toString();
        } else if (raw.startsWith("[")) {
            reason = "(a list)";
        }
        String summary = "HTTP " + response.getStatusCode() + " " + reason;
        return summary.length() > 400 ? summary.substring(0, 400) + "..." : summary;
    }

    public static String describeKeys(JSONObject json) {
        StringBuilder out = new StringBuilder();
        for (String key : json.keySet()) {
            if (!out.isEmpty()) {
                out.append(", ");
            }
            out.append(key);
            Object value = json.get(key);
            if (value instanceof JSONArray array && !array.isEmpty() && array.get(0) instanceof JSONObject first) {
                value = first;
                out.append("[]");
            }
            if (value instanceof JSONObject object) {
                out.append("{").append(String.join(", ", object.keySet())).append("}");
            }
        }
        return out.toString();
    }

    public static boolean sameName(String a, String b) {
        return normalizeSpaces(a).equals(normalizeSpaces(b));
    }

    private static String normalizeSpaces(String text) {
        return text.trim().replaceAll("\\s+", " ");
    }
}
