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

    public TicketResponse(SupportTicket ticket) {
        this.id = ticket.getId();
        this.title = ticket.getTitle();
        this.description = ticket.getDescription();
        this.requesterName = ticket.getRequesterName();
        this.technicianName = ticket.getTechnicianName();
        this.pauseReason = ticket.getPauseReason();
        this.status = ticket.getStatus();
        this.statusLabel = translateStatus(ticket.getStatus());
    }

    private String translateStatus(TicketStatus status) {
        return switch (status) {
            case OPEN -> "Abierto";
            case ASSIGNED -> "Asignado";
            case IN_PROGRESS -> "En atención";
            case ON_HOLD -> "Pausado";
            case RESOLVED -> "Resuelto";
            case CLOSED -> "Cerrado";
            case CANCELLED -> "Cancelado";
        };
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
}
