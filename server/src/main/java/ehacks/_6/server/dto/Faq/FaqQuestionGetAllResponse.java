package ehacks._6.server.dto.Faq;

public class FaqQuestionGetAllResponse {
    private Long questionId;
    private String questionText;
    private String answerText;

    FaqQuestionGetAllResponse(Long questionId, String questionText, String answerText) {
        this.questionId = questionId;
        this.questionText = questionText;
        this.answerText = answerText;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getAnswerText() {
        return answerText;
    }

    public void setAnswerText(String answerText) {
        this.answerText = answerText;
    }
}
