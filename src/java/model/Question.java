package model;

public class Question {

    private int questionId;
    private String questionContent;
    private int lessonId;
    private String status;
    private boolean isAiGenerated;
    private String answer; // Thêm cột answer
    private String correctAnswer; // Thêm cột correct_answer
    private Integer userID;
    private String level;
    private Lesson lesson;

    public Question() {
    }

    public boolean isIsAiGenerated() {
        return isAiGenerated;
    }

    public void setIsAiGenerated(boolean isAiGenerated) {
        this.isAiGenerated = isAiGenerated;
    }

    public Integer getUserID() {
        return userID;
    }

    public void setUserID(Integer userID) {
        this.userID = userID;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public Question(int questionId, String questionContent, int lessonId, String status, boolean isAiGenerated, String answer, String correctAnswer) {
        this.questionId = questionId;
        this.questionContent = questionContent;
        this.lessonId = lessonId;
        this.status = status;
        this.isAiGenerated = isAiGenerated;
        this.answer = answer;
        this.correctAnswer = correctAnswer;
    }

    public Question(int questionId, String questionContent, Integer lessonId, String status, boolean isAiGenerated, String answer, String correctAnswer, String level) {
        this.questionId = questionId;
        this.questionContent = questionContent;
        this.lessonId = lessonId;
        this.status = status;
        this.isAiGenerated = isAiGenerated;
        this.answer = answer;
        this.correctAnswer = correctAnswer;
        this.level = level;
    }

    public Question(int questionId, String questionContent, Integer lessonId, String status, boolean isAiGenerated, String answer, String correctAnswer, Integer userID, String level) {
        this.questionId = questionId;
        this.questionContent = questionContent;
        this.lessonId = lessonId;
        this.status = status;
        this.isAiGenerated = isAiGenerated;
        this.answer = answer;
        this.correctAnswer = correctAnswer;
        this.userID = userID;
        this.level = level;
    }

    // Getters and Setters
    public int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    public String getQuestionContent() {
        return questionContent;
    }

    public void setQuestionContent(String questionContent) {
        this.questionContent = questionContent;
    }

    public int getLessonId() {
        return lessonId;
    }

    public void setLessonId(int lessonId) {
        this.lessonId = lessonId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isAiGenerated() {
        return isAiGenerated;
    }

    public void setAiGenerated(boolean aiGenerated) {
        this.isAiGenerated = aiGenerated;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }
    
    public Lesson getLesson() { return lesson; }
    public void setLesson(Lesson lesson) { this.lesson = lesson; }

    @Override
    public String toString() {
        return "Question{"
                + "questionId=" + questionId
                + ", questionContent='" + questionContent + '\''
                + ", lessonId=" + lessonId
                + ", status='" + status + '\''
                + ", isAiGenerated=" + isAiGenerated
                + ", answer='" + answer + '\''
                + ", correctAnswer='" + correctAnswer + '\''
                + '}';
    }
}
