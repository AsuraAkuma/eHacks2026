package ehacks._6.server.dto.Schedule;

import java.util.List;

import ehacks._6.server.entity.ScheduleEvent;

public class ScheduleGetAllResponse {
    private List<ScheduleEvent> events;

    public ScheduleGetAllResponse(List<ScheduleEvent> events) {
        this.events = events;
    }

    public List<ScheduleEvent> getEvents() {
        return events;
    }

    public void setEvents(List<ScheduleEvent> events) {
        this.events = events;
    }
}
