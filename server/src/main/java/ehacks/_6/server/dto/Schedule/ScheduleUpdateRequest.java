package ehacks._6.server.dto.Schedule;

public class ScheduleUpdateRequest {
    private Long eventId;
    private String eventName;
    private Long eventStartTime;

    public ScheduleUpdateRequest(Long eventId, String eventName, Long eventStartTime) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.eventStartTime = eventStartTime;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public Long getEventStartTime() {
        return eventStartTime;
    }

    public void setEventStartTime(Long eventStartTime) {
        this.eventStartTime = eventStartTime;
    }

}
