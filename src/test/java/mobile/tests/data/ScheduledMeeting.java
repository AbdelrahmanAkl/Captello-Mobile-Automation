package mobile.tests.data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record ScheduledMeeting(String attendees, String title, String agenda, String meetingType, String category,
                               String dateAndTime, String location) {

    private static final Pattern DATE_AND_TIME =
            Pattern.compile("^(\\w{3} \\d{1,2}, \\d{4}), (\\d{1,2}:\\d{2} [AP]M) - .*\\((.+)\\)$");

    public String cardStart(ZoneOffset deviceOffset) {
        Matcher m = DATE_AND_TIME.matcher(dateAndTime);
        if (!m.matches()) {
            throw new IllegalStateException("Unexpected scheduler date format: " + dateAndTime);
        }
        LocalDateTime start = LocalDateTime.parse(m.group(1) + " " + m.group(2),
                DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a", Locale.US));
        return start.atZone(ZoneId.of(m.group(3)))
                .withZoneSameInstant(deviceOffset)
                .format(DateTimeFormatter.ofPattern("EEE, MMM d, h:mm", Locale.US));
    }

    public LocalDate date() {
        Matcher m = DATE_AND_TIME.matcher(dateAndTime);
        if (!m.matches()) {
            throw new IllegalStateException("Unexpected scheduler date format: " + dateAndTime);
        }
        return LocalDate.parse(m.group(1), DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US));
    }

    public String locationName() {
        int separator = location.indexOf(" - ");
        return separator < 0 ? location : location.substring(separator + 3);
    }
}
