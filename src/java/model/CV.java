package model;

import java.sql.Date;

public class CV {
    private int cvId;
    private int userId;
    private String filePath;
    private Date uploadDate;
    private String status;

    public CV() {
    }

    public CV(int cvId, int userId, String filePath, Date uploadDate, String status) {
        this.cvId = cvId;
        this.userId = userId;
        this.filePath = filePath;
        this.uploadDate = uploadDate;
        this.status = status;
    }

    public int getCvId() {
        return cvId;
    }

    public void setCvId(int cvId) {
        this.cvId = cvId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public Date getUploadDate() {
        return uploadDate;
    }

    public void setUploadDate(Date uploadDate) {
        this.uploadDate = uploadDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "CV{" +
               "cvId=" + cvId +
               ", userId=" + userId +
               ", filePath='" + filePath + '\'' +
               ", uploadDate=" + uploadDate +
               ", status='" + status + '\'' +
               '}';
    }
}