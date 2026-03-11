package ehacks._6.server.entity;

import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "challenge_completions", uniqueConstraints = {
        @UniqueConstraint(name = "uk_challenge_completions_user_challenge", columnNames = { "user_id", "challenge_id" })
})
public class ChallengeCompletion {
    @Column(name = "id", nullable = false)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private Registration user;
    @ManyToOne
    @JoinColumn(name = "challenge_id", nullable = false)
    private Challenge challenge;
    @Column(name = "completion_time", nullable = false)
    private Timestamp completionTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Registration getUser() {
        return user;
    }

    public void setUser(Registration user) {
        this.user = user;
    }

    public Long getUserId() {
        return user != null ? user.getId() : null;
    }

    public void setUserId(Long userId) {
        // This is a convenience method; the user entity should be set directly
        if (userId != null && user == null) {
            user = new Registration();
            user.setId(userId);
        }
    }

    public Long getChallengeId() {
        return challenge != null ? challenge.getId() : null;
    }

    public void setChallengeId(Long challengeId) {
        // This is a convenience method; the challenge entity should be set directly
        if (challengeId != null && challenge == null) {
            challenge = new Challenge();
            challenge.setId(challengeId);
        }
    }

    public Timestamp getCompletionTime() {
        return completionTime;
    }

    public void setCompletionTime(Timestamp completionTime) {
        this.completionTime = completionTime;
    }
}
