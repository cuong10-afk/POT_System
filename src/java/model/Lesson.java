package model;

import java.sql.Timestamp;

public class Lesson {

    private int lessonId;
    private String lessonName;
    private int chapterId;
    private String contentText;
    private String fileUrl;
    private String status;
    private Timestamp inactiveDate;
    private String imageUrl;

    // Default constructor
    public Lesson() {
    }

    // Constructor với đầy đủ tham số (đã bỏ deletedDate)
    public Lesson(int lessonId, String lessonName, int chapterId, String contentText,
            String fileUrl, String status, Timestamp inactiveDate , String imageUrl) {
        this.lessonId = lessonId;
        this.lessonName = lessonName;
        this.chapterId = chapterId;
        this.contentText = contentText;
        this.fileUrl = fileUrl;
        this.status = status;
        this.inactiveDate = inactiveDate;
        this.imageUrl = imageUrl;
    }

    // Getters và Setters (đã bỏ deletedDate)
    public int getLessonId() {
        return lessonId;
    }

    public void setLessonId(int lessonId) {
        this.lessonId = lessonId;
    }

    public String getLessonName() {
        return lessonName;
    }

    public void setLessonName(String lessonName) {
        this.lessonName = lessonName;
    }

    public int getChapterId() {
        return chapterId;
    }

    public void setChapterId(int chapterId) {
        this.chapterId = chapterId;
    }

    public String getContentText() {
        return contentText;
    }

    public void setContentText(String contentText) {
        this.contentText = contentText;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getInactiveDate() {
        return inactiveDate;
    }

    public void setInactiveDate(Timestamp inactiveDate) {
        this.inactiveDate = inactiveDate;
    }
 public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    @Override
    public String toString() {
        return "Lesson{"
                + "lessonId=" + lessonId
                + ", lessonName='" + lessonName + '\''
                + ", chapterId=" + chapterId
                + ", contentText='" + contentText + '\''
                + ", fileUrl='" + fileUrl + '\''
                + ", status='" + status + '\''
                + ", inactiveDate=" + inactiveDate + '\''
                + ", imageUrl=" + imageUrl
                + '}';
    }
}