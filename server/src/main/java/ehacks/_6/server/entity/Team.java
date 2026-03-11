package ehacks._6.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "teams")
public class Team {
    @Column(name = "id", nullable = false)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    @Column(name = "invite_code", nullable = false, length = 50, unique = true)
    private String inviteCode;
    @Column(name = "total_points", nullable = false)
    private Integer totalPoints = 0;
    @Column(name = "github_repo", length = 255)
    private String githubRepo;
    @Column(name = "devpost_link", length = 255)
    private String devpostLink;
    @Column(name = "looking_for", nullable = false)
    private String lookingFor;
    @Column(name = "request_status", nullable = false)
    private String requestStatus;
    @Column(name = "installation_id")
    private Integer installationId;
    @Column(name = "project_category", length = 50)
    private String projectCategory;
    @Column(name = "rank")
    private Integer rank;

    public Team() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }

    public Integer getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
    }

    public String getGithubRepo() {
        return githubRepo;
    }

    public void setGithubRepo(String githubRepo) {
        this.githubRepo = githubRepo;
    }

    public String getDevpostLink() {
        return devpostLink;
    }

    public void setDevpostLink(String devpostLink) {
        this.devpostLink = devpostLink;
    }

    public void addPoints(Integer points) {
        this.totalPoints += points;
    }

    public void removePoints(Integer points) {
        this.totalPoints -= points;
    }

    public void resetPoints() {
        this.totalPoints = 0;
    }

    public void generateInviteCode() {
        this.inviteCode = java.util.UUID.randomUUID().toString();
    }

    public String getLookingFor() {
        return lookingFor;
    }

    public void setLookingFor(String lookingFor) {
        this.lookingFor = lookingFor;
    }

    public String getRequestStatus() {
        return requestStatus;
    }

    public void setRequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }

    public Integer getRank() {
        return rank;
    }

    public void setRank(Integer rank) {
        this.rank = rank;
    }

    public Integer getInstallationId() {
        return installationId;
    }

    public void setInstallationId(Integer installationId) {
        this.installationId = installationId;
    }

    public String getProjectCategory() {
        return projectCategory;
    }

    public void setProjectCategory(String projectCategory) {
        this.projectCategory = projectCategory;
    }
}