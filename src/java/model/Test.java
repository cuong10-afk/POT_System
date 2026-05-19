package model;

public class Test {
    private int testId;
    private String testName;
    private Integer lessonId; // Thay int bằng Integer để hỗ trợ null
    private int duration;
    private String status;
    private String types;
    private int subjectId; 
 private int studentId;

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }
    
 
    public Test() {
    }

    
    public Test(int testId, String testName, Integer lessonId, int duration, String status, String types, int subjectId) {
        this.testId = testId;
        this.testName = testName;
        this.lessonId = lessonId;
        this.duration = duration;
        this.status = status;
        this.types = types;
        this.subjectId = subjectId;
    }

    public int getTestId() {
        return testId;
    }

    public void setTestId(int testId) {
        this.testId = testId;
    }

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public Integer getLessonId() {
        return lessonId;
    }

    public void setLessonId(Integer lessonId) {
        this.lessonId = lessonId;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTypes() {
        return types;
    }

    public void setTypes(String types) {
        this.types = types;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    @Override
    public String toString() {
        return "Test [testId=" + testId + ", testName=" + testName + ", lessonId=" + lessonId +
                ", duration=" + duration + ", status=" + status + ", types=" + types + ", subjectId=" + subjectId + "]";
    }
}