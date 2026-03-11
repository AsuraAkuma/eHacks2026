package ehacks._6.server.dto.Judge;

public class JudgeCreateRequest {
    private String name;
    private String email;

    public JudgeCreateRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
