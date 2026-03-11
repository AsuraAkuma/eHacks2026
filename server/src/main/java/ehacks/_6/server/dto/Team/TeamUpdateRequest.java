package ehacks._6.server.dto.Team;

public class TeamUpdateRequest {
    private Long id;
    private String name;
    private String githubRepo;
    private String devpostLink;
    private String lookingFor;
    private String requestStatus;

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
}
