package api.response;

import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record MeetingTypeApprovalsResponse(List<MeetingTypeApprovals> meetingTypes) {

    public record MeetingTypeApprovals(String name, List<Approval> approvals) {

        public Optional<String> internalApprovalType() {
            return approvals.stream().filter(approval -> "internal".equals(approval.flowType()))
                    .map(Approval::approvalType).findFirst();
        }

        public String expectedStatusForInternalMeeting() {
            String approvalType = internalApprovalType().orElseThrow(() -> new IllegalStateException(
                    "Meeting type '" + name + "' has no internal-flow approval workflow"));
            return switch (approvalType) {
                case "instant" -> "Scheduled";
                case "managed" -> "Pending";
                default -> throw new IllegalStateException("Unknown approval type '" + approvalType
                        + "' for meeting type '" + name + "'");
            };
        }

        public boolean isScheduledWithoutApproval() {
            return "Scheduled".equals(expectedStatusForInternalMeeting());
        }
    }

    public record Approval(String flowType, String approvalType) {
    }

    public static MeetingTypeApprovalsResponse from(Response response) {
        JSONArray items = ResponseReader.asList(response, "GET /instances/{id}/meeting-types");
        List<MeetingTypeApprovals> meetingTypes = new ArrayList<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            List<Approval> approvals = new ArrayList<>();
            JSONArray approvalItems = item.optJSONArray("approvals");
            for (int j = 0; approvalItems != null && j < approvalItems.length(); j++) {
                JSONObject approval = approvalItems.getJSONObject(j);
                approvals.add(new Approval(approval.optString("flowType"), approval.optString("approvalType")));
            }
            meetingTypes.add(new MeetingTypeApprovals(item.getJSONObject("meetingType").getString("name"), approvals));
        }
        return new MeetingTypeApprovalsResponse(meetingTypes);
    }

    public MeetingTypeApprovals byName(String name) {
        return meetingTypes.stream().filter(type -> ResponseReader.sameName(type.name(), name)).findFirst()
                .orElseThrow(() -> new IllegalStateException("No meeting type named '" + name + "' found"));
    }
}
