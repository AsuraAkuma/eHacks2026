package ehacks._6.server.dto.Team;

import ehacks._6.server.entity.Team;

public class TeamMemberResponse {
    private Long userId;
    private Team team;
    private Boolean isCaptain = false;
    private Boolean isViceCaptain = false;
    private Integer points = 0;
    private String firstName;
    private String lastName;
    private String profilePictureUrl;
    private String role;
    private String altColorForeground;
    private String altColorBackground;
    private String altProfilePictureUrl;
    private String altName;
    private Boolean privacyPublicName;
    private Boolean privacyPublicProfilePicture;
    private Boolean checkedIn;

    public TeamMemberResponse(Long userId, Team team, Boolean isCaptain, Boolean isViceCaptain, Integer points,
            String firstName,
            String lastName, String profilePictureUrl, String role, String altColorForeground,
            String altColorBackground, String altProfilePictureUrl, String altName, Boolean privacyPublicName,
            Boolean privacyPublicProfilePicture, Boolean checkedIn) {
        this.userId = userId;
        this.team = team;
        this.isCaptain = isCaptain;
        this.isViceCaptain = isViceCaptain;
        this.points = points;
        this.firstName = firstName;
        this.lastName = lastName;
        this.profilePictureUrl = profilePictureUrl;
        this.role = role;
        this.altColorForeground = altColorForeground;
        this.altColorBackground = altColorBackground;
        this.altProfilePictureUrl = altProfilePictureUrl;
        this.altName = altName;
        this.privacyPublicName = privacyPublicName;
        this.privacyPublicProfilePicture = privacyPublicProfilePicture;
        this.checkedIn = checkedIn;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public Boolean getIsCaptain() {
        return isCaptain;
    }

    public void setIsCaptain(Boolean isCaptain) {
        this.isCaptain = isCaptain;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Boolean getIsViceCaptain() {
        return isViceCaptain;
    }

    public void setIsViceCaptain(Boolean isViceCaptain) {
        this.isViceCaptain = isViceCaptain;
    }

    public String getAltColorForeground() {
        return altColorForeground;
    }

    public void setAltColorForeground(String altColorForeground) {
        this.altColorForeground = altColorForeground;
    }

    public String getAltColorBackground() {
        return altColorBackground;
    }

    public void setAltColorBackground(String altColorBackground) {
        this.altColorBackground = altColorBackground;
    }

    public String getAltProfilePictureUrl() {
        return altProfilePictureUrl;
    }

    public void setAltProfilePictureUrl(String altProfilePictureUrl) {
        this.altProfilePictureUrl = altProfilePictureUrl;
    }

    public String getAltName() {
        return altName;
    }

    public void setAltName(String altName) {
        this.altName = altName;
    }

    public Boolean getPrivacyPublicName() {
        return privacyPublicName;
    }

    public void setPrivacyPublicName(Boolean privacyPublicName) {
        this.privacyPublicName = privacyPublicName;
    }

    public Boolean getPrivacyPublicProfilePicture() {
        return privacyPublicProfilePicture;
    }

    public void setPrivacyPublicProfilePicture(Boolean privacyPublicProfilePicture) {
        this.privacyPublicProfilePicture = privacyPublicProfilePicture;
    }

    public Boolean getCheckedIn() {
        return checkedIn;
    }

    public void setCheckedIn(Boolean checkedIn) {
        this.checkedIn = checkedIn;
    }
}
