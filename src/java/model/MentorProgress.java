package model;

import java.sql.Timestamp;

public class MentorProgress {
    private int progressId;
    private int assignmentId;
    private String progressNote;
    private Timestamp updateDate;

    public MentorProgress() {
    }

    public MentorProgress(int progressId, int assignmentId, String progressNote, Timestamp updateDate) {
        this.progressId = progressId;
        this.assignmentId = assignmentId;
        this.progressNote = progressNote;
        this.updateDate = updateDate;
    }

    public int getProgressId() {
        return progressId;
    }

    public void setProgressId(int progressId) {
        this.progressId = progressId;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getProgressNote() {
        return progressNote;
    }

    public void setProgressNote(String progressNote) {
        this.progressNote = progressNote;
    }

    public Timestamp getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(Timestamp updateDate) {
        this.updateDate = updateDate;
    }

    @Override
    public String toString() {
        return "MentorProgress{" +
               "progressId=" + progressId +
               ", assignmentId=" + assignmentId +
               ", progressNote='" + progressNote + '\'' +
               ", updateDate=" + updateDate +
               '}';
    }
}