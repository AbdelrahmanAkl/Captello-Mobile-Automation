package api.response;

import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

public record InstanceSettingsResponse(Map<String, Object> settings) {

    private static final Pattern HIDE_FLAG = Pattern.compile(
            "(?i).*(hide|hidden).*(meetingdetail|detailssection|title|description|agenda).*"
                    + "|(?i).*(meetingdetail|detailssection|title|description|agenda).*(hide|hidden).*");
    private static final Pattern SHOW_FLAG = Pattern.compile(
            "(?i).*(show|display|enable|visible).*(meetingdetail|detailssection).*"
                    + "|(?i).*(meetingdetail|detailssection).*(show|display|enable|visible).*");

    public static InstanceSettingsResponse from(Response response) {
        JSONObject body = ResponseReader.asObject(response, "GET /instances/{id}/settings");
        Map<String, Object> settings = new TreeMap<>();
        flatten("", body, settings);
        return new InstanceSettingsResponse(settings);
    }

    public boolean isMeetingDetailsSectionHidden() {
        List<String> hide = booleanKeys(HIDE_FLAG);
        if (hide.size() == 1) {
            return (Boolean) settings.get(hide.get(0));
        }
        List<String> show = booleanKeys(SHOW_FLAG);
        if (hide.isEmpty() && show.size() == 1) {
            return !(Boolean) settings.get(show.get(0));
        }
        throw new IllegalStateException("Can't tell which instance setting hides the meeting details section; "
                + "candidates " + hide + " / " + show + "; boolean settings: " + booleanKeys(Pattern.compile(".*")));
    }

    private List<String> booleanKeys(Pattern name) {
        return settings.entrySet().stream()
                .filter(e -> e.getValue() instanceof Boolean && name.matcher(e.getKey().replace(".", "")).matches())
                .map(Map.Entry::getKey)
                .toList();
    }

    private static void flatten(String prefix, Object value, Map<String, Object> out) {
        if (value instanceof JSONObject object) {
            for (String key : object.keySet()) {
                flatten(prefix.isEmpty() ? key : prefix + "." + key, object.get(key), out);
            }
        } else if (value instanceof JSONArray array) {
            for (int i = 0; i < array.length(); i++) {
                flatten(prefix + "[" + i + "]", array.get(i), out);
            }
        } else if (value instanceof Boolean || value instanceof Number || value instanceof String) {
            out.put(prefix, value);
        }
    }
}
