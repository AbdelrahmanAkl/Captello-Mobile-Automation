package api.response;

import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public record RoomsResponse(List<Room> rooms) {

    public record Room(int id, String name) {
    }

    public static RoomsResponse from(Response response) {
        JSONArray items = ResponseReader.asList(response, "GET /calendar/rooms");
        List<Room> rooms = new ArrayList<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            rooms.add(new Room(item.optInt("id"), item.optString("name")));
        }
        return new RoomsResponse(rooms);
    }
}
