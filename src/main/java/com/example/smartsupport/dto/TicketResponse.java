package com.example.smartsupport.dto;

import com.example.smartsupport.model.SupportTicket;
import com.example.smartsupport.model.TicketStatus;

public class TicketResponse {

    private Long id;
    private String title;
    private String description;
    private String requesterName;
    private String technicianName;
    private String pauseReason;
    private TicketStatus status;
    private String statusLabel;
    private boolean deleted;
    private TicketStatus previousStatusBeforeDelete;
    private String previousStatusLabel;

    public TicketResponse(SupportTicket ticket) {
        this.id = ticket.getId();
        this.title = ticket.getTitle();
        this.description = ticket.getDescription();
        this.requesterName = ticket.getRequesterName();
        this.technicianName = ticket.getTechnicianName();
        this.pauseReason = ticket.getPauseReason();
        this.status = ticket.getStatus();
        this.statusLabel = translateStatus(ticket.getStatus());
        this.deleted = ticket.isDeleted();
        this.previousStatusBeforeDelete = ticket.getPreviousStatusBeforeDelete();
        this.previousStatusLabel = translateStatus(ticket.getPreviousStatusBeforeDelete());
    }

    private String translateStatus(TicketStatus status) {
        if (status == null) {
            return null;
        }
        switch (status) {
            case OPEN:
                return "Abierto";
            case ASSIGNED:
                return "Asignado";
            case IN_PROGRESS:
                return "En atención";
            case ON_HOLD:
                return "Pausado";
            case RESOLVED:
                return "Resuelto";
            case CLOSED:
                return "Cerrado";
            case CANCELLED:
                return "Cancelado";
            default:
                return status.name();
        }
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public String getTechnicianName() {
        return technicianName;
    }

    public String getPauseReason() {
        return pauseReason;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public String getStatusLabel() {
        return statusLabel;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public TicketStatus getPreviousStatusBeforeDelete() {
        return previousStatusBeforeDelete;
    }

    public String getPreviousStatusLabel() {
        return previousStatusLabel;
    }
}
