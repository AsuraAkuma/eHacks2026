package ehacks._6.server.dto.Notification;

public class SiteNotificationResponse {
    private Long id;
    private String title;
    private String message;
    private String severity;
    private Integer displayOrder;

    public SiteNotificationResponse() {
    }

    public SiteNotificationResponse(Long id, String title, String message, String severity, Integer displayOrder) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.severity = severity;
        this.displayOrder = displayOrder;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}