package com.example.smartsupport.dto;

public class ActionResponse {

    private String message;
    private TicketResponse ticket;

    public ActionResponse(String message) {
        this.message = message;
    }

    public ActionResponse(String message, TicketResponse ticket) {
        this.message = message;
        this.ticket = ticket;
    }

    public String getMessage() {
        return message;
    }

    public TicketResponse getTicket() {
        return ticket;
    }
}
