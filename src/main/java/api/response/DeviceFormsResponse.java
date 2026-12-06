package api.response;

import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record DeviceFormsResponse(List<DeviceForm> forms) {

    private static final List<String> LIST_KEYS = List.of("data", "forms", "records", "results", "items");
    private static final List<String> ID_KEYS = List.of("id", "form_id");
    private static final List<String> NAME_KEYS = List.of("name", "form_name", "title");
    private static final Pattern TRAILING_DIGITS = Pattern.compile("(\\d+)$");

    public record DeviceForm(int id, String name) {
    }

    public static DeviceFormsResponse from(Response response) {
        JSONArray items = listIn(response);
        List<DeviceForm> forms = new ArrayList<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            forms.add(new DeviceForm(numericId(first(item, ID_KEYS)), first(item, NAME_KEYS)));
        }
        return new DeviceFormsResponse(forms);
    }

    public DeviceForm byName(String name) {
        return forms.stream().filter(form -> ResponseReader.sameName(form.name(), name)).findFirst()
                .orElseThrow(() -> new IllegalStateException("No device form (event) named '" + name + "' in "
                        + forms.stream().map(DeviceForm::name).toList()));
    }

    private static JSONArray listIn(Response response) {
        String body = response.getBody().asString().trim();
        if (response.getStatusCode() < 400 && body.startsWith("[")) {
            return new JSONArray(body);
        }
        if (response.getStatusCode() < 400 && body.startsWith("{")) {
            JSONObject json = new JSONObject(body);
            for (String key : LIST_KEYS) {
                Object value = json.opt(key);
                if (value instanceof JSONArray array) {
                    return array;
                }
                if (value instanceof JSONObject inner) {
                    for (String innerKey : LIST_KEYS) {
                        if (inner.opt(innerKey) instanceof JSONArray array) {
                            return array;
                        }
                    }
                }
            }
        }
        throw new IllegalStateException("Unexpected response for GET forms.json: " + ResponseReader.failureSummary(response));
    }

    private static int numericId(String id) {
        Matcher digits = TRAILING_DIGITS.matcher(id);
        if (!digits.find()) {
            throw new IllegalStateException("Device form id '" + id + "' has no number");
        }
        return Integer.parseInt(digits.group(1));
    }

    private static String first(JSONObject item, List<String> keys) {
        for (String key : keys) {
            if (item.has(key) && !item.isNull(key)) {
                return String.valueOf(item.get(key));
            }
        }
        throw new IllegalStateException("A device form has none of " + keys + "; fields: " + item.keySet());
    }
}
