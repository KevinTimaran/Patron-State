package com.example.smartsupport.state;

import com.example.smartsupport.model.SupportTicket;
import com.example.smartsupport.model.TicketStatus;

public class InProgressState implements TicketState {

    @Override
    public TicketStatus getStatus() {
        return TicketStatus.IN_PROGRESS;
    }

    @Override
    public void assignTechnician(SupportTicket ticket, String technicianName) {
        throw new IllegalStateException("No se puede reasignar un ticket que ya está en atención.");
    }

    @Override
    public void startProgress(SupportTicket ticket) {
        throw new IllegalStateException("El ticket ya está en atención.");
    }

    @Override
    public void pause(SupportTicket ticket, String reason) {
        ticket.setPauseReason(reason);
        ticket.changeState(new OnHoldState());
    }

    @Override
    public void resume(SupportTicket ticket) {
        throw new IllegalStateException("No se puede reanudar un ticket que no está pausado.");
    }

    @Override
    public void resolve(SupportTicket ticket) {
        ticket.setPauseReason(null);
        ticket.changeState(new ResolvedState());
    }

    @Override
    public void close(SupportTicket ticket) {
        throw new IllegalStateException("No se puede cerrar un ticket que todavía está en atención.");
    }

    @Override
    public void reopen(SupportTicket ticket) {
        throw new IllegalStateException("No se puede reabrir un ticket que no está resuelto.");
    }

    @Override
    public void cancel(SupportTicket ticket) {
        ticket.changeState(new CancelledState());
    }
}
