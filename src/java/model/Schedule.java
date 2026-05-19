package model;

import java.sql.Date;
import java.sql.Time;

public class Schedule {
    private int scheduleId;
    private int assignmentId;
    private Date sessionDate;
    private Time startTime;
    private Time endTime;
    private String status;

    public Schedule() {
    }

    public Schedule(int scheduleId, int assignmentId, Date sessionDate, Time startTime, Time endTime, String status) {
        this.scheduleId = scheduleId;
        this.assignmentId = assignmentId;
        this.sessionDate = sessionDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public int getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(int scheduleId) {
        this.scheduleId = scheduleId;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int assignmentId) {
        this.assignmentId = assignmentId;
    }

    public Date getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(Date sessionDate) {
        this.sessionDate = sessionDate;
    }

    public Time getStartTime() {
        return startTime;
    }

    public void setStartTime(Time startTime) {
        this.startTime = startTime;
    }

    public Time getEndTime() {
        return endTime;
    }

    public void setEndTime(Time endTime) {
        this.endTime = endTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Schedule{" +
               "scheduleId=" + scheduleId +
               ", assignmentId=" + assignmentId +
               ", sessionDate=" + sessionDate +
               ", startTime=" + startTime +
               ", endTime=" + endTime +
               ", status='" + status + '\'' +
               '}';
    }
}