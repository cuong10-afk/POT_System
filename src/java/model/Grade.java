package model;

import java.sql.Timestamp;

public class Grade {

    private int gradeId;
    private String gradeName;
    private String status;
    private Timestamp inactiveDate;
    private Timestamp deletedDate;
    private String imageUrl;

    public Grade(int gradeId, String gradeName, String status, Timestamp inactiveDate, Timestamp deletedDate, String imageUrl) {
        this.gradeId = gradeId;
        this.gradeName = gradeName;
        this.status = status;
        this.inactiveDate = inactiveDate;
        this.deletedDate = deletedDate;
        this.imageUrl = imageUrl;
    }

    public Grade() {
    }

    public void setGradeId(int gradeId) {
        this.gradeId = gradeId;
    }

    // Getters and Setters
    public int getGradeId() {
        return gradeId;
    }

    public String getGradeName() {
        return gradeName;
    }

    public String getStatus() {
        return status;
    }

    public Timestamp getInactiveDate() {
        return inactiveDate;
    }

    public Timestamp getDeletedDate() {
        return deletedDate;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setGradeName(String gradeName) {
        this.gradeName = gradeName;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setInactiveDate(Timestamp inactiveDate) {
        this.inactiveDate = inactiveDate;
    }

    public void setDeletedDate(Timestamp deletedDate) {
        this.deletedDate = deletedDate;
    }
     public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
