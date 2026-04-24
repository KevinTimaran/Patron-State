package com.example.smartsupport.model;

import com.example.smartsupport.state.OpenState;
import com.example.smartsupport.state.TicketState;

public class SupportTicket {

    private Long id;
    private String title;
    private String description;
    private String requesterName;
    private String technicianName;
    private String pauseReason;
    private TicketStatus status;
    private TicketState state;
    private boolean deleted;
    private TicketStatus previousStatusBeforeDelete;

    public SupportTicket(Long id, String title, String description, String requesterName) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.requesterName = requesterName;
        changeState(new OpenState());
    }

    // State Pattern: the context delegates behavior to the current state object.
    public void assignTechnician(String technicianName) {
        state.assignTechnician(this, technicianName);
    }

    public void startProgress() {
        state.startProgress(this);
    }

    public void pause(String reason) {
        state.pause(this, reason);
    }

    public void resume() {
        state.resume(this);
    }

    public void resolve() {
        state.resolve(this);
    }

    public void close() {
        state.close(this);
    }

    public void reopen() {
        state.reopen(this);
    }

    public void cancel() {
        state.cancel(this);
    }

    public void changeState(TicketState state) {
        this.state = state;
        this.status = state.getStatus();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public void setRequesterName(String requesterName) {
        this.requesterName = requesterName;
    }

    public String getTechnicianName() {
        return technicianName;
    }

    public void setTechnicianName(String technicianName) {
        this.technicianName = technicianName;
    }

    public String getPauseReason() {
        return pauseReason;
    }

    public void setPauseReason(String pauseReason) {
        this.pauseReason = pauseReason;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public TicketState getState() {
        return state;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public TicketStatus getPreviousStatusBeforeDelete() {
        return previousStatusBeforeDelete;
    }

    public void setPreviousStatusBeforeDelete(TicketStatus previousStatusBeforeDelete) {
        this.previousStatusBeforeDelete = previousStatusBeforeDelete;
    }

    public void moveToTrash() {
        this.previousStatusBeforeDelete = status;
        this.deleted = true;
    }

    public void restoreFromTrash() {
        this.deleted = false;
        this.previousStatusBeforeDelete = null;
    }
}
