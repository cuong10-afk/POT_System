package model;

import java.sql.Date;

public class Transaction {

    private int transactionId;
    private int userId;
    private int packageId;
    private int studentPackageId;
    private int menteeCount;
    private double amount;
    private Date transactionDate;
    private String status;
    private Package pkg; // Thêm thuộc tính pkg

    // Constructor
    public Transaction() {
    }

    public Transaction(int transactionId, int userId, int packageId, int studentPackageId, int menteeCount, double amount, Date transactionDate, String status) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.packageId = packageId;
        this.studentPackageId = studentPackageId;
        this.menteeCount = menteeCount;
        this.amount = amount;
        this.transactionDate = transactionDate;
        this.status = status;
    }

    // Getters and Setters
    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getPackageId() {
        return packageId;
    }

    public void setPackageId(int packageId) {
        this.packageId = packageId;
    }

    public int getStudentPackageId() {
        return studentPackageId;
    }

    public void setStudentPackageId(int studentPackageId) {
        this.studentPackageId = studentPackageId;
    }

    public int getMenteeCount() {
        return menteeCount;
    }

    public void setMenteeCount(int menteeCount) {
        this.menteeCount = menteeCount;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Date getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(Date transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Package getPackage() {
        return pkg;
    }

    public void setPackage(Package pkg) {
        this.pkg = pkg;
    }
}
