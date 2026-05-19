package model;

import java.sql.Date;

public class MentorAssignment {
    private int assignmentId;
    private int mentorId;
    private int menteeId;
    private int subjectId;
    private Date startDate;
    private Date endDate;
    private String status;

    public MentorAssignment() {
    }

    public MentorAssignment(int assignmentId, int mentorId, int menteeId, int subjectId, Date startDate, Date endDate, String status) {
        this.assignmentId = assignmentId;
        this.mentorId = mentorId;
        this.menteeId = menteeId;
        this.subjectId = subjectId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int assignmentId) {
        this.assignmentId = assignmentId;
    }

    public int getMentorId() {
        return mentorId;
    }

    public void setMentorId(int mentorId) {
        this.mentorId = mentorId;
    }

    public int getMenteeId() {
        return menteeId;
    }

    public void setMenteeId(int menteeId) {
        this.menteeId = menteeId;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "MentorAssignment{" +
               "assignmentId=" + assignmentId +
               ", mentorId=" + mentorId +
               ", menteeId=" + menteeId +
               ", subjectId=" + subjectId +
               ", startDate=" + startDate +
               ", endDate=" + endDate +
               ", status='" + status + '\'' +
               '}';
    }
}