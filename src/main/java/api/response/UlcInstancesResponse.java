package api.response;

import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record UlcInstancesResponse(List<Instance> instances) {

    public record Instance(int id, String name, ZoneId timeZone, long startTimestamp, long endTimestamp,
                           Integer eventId, String eventName) {
    }

    public static UlcInstancesResponse from(Response response) {
        JSONArray items = ResponseReader.asList(response, "GET /calendar/ulc/instances");
        List<Instance> instances = new ArrayList<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            JSONObject timezone = item.optJSONObject("timezone");
            JSONObject event = item.optJSONObject("event");
            instances.add(new Instance(
                    item.getInt("id"),
                    item.getString("name"),
                    timezone == null ? null : ZoneId.of(timezone.getString("standardName")),
                    item.optLong("startTimestamp"),
                    item.optLong("endTimestamp"),
                    event == null ? null : event.getInt("id"),
                    event == null ? null : event.optString("name", null)));
        }
        return new UlcInstancesResponse(instances);
    }

    public Optional<Instance> forEvent(int eventId) {
        return instances.stream().filter(instance -> instance.eventId() != null && instance.eventId() == eventId)
                .findFirst();
    }

    public Optional<Instance> byId(int instanceId) {
        return instances.stream().filter(instance -> instance.id() == instanceId).findFirst();
    }
}
