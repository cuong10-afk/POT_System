package model;

public class TestQuestion {
    private int testQuestionId;
    private int testId;
    private int questionId;

    public TestQuestion() {
    }

    public TestQuestion(int testQuestionId, int testId, int questionId) {
        this.testQuestionId = testQuestionId;
        this.testId = testId;
        this.questionId = questionId;
    }

    public int getTestQuestionId() {
        return testQuestionId;
    }

    public void setTestQuestionId(int testQuestionId) {
        this.testQuestionId = testQuestionId;
    }

    public int getTestId() {
        return testId;
    }

    public void setTestId(int testId) {
        this.testId = testId;
    }

    public int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    @Override
    public String toString() {
        return "TestQuestion{" +
               "testQuestionId=" + testQuestionId +
               ", testId=" + testId +
               ", questionId=" + questionId +
               '}';
    }
}