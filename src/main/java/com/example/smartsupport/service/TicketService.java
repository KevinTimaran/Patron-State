package com.example.smartsupport.service;

import com.example.smartsupport.dto.AssignTechnicianRequest;
import com.example.smartsupport.dto.CreateTicketRequest;
import com.example.smartsupport.dto.PauseTicketRequest;
import com.example.smartsupport.model.SupportTicket;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TicketService {

    private final Map<Long, SupportTicket> tickets = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1);

    public SupportTicket createTicket(CreateTicketRequest request) {
        validateRequired(request.getTitle(), "El título es obligatorio.");
        validateRequired(request.getDescription(), "La descripción es obligatoria.");
        validateRequired(request.getRequesterName(), "El nombre del solicitante es obligatorio.");

        Long id = sequence.getAndIncrement();
        SupportTicket ticket = new SupportTicket(
                id,
                request.getTitle().trim(),
                request.getDescription().trim(),
                request.getRequesterName().trim()
        );
        tickets.put(id, ticket);
        return ticket;
    }

    public List<SupportTicket> getAllTickets() {
        return new ArrayList<>(tickets.values());
    }

    public SupportTicket getTicketById(Long id) {
        SupportTicket ticket = tickets.get(id);
        if (ticket == null) {
            throw new IllegalArgumentException("No existe un ticket con el ID " + id + ".");
        }
        return ticket;
    }

    public SupportTicket assignTechnician(Long id, AssignTechnicianRequest request) {
        validateRequired(request.getTechnicianName(), "El nombre del técnico es obligatorio.");
        SupportTicket ticket = getTicketById(id);
        ticket.assignTechnician(request.getTechnicianName().trim());
        return ticket;
    }

    public SupportTicket startProgress(Long id) {
        SupportTicket ticket = getTicketById(id);
        ticket.startProgress();
        return ticket;
    }

    public SupportTicket pause(Long id, PauseTicketRequest request) {
        validateRequired(request.getReason(), "El motivo de pausa es obligatorio.");
        SupportTicket ticket = getTicketById(id);
        ticket.pause(request.getReason().trim());
        return ticket;
    }

    public SupportTicket resume(Long id) {
        SupportTicket ticket = getTicketById(id);
        ticket.resume();
        return ticket;
    }

    public SupportTicket resolve(Long id) {
        SupportTicket ticket = getTicketById(id);
        ticket.resolve();
        return ticket;
    }

    public SupportTicket close(Long id) {
        SupportTicket ticket = getTicketById(id);
        ticket.close();
        return ticket;
    }

    public SupportTicket reopen(Long id) {
        SupportTicket ticket = getTicketById(id);
        ticket.reopen();
        return ticket;
    }

    public SupportTicket cancel(Long id) {
        SupportTicket ticket = getTicketById(id);
        ticket.cancel();
        return ticket;
    }

    private void validateRequired(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
