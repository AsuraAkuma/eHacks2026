package ehacks._6.server.entity;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "team_members")
public class TeamMember {
    @Column(name = "user_id", nullable = false)
    @Id
    private Long userId;
    @OneToOne(optional = false, cascade = { CascadeType.MERGE, CascadeType.REFRESH })
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id", insertable = false, updatable = false, referencedColumnName = "id", nullable = false, unique = true, foreignKey = @ForeignKey(name = "FK_TeamMember_Registration"))
    private Registration user;
    @ManyToOne(cascade = { CascadeType.MERGE, CascadeType.REFRESH })
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "team_id", nullable = true, foreignKey = @ForeignKey(name = "FK_TeamMember_Team"), referencedColumnName = "id")
    private Team team;
    @Column(name = "is_captain", nullable = false, columnDefinition = "BIT(1) DEFAULT 0")
    private Boolean isCaptain = false;
    @Column(name = "is_vice_captain", nullable = false, columnDefinition = "BIT(1) DEFAULT 0")
    private Boolean isViceCaptain = false;
    @Column(name = "points", nullable = false)
    private Integer points = 0;
    @Column(name = "role", length = 100)
    private String role;

    public TeamMember() {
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Registration getUser() {
        return user;
    }

    public void setUser(Registration user) {
        this.user = user;
    }

    public Boolean getIsViceCaptain() {
        return isViceCaptain;
    }

    public void setIsViceCaptain(Boolean isViceCaptain) {
        this.isViceCaptain = isViceCaptain;
    }
}
