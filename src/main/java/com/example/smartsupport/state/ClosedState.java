package com.example.smartsupport.state;

import com.example.smartsupport.model.SupportTicket;
import com.example.smartsupport.model.TicketStatus;

public class ClosedState implements TicketState {

    @Override
    public TicketStatus getStatus() {
        return TicketStatus.CLOSED;
    }

    @Override
    public void assignTechnician(SupportTicket ticket, String technicianName) {
        throw closedTicketException();
    }

    @Override
    public void startProgress(SupportTicket ticket) {
        throw closedTicketException();
    }

    @Override
    public void pause(SupportTicket ticket, String reason) {
        throw closedTicketException();
    }

    @Override
    public void resume(SupportTicket ticket) {
        throw closedTicketException();
    }

    @Override
    public void resolve(SupportTicket ticket) {
        throw closedTicketException();
    }

    @Override
    public void close(SupportTicket ticket) {
        throw closedTicketException();
    }

    @Override
    public void reopen(SupportTicket ticket) {
        throw closedTicketException();
    }

    @Override
    public void cancel(SupportTicket ticket) {
        throw closedTicketException();
    }

    private IllegalStateException closedTicketException() {
        return new IllegalStateException("No se puede modificar un ticket cerrado.");
    }
}
