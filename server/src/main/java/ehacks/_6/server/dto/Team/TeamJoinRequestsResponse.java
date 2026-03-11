package ehacks._6.server.dto.Team;

import java.sql.Timestamp;

public class TeamJoinRequestsResponse {
    private Long id;
    private Long userId;
    private Long teamId;
    private Timestamp expiryTimestamp;
    private String status; // "PENDING", "ACCEPTED", "REJECTED"
    private String firstName;
    private String lastName;
    private String profilePictureUrl;

    public TeamJoinRequestsResponse(Long id, Long userId, Long teamId, Timestamp expiryTimestamp, String status,
            String firstName, String lastName, String profilePictureUrl) {
        this.id = id;
        this.userId = userId;
        this.teamId = teamId;
        this.expiryTimestamp = expiryTimestamp;
        this.status = status;
        this.firstName = firstName;
        this.lastName = lastName;
        this.profilePictureUrl = profilePictureUrl;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getTeamId() {
        return teamId;
    }

    public void setTeamId(Long teamId) {
        this.teamId = teamId;
    }

    public Timestamp getExpiryTimestamp() {
        return expiryTimestamp;
    }

    public void setExpiryTimestamp(Timestamp expiryTimestamp) {
        this.expiryTimestamp = expiryTimestamp;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }
}