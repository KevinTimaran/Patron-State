package com.example.smartsupport.state;

import com.example.smartsupport.model.SupportTicket;
import com.example.smartsupport.model.TicketStatus;

public class ResolvedState implements TicketState {

    @Override
    public TicketStatus getStatus() {
        return TicketStatus.RESOLVED;
    }

    @Override
    public void assignTechnician(SupportTicket ticket, String technicianName) {
        throw new IllegalStateException("No se puede asignar técnico a un ticket resuelto.");
    }

    @Override
    public void startProgress(SupportTicket ticket) {
        throw new IllegalStateException("No se puede iniciar la atención de un ticket resuelto.");
    }

    @Override
    public void pause(SupportTicket ticket, String reason) {
        throw new IllegalStateException("No se puede pausar un ticket resuelto.");
    }

    @Override
    public void resume(SupportTicket ticket) {
        throw new IllegalStateException("No se puede reanudar un ticket resuelto.");
    }

    @Override
    public void resolve(SupportTicket ticket) {
        throw new IllegalStateException("El ticket ya está resuelto.");
    }

    @Override
    public void close(SupportTicket ticket) {
        ticket.changeState(new ClosedState());
    }

    @Override
    public void reopen(SupportTicket ticket) {
        ticket.setTechnicianName(null);
        ticket.changeState(new OpenState());
    }

    @Override
    public void cancel(SupportTicket ticket) {
        throw new IllegalStateException("No se puede cancelar un ticket resuelto.");
    }
}
