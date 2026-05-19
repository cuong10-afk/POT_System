package model;

public class TestQuestionResult {

    private int testResultId;
    private int attemptId;
    private int testQuestionId;
    private String answerText;
    private boolean isCorrect;
    private int numberQues;
    private int correct;
    private int numberWrong;
    private Question question;

    // Constructor mặc định
    public TestQuestionResult() {
    }

    // Constructor đầy đủ
    public TestQuestionResult(int testResultId, int attemptId, int testQuestionId,
            String answerText, boolean isCorrect, int numberQues,
            int correct, int numberWrong) {
        this.testResultId = testResultId;
        this.attemptId = attemptId;
        this.testQuestionId = testQuestionId;
        this.answerText = answerText;
        this.isCorrect = isCorrect;
        this.numberQues = numberQues;
        this.correct = correct;
        this.numberWrong = numberWrong;
    }

    // Getters và Setters
    public int getTestResultId() {
        return testResultId;
    }

    public void setTestResultId(int testResultId) {
        this.testResultId = testResultId;
    }

    public int getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(int attemptId) {
        this.attemptId = attemptId;
    }

    public int getTestQuestionId() {
        return testQuestionId;
    }

    public void setTestQuestionId(int testQuestionId) {
        this.testQuestionId = testQuestionId;
    }

    public String getAnswerText() {
        return answerText;
    }

    public void setAnswerText(String answerText) {
        this.answerText = answerText;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(boolean isCorrect) {
        this.isCorrect = isCorrect;
    }

    public int getNumberQues() {
        return numberQues;
    }

    public void setNumberQues(int numberQues) {
        this.numberQues = numberQues;
    }

    public int getCorrect() {
        return correct;
    }

    public void setCorrect(int correct) {
        this.correct = correct;
    }

    public int getNumberWrong() {
        return numberWrong;
    }

    public void setNumberWrong(int numberWrong) {
        this.numberWrong = numberWrong;
    }

    public Question getQuestion() { return question; }
    
    public void setQuestion(Question question) { this.question = question; }
}
