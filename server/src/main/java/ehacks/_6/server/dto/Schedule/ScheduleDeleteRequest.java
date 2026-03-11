package ehacks._6.server.dto.Schedule;

public class ScheduleDeleteRequest {
    private Long eventId;

    public ScheduleDeleteRequest(Long eventId) {
        this.eventId = eventId;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }
}
