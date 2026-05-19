package model;

public class Chapter {

    private int chapterId;
    private String chapterName;
    private int subjectId;
    private String status;
    private java.sql.Timestamp inactiveDate;
    private java.sql.Timestamp deletedDate;

    public Chapter(int chapterId, String chapterName, int subjectId, String status, java.sql.Timestamp inactiveDate, java.sql.Timestamp deletedDate) {
        this.chapterId = chapterId;
        this.chapterName = chapterName;
        this.subjectId = subjectId;
        this.status = status;
        this.inactiveDate = inactiveDate;
        this.deletedDate = deletedDate;
    }

    // Getters and Setters
    public int getChapterId() {
        return chapterId;
    }

    public String getChapterName() {
        return chapterName;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public String getStatus() {
        return status;
    }

    public java.sql.Timestamp getInactiveDate() {
        return inactiveDate;
    }

    public java.sql.Timestamp getDeletedDate() {
        return deletedDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setChapterId(int chapterId) {
        this.chapterId = chapterId;
    }

    public void setChapterName(String chapterName) {
        this.chapterName = chapterName;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public void setInactiveDate(java.sql.Timestamp inactiveDate) {
        this.inactiveDate = inactiveDate;
    }

    public void setDeletedDate(java.sql.Timestamp deletedDate) {
        this.deletedDate = deletedDate;
    }
}
