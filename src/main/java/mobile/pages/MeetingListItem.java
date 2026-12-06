package mobile.pages;

import java.util.List;

public record MeetingListItem(String meetingType, String status, String dateTime, List<String> details) {

    public String location() {
        return details.isEmpty() ? "" : details.get(details.size() - 1);
    }
}
