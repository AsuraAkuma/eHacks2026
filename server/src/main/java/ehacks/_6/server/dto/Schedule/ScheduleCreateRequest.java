package ehacks._6.server.dto.Schedule;

public class ScheduleCreateRequest {
    private String eventName;
    private Long eventStartTime;

    public ScheduleCreateRequest(String eventName, Long eventStartTime) {
        this.eventName = eventName;
        this.eventStartTime = eventStartTime;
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
