package api.response;

import io.restassured.response.Response;
import org.json.JSONObject;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public record InstanceBasicInfoResponse(ZoneId timeZone, long startTimestamp) {

    public static InstanceBasicInfoResponse from(Response response) {
        JSONObject body = ResponseReader.asObject(response, "GET /instances/{id}/basic-info");
        return new InstanceBasicInfoResponse(
                ZoneId.of(body.getJSONObject("timezone").getString("standardName")),
                body.getLong("startTimestamp"));
    }

    public ZonedDateTime start() {
        return ZonedDateTime.ofInstant(Instant.ofEpochSecond(startTimestamp), timeZone);
    }
}
