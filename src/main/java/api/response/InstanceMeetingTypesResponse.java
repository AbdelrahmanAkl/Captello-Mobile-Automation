package api.response;

import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record InstanceMeetingTypesResponse(List<InstanceMeetingType> meetingTypes) {

    public record InstanceMeetingType(int id, String name, Integer minDuration, List<Integer> customDurations) {

        public int shortestDurationMinutes() {
            if (minDuration != null) {
                return minDuration;
            }
            if (!customDurations.isEmpty()) {
                return Collections.min(customDurations);
            }
            throw new IllegalStateException("Meeting type '" + name + "' has neither minDuration nor customDurations");
        }
    }

    public static InstanceMeetingTypesResponse from(Response response) {
        JSONArray items = ResponseReader.asList(response, "GET /calendar/instance-meeting-types");
        List<InstanceMeetingType> meetingTypes = new ArrayList<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            List<Integer> customDurations = new ArrayList<>();
            JSONArray custom = item.optJSONArray("customDurations");
            for (int j = 0; custom != null && j < custom.length(); j++) {
                customDurations.add(custom.getJSONObject(j).getInt("duration"));
            }
            meetingTypes.add(new InstanceMeetingType(
                    item.getInt("id"),
                    item.getJSONObject("meetingType").getString("name"),
                    item.has("minDuration") && !item.isNull("minDuration") ? item.getInt("minDuration") : null,
                    customDurations));
        }
        return new InstanceMeetingTypesResponse(meetingTypes);
    }

    public List<String> names() {
        return meetingTypes.stream().map(InstanceMeetingType::name).toList();
    }

    public InstanceMeetingType byName(String name) {
        return meetingTypes.stream().filter(type -> ResponseReader.sameName(type.name(), name)).findFirst()
                .orElseThrow(() -> new IllegalStateException("No meeting type named '" + name + "' found"));
    }
}
