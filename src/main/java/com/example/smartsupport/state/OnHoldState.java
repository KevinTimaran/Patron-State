package com.example.smartsupport.state;

import com.example.smartsupport.model.SupportTicket;
import com.example.smartsupport.model.TicketStatus;

public class OnHoldState implements TicketState {

    @Override
    public TicketStatus getStatus() {
        return TicketStatus.ON_HOLD;
    }

    @Override
    public void assignTechnician(SupportTicket ticket, String technicianName) {
        throw new IllegalStateException("No se puede asignar técnico a un ticket pausado.");
    }

    @Override
    public void startProgress(SupportTicket ticket) {
        throw new IllegalStateException("No se puede iniciar un ticket pausado; primero debe reanudarse.");
    }

    @Override
    public void pause(SupportTicket ticket, String reason) {
        throw new IllegalStateException("El ticket ya está pausado.");
    }

    @Override
    public void resume(SupportTicket ticket) {
        ticket.setPauseReason(null);
        ticket.changeState(new InProgressState());
    }

    @Override
    public void resolve(SupportTicket ticket) {
        throw new IllegalStateException("No se puede resolver un ticket pausado; primero debe reanudarse.");
    }

    @Override
    public void close(SupportTicket ticket) {
        throw new IllegalStateException("No se puede cerrar un ticket pausado.");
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
