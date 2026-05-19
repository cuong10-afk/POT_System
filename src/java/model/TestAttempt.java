package model;

import java.sql.Timestamp;
import java.util.List;

public class TestAttempt {

    private int attemptId;
    private int testId;
    private int userId;
    private Timestamp startTime;
    private Timestamp endTime;
    private String status;
    private double totalScore;
    private List<TestQuestionResult> testQuestionResults;
    private Test test;

    public TestAttempt() {
    }

    // Constructor đầy đủ
    public TestAttempt(int attemptId, int testId, int userId, Timestamp startTime,
            Timestamp endTime, String status, double totalScore) {
        this.attemptId = attemptId;
        this.testId = testId;
        this.userId = userId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.totalScore = totalScore;
    }

    // Getters và Setters
   public int getAttemptId() { return attemptId; }
    public void setAttemptId(int attemptId) { this.attemptId = attemptId; }
    public int getTestId() { return testId; }
    public void setTestId(int testId) { this.testId = testId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public Timestamp getStartTime() { return startTime; }
    public void setStartTime(Timestamp startTime) { this.startTime = startTime; }
    public Timestamp getEndTime() { return endTime; }
    public void setEndTime(Timestamp endTime) { this.endTime = endTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public double getTotalScore() { return totalScore; }
    public void setTotalScore(double totalScore) { this.totalScore = totalScore; }
    public List<TestQuestionResult> getTestQuestionResults() { return testQuestionResults; }
    public void setTestQuestionResults(List<TestQuestionResult> testQuestionResults) { this.testQuestionResults = testQuestionResults; }
    public Test getTest() { return test; }
    public void setTest(Test test) { this.test = test; }
}
