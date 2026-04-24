package com.example.smartsupport.service;

import com.example.smartsupport.dto.AssignTechnicianRequest;
import com.example.smartsupport.dto.CreateTicketRequest;
import com.example.smartsupport.dto.PauseTicketRequest;
import com.example.smartsupport.model.SupportTicket;
import com.example.smartsupport.model.TicketStatus;
import org.springframework.stereotype.Service;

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
        return tickets.values()
                .stream()
                .filter(ticket -> !ticket.isDeleted())
                .toList();
    }

    public List<SupportTicket> getDeletedTickets() {
        return tickets.values()
                .stream()
                .filter(SupportTicket::isDeleted)
                .toList();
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
        validateNotDeleted(ticket);
        ticket.assignTechnician(request.getTechnicianName().trim());
        return ticket;
    }

    public SupportTicket startProgress(Long id) {
        SupportTicket ticket = getTicketById(id);
        validateNotDeleted(ticket);
        ticket.startProgress();
        return ticket;
    }

    public SupportTicket pause(Long id, PauseTicketRequest request) {
        validateRequired(request.getReason(), "El motivo de pausa es obligatorio.");
        SupportTicket ticket = getTicketById(id);
        validateNotDeleted(ticket);
        ticket.pause(request.getReason().trim());
        return ticket;
    }

    public SupportTicket resume(Long id) {
        SupportTicket ticket = getTicketById(id);
        validateNotDeleted(ticket);
        ticket.resume();
        return ticket;
    }

    public SupportTicket resolve(Long id) {
        SupportTicket ticket = getTicketById(id);
        validateNotDeleted(ticket);
        ticket.resolve();
        return ticket;
    }

    public SupportTicket close(Long id) {
        SupportTicket ticket = getTicketById(id);
        validateNotDeleted(ticket);
        ticket.close();
        return ticket;
    }

    public SupportTicket reopen(Long id) {
        SupportTicket ticket = getTicketById(id);
        validateNotDeleted(ticket);
        ticket.reopen();
        return ticket;
    }

    public SupportTicket cancel(Long id) {
        SupportTicket ticket = getTicketById(id);
        validateNotDeleted(ticket);
        ticket.cancel();
        return ticket;
    }

    public SupportTicket sendToTrash(Long id) {
        SupportTicket ticket = getTicketById(id);
        validateNotDeleted(ticket);

        if (ticket.getStatus() != TicketStatus.CLOSED && ticket.getStatus() != TicketStatus.CANCELLED) {
            throw new IllegalStateException("Solo los tickets cerrados o cancelados se pueden enviar a la papelera.");
        }

        ticket.setPreviousStatusBeforeDelete(ticket.getStatus());
        ticket.setDeleted(true);
        return ticket;
    }

    public SupportTicket restore(Long id) {
        SupportTicket ticket = getTicketById(id);
        if (!ticket.isDeleted()) {
            throw new IllegalStateException("El ticket no está en la papelera.");
        }

        ticket.setDeleted(false);
        return ticket;
    }

    public void deletePermanently(Long id) {
        SupportTicket ticket = getTicketById(id);
        if (!ticket.isDeleted()) {
            throw new IllegalStateException("Solo se puede eliminar definitivamente un ticket que está en la papelera.");
        }

        tickets.remove(id);
    }

    private void validateRequired(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }

    private void validateNotDeleted(SupportTicket ticket) {
        if (ticket.isDeleted()) {
            throw new IllegalStateException("El ticket está en la papelera. Debe restaurarse antes de modificarlo.");
        }
    }
}
