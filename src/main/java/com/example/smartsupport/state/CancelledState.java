package com.example.smartsupport.state;

import com.example.smartsupport.model.SupportTicket;
import com.example.smartsupport.model.TicketStatus;

public class CancelledState implements TicketState {

    @Override
    public TicketStatus getStatus() {
        return TicketStatus.CANCELLED;
    }

    @Override
    public void assignTechnician(SupportTicket ticket, String technicianName) {
        throw cancelledTicketException();
    }

    @Override
    public void startProgress(SupportTicket ticket) {
        throw cancelledTicketException();
    }

    @Override
    public void pause(SupportTicket ticket, String reason) {
        throw cancelledTicketException();
    }

    @Override
    public void resume(SupportTicket ticket) {
        throw cancelledTicketException();
    }

    @Override
    public void resolve(SupportTicket ticket) {
        throw cancelledTicketException();
    }

    @Override
    public void close(SupportTicket ticket) {
        throw cancelledTicketException();
    }

    @Override
    public void reopen(SupportTicket ticket) {
        throw cancelledTicketException();
    }

    @Override
    public void cancel(SupportTicket ticket) {
        throw cancelledTicketException();
    }

    private IllegalStateException cancelledTicketException() {
        return new IllegalStateException("No se puede modificar un ticket cancelado.");
    }
}
