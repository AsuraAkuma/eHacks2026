package ehacks._6.server.dto.Judge;

import java.util.Map;

public class JudgeSubmissionUpsertRequest {
    private Long teamId;
    private Map<String, Integer> answers;
    private String comments;

    public JudgeSubmissionUpsertRequest() {
    }

    public Long getTeamId() {
        return teamId;
    }

    public void setTeamId(Long teamId) {
        this.teamId = teamId;
    }

    public Map<String, Integer> getAnswers() {
        return answers;
    }

    public void setAnswers(Map<String, Integer> answers) {
        this.answers = answers;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }
}
