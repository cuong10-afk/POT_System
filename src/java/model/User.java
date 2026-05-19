package model;

import java.sql.Date;

public class User {
    private int userId;
    private String username;
    private String password;
    private String email;
    private String role;
    private Integer gradeId;
    private Integer parentId;
    private String fullName;
    private Date dob;
    private String phone;
    private String specialization;
    private String workTime;
    private String status;
    private String image;

    public User() {
    }

    public User(int userId, String username, String password, String email, String role, Integer gradeId, Integer parentId, String fullName, Date dob, String phone, String specialization, String workTime, String status, String image) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
        this.gradeId = gradeId;
        this.parentId = parentId;
        this.fullName = fullName;
        this.dob = dob;
        this.phone = phone;
        this.specialization = specialization;
        this.workTime = workTime;
        this.status = status;
        this.image = image;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Integer getGradeId() {
        return gradeId;
    }

    public void setGradeId(Integer gradeId) {
        this.gradeId = gradeId;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Date getDob() {
        return dob;
    }

    public void setDob(Date dob) {
        this.dob = dob;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getWorkTime() {
        return workTime;
    }

    public void setWorkTime(String workTime) {
        this.workTime = workTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    @Override
    public String toString() {
        return "User{" +
               "userId=" + userId +
               ", username='" + username + '\'' +
               ", email='" + email + '\'' +
               ", role='" + role + '\'' +
               ", gradeId=" + gradeId +
               ", parentId=" + parentId +
               ", fullName='" + fullName + '\'' +
               ", dob=" + dob +
               ", phone='" + phone + '\'' +
               ", specialization='" + specialization + '\'' +
               ", workTime='" + workTime + '\'' +
               ", status='" + status + '\'' +
               ", image='" + image + '\'' +
               '}';
    }
}