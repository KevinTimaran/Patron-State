package com.example.smartsupport.state;

import com.example.smartsupport.model.SupportTicket;
import com.example.smartsupport.model.TicketStatus;

public interface TicketState {

    TicketStatus getStatus();

    void assignTechnician(SupportTicket ticket, String technicianName);

    void startProgress(SupportTicket ticket);

    void pause(SupportTicket ticket, String reason);

    void resume(SupportTicket ticket);

    void resolve(SupportTicket ticket);

    void close(SupportTicket ticket);

    void reopen(SupportTicket ticket);

    void cancel(SupportTicket ticket);
}
