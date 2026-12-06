package api.response;

import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public record BlockedAvailabilitiesResponse(List<BlockedInterval> intervals) {

    public record BlockedInterval(long startTimestamp, long endTimestamp) {

        public boolean overlaps(long start, long end) {
            return start < endTimestamp && startTimestamp < end;
        }
    }

    public static BlockedAvailabilitiesResponse from(Response response) {
        JSONArray items = ResponseReader.asList(response, "GET blocked-availabilities");
        List<BlockedInterval> intervals = new ArrayList<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            intervals.add(new BlockedInterval(item.getLong("startTimestamp"), item.getLong("endTimestamp")));
        }
        return new BlockedAvailabilitiesResponse(intervals);
    }
}
