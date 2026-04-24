package com.example.smartsupport.controller;

import com.example.smartsupport.dto.ActionResponse;
import com.example.smartsupport.dto.AssignTechnicianRequest;
import com.example.smartsupport.dto.CreateTicketRequest;
import com.example.smartsupport.dto.PauseTicketRequest;
import com.example.smartsupport.dto.TicketResponse;
import com.example.smartsupport.model.SupportTicket;
import com.example.smartsupport.service.TicketService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    public List<TicketResponse> getAllTickets() {
        return ticketService.getAllTickets()
                .stream()
                .sorted(Comparator.comparing(SupportTicket::getId))
                .map(TicketResponse::new)
                .toList();
    }

    @GetMapping("/trash")
    public List<TicketResponse> getDeletedTickets() {
        return ticketService.getDeletedTickets()
                .stream()
                .sorted(Comparator.comparing(SupportTicket::getId))
                .map(TicketResponse::new)
                .toList();
    }

    @GetMapping("/{id}")
    public TicketResponse getTicketById(@PathVariable Long id) {
        return new TicketResponse(ticketService.getTicketById(id));
    }

    @PostMapping
    public ResponseEntity<ActionResponse> createTicket(@RequestBody CreateTicketRequest request) {
        SupportTicket ticket = ticketService.createTicket(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response("Ticket creado correctamente.", ticket));
    }

    @PostMapping("/{id}/assign")
    public ActionResponse assignTechnician(@PathVariable Long id, @RequestBody AssignTechnicianRequest request) {
        return response("Técnico asignado correctamente.", ticketService.assignTechnician(id, request));
    }

    @PostMapping("/{id}/start")
    public ActionResponse startProgress(@PathVariable Long id) {
        return response("Atención del ticket iniciada correctamente.", ticketService.startProgress(id));
    }

    @PostMapping("/{id}/pause")
    public ActionResponse pause(@PathVariable Long id, @RequestBody PauseTicketRequest request) {
        return response("Ticket pausado correctamente.", ticketService.pause(id, request));
    }

    @PostMapping("/{id}/resume")
    public ActionResponse resume(@PathVariable Long id) {
        return response("Ticket reanudado correctamente.", ticketService.resume(id));
    }

    @PostMapping("/{id}/resolve")
    public ActionResponse resolve(@PathVariable Long id) {
        return response("Ticket resuelto correctamente.", ticketService.resolve(id));
    }

    @PostMapping("/{id}/close")
    public ActionResponse close(@PathVariable Long id) {
        return response("Ticket cerrado correctamente.", ticketService.close(id));
    }

    @PostMapping("/{id}/reopen")
    public ActionResponse reopen(@PathVariable Long id) {
        return response("Ticket reabierto correctamente.", ticketService.reopen(id));
    }

    @PostMapping("/{id}/cancel")
    public ActionResponse cancel(@PathVariable Long id) {
        return response("Ticket cancelado correctamente.", ticketService.cancel(id));
    }

    @PostMapping("/{id}/trash")
    public ActionResponse sendToTrash(@PathVariable Long id) {
        return response("Ticket enviado a la papelera correctamente.", ticketService.sendToTrash(id));
    }

    @PostMapping("/{id}/restore")
    public ActionResponse restore(@PathVariable Long id) {
        return response("Ticket restaurado correctamente.", ticketService.restore(id));
    }

    @DeleteMapping("/{id}")
    public ActionResponse deletePermanently(@PathVariable Long id) {
        ticketService.deletePermanently(id);
        return new ActionResponse("Ticket eliminado definitivamente.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ActionResponse> handleBadRequest(IllegalArgumentException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ActionResponse(exception.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ActionResponse> handleInvalidTransition(IllegalStateException exception) {
        return ResponseEntity.badRequest().body(new ActionResponse(exception.getMessage()));
    }

    private ActionResponse response(String message, SupportTicket ticket) {
        return new ActionResponse(message, new TicketResponse(ticket));
    }
}
