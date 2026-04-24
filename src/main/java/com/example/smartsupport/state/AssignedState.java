package com.example.smartsupport.state;

import com.example.smartsupport.model.SupportTicket;
import com.example.smartsupport.model.TicketStatus;

public class AssignedState implements TicketState {

    @Override
    public TicketStatus getStatus() {
        return TicketStatus.ASSIGNED;
    }

    @Override
    public void assignTechnician(SupportTicket ticket, String technicianName) {
        throw new IllegalStateException("El ticket ya tiene un técnico asignado.");
    }

    @Override
    public void startProgress(SupportTicket ticket) {
        ticket.changeState(new InProgressState());
    }

    @Override
    public void pause(SupportTicket ticket, String reason) {
        throw new IllegalStateException("No se puede pausar un ticket asignado que aún no está en atención.");
    }

    @Override
    public void resume(SupportTicket ticket) {
        throw new IllegalStateException("No se puede reanudar un ticket que no está pausado.");
    }

    @Override
    public void resolve(SupportTicket ticket) {
        throw new IllegalStateException("No se puede resolver un ticket asignado que aún no está en atención.");
    }

    @Override
    public void close(SupportTicket ticket) {
        throw new IllegalStateException("No se puede cerrar un ticket asignado que aún no está resuelto.");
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
