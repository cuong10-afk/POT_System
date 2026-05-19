package model;

import java.sql.Timestamp;

public class Subject {

    private int subjectId;
    private String subjectName;
    private int gradeId;
    private String status;
    private Timestamp inactiveDate;
    private Timestamp deletedDate;
    private String image; // Thêm thuộc tính image

    public Subject(int subjectId, String subjectName, int gradeId, String status, Timestamp inactiveDate, Timestamp deletedDate, String image) {
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.gradeId = gradeId;
        this.status = status;
        this.inactiveDate = inactiveDate;
        this.deletedDate = deletedDate;
        this.image = image;
    }

    public Subject() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    // Getters and Setters
    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public int getGradeId() {
        return gradeId;
    }

    public void setGradeId(int gradeId) {
        this.gradeId = gradeId;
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

    public Timestamp getDeletedDate() {
        return deletedDate;
    }

    public void setDeletedDate(Timestamp deletedDate) {
        this.deletedDate = deletedDate;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }
}