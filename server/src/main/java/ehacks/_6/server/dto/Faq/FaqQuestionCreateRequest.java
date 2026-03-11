package ehacks._6.server.dto.Faq;

public class FaqQuestionCreateRequest {
    private String questionText;
    private String answerText;

    public FaqQuestionCreateRequest(String questionText, String answerText) {
        this.questionText = questionText;
        this.answerText = answerText;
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
