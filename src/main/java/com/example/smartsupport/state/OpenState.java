package com.example.smartsupport.state;

import com.example.smartsupport.model.SupportTicket;
import com.example.smartsupport.model.TicketStatus;

public class OpenState implements TicketState {

    @Override
    public TicketStatus getStatus() {
        return TicketStatus.OPEN;
    }

    @Override
    public void assignTechnician(SupportTicket ticket, String technicianName) {
        ticket.setTechnicianName(technicianName);
        ticket.changeState(new AssignedState());
    }

    @Override
    public void startProgress(SupportTicket ticket) {
        throw new IllegalStateException("No se puede iniciar la atención de un ticket que todavía está abierto.");
    }

    @Override
    public void pause(SupportTicket ticket, String reason) {
        throw new IllegalStateException("No se puede pausar un ticket que todavía está abierto.");
    }

    @Override
    public void resume(SupportTicket ticket) {
        throw new IllegalStateException("No se puede reanudar un ticket que no está pausado.");
    }

    @Override
    public void resolve(SupportTicket ticket) {
        throw new IllegalStateException("No se puede resolver un ticket que todavía está abierto.");
    }

    @Override
    public void close(SupportTicket ticket) {
        throw new IllegalStateException("No se puede cerrar un ticket que todavía está abierto.");
    }

    @Override
    public void reopen(SupportTicket ticket) {
        throw new IllegalStateException("No se puede reabrir un ticket que ya está abierto.");
    }

    @Override
    public void cancel(SupportTicket ticket) {
        ticket.changeState(new CancelledState());
    }
}
