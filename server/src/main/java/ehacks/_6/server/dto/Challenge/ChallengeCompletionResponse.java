package ehacks._6.server.dto.Challenge;

import java.sql.Timestamp;

import ehacks._6.server.entity.Registration;

public class ChallengeCompletionResponse {
    private Long completionId;
    private Long challengeId;
    private String challengeName;
    private int points;
    private Timestamp completionTime;
    private String description;
    private Registration user;

    public ChallengeCompletionResponse(Long completionId, Long challengeId, String challengeName, int points,
            Timestamp completionTime, String description) {
        this.completionId = completionId;
        this.challengeId = challengeId;
        this.challengeName = challengeName;
        this.points = points;
        this.completionTime = completionTime;
        this.description = description;
    }

    public Long getCompletionId() {
        return completionId;
    }

    public Long getChallengeId() {
        return challengeId;
    }

    public String getChallengeName() {
        return challengeName;
    }

    public int getPoints() {
        return points;
    }

    public Timestamp getCompletionTime() {
        return completionTime;
    }

    public void setCompletionId(Long completionId) {
        this.completionId = completionId;
    }

    public void setChallengeId(Long challengeId) {
        this.challengeId = challengeId;
    }

    public void setChallengeName(String challengeName) {
        this.challengeName = challengeName;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public void setCompletionTime(Timestamp completionTime) {
        this.completionTime = completionTime;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Registration getUser() {
        return user;
    }

    public void setUser(Registration user) {
        this.user = user;
    }
}
