package ehacks._6.server.dto.Team;

import java.util.List;

public class TeamGetAllResponse {
    private Long id;
    private String name;
    private String inviteCode;
    private Integer totalPoints = 0;
    private String githubRepo;
    private String devpostLink;
    private String lookingFor;
    private String requestStatus;
    private String projectCategory;
    private Integer rank;
    private List<TeamMemberResponse> members;

    public TeamGetAllResponse(Long id, String name, String inviteCode, Integer totalPoints, String githubRepo,
            String devpostLink, String lookingFor, String requestStatus, String projectCategory, Integer rank,
            List<TeamMemberResponse> members) {
        this.id = id;
        this.name = name;
        this.inviteCode = inviteCode;
        this.totalPoints = totalPoints;
        this.githubRepo = githubRepo;
        this.devpostLink = devpostLink;
        this.lookingFor = lookingFor;
        this.requestStatus = requestStatus;
        this.projectCategory = projectCategory;
        this.rank = rank;
        this.members = members;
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

    public String getProjectCategory() {
        return projectCategory;
    }

    public void setProjectCategory(String projectCategory) {
        this.projectCategory = projectCategory;
    }

    public Integer getRank() {
        return rank;
    }

    public void setRank(Integer rank) {
        this.rank = rank;
    }

    public List<TeamMemberResponse> getMembers() {
        return members;
    }

    public void setMembers(List<TeamMemberResponse> members) {
        this.members = members;
    }
}
