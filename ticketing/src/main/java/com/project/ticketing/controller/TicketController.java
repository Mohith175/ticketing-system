package com.project.ticketing.controller;

import com.project.ticketing.dto.CommentRequestDTO;
import com.project.ticketing.dto.RatingDTO;
import com.project.ticketing.dto.TicketDTO;
import com.project.ticketing.entity.Ticket;
import com.project.ticketing.entity.UserPrincipal;
import com.project.ticketing.service.MapperService;
import com.project.ticketing.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ticket")
public class TicketController {

    private final TicketService ticketService;
    private final MapperService mapperService;

    @PostMapping("/create")
    public ResponseEntity<?> createTicket(@RequestBody TicketDTO ticket,
                                          @AuthenticationPrincipal UserPrincipal user
    ){
        System.out.println(ticketService);

        return ResponseEntity.ok(ticketService.createTicket(ticket, user.getUser()));
    }


    @GetMapping("/{ticketId}")
    public ResponseEntity<?> ticketData(@PathVariable Long ticketId,
                                         @AuthenticationPrincipal UserPrincipal user
    ){
        Optional<TicketDTO> ticket = ticketService.getTicketIfAccessibleAsDTO(ticketId, user.getId(), user.getRole());
        if (ticket.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You are not allowed to view this ticket or it does not exist"); // merging errors 403 and 404 for security reasons
        }
        return ResponseEntity.ok(ticket.get());
    }

    @GetMapping("/assigned")
    public ResponseEntity<List<TicketDTO>> getAssignedTickets(@AuthenticationPrincipal UserPrincipal user) {
        List<TicketDTO> tickets = ticketService.getTicketsAssignedToAgent(user.getId());
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/created")
    public ResponseEntity<List<TicketDTO>> getUserTickets(@AuthenticationPrincipal UserPrincipal user) {
        List<TicketDTO> tickets = ticketService.getTicketsCreatedByUser(user.getId());
        return ResponseEntity.ok(tickets);
    }

    @PostMapping("/{ticketId}/addComment")
    public ResponseEntity<?> addComment(@PathVariable Long ticketId,
                                        @RequestBody String comment,
                                        @AuthenticationPrincipal UserPrincipal user
    ){
        ticketService.addComment(comment, ticketId, user.getUser());
        return ResponseEntity.ok("comment added");
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<?> updateTicketStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @AuthenticationPrincipal UserPrincipal user
    ) {

        Ticket ticket = ticketService.getTicketIfAccessible(id, user.getId(), user.getRole())
                .orElseThrow(() -> new NoSuchElementException("Ticket not found"));

        if (status != null) {
            return ResponseEntity.ok(ticketService.updateStatus(ticket, status));
        }
        return ResponseEntity.ok(mapperService.convertToTicketDTO(ticket));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TicketDTO>> getAllTickets() {
        List<TicketDTO> tickets = ticketService.getAllTickets();
        return ResponseEntity.ok(tickets);
    }


    @PatchMapping("/{ticketId}/assignee")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateTicketAssignee(
            @PathVariable Long ticketId,
            @RequestParam Long assigneeId
    ) {
        return ResponseEntity.ok(ticketService.setAssignee(assigneeId, ticketId));
    }


    @PostMapping("/{ticketId}/rating")
    public ResponseEntity<?> rateTicket(
            @PathVariable Long ticketId,
            @RequestBody RatingDTO ratingRequest,
            @AuthenticationPrincipal UserPrincipal user
    ) {
        TicketDTO ticket = ticketService.addOrUpdateRating(ticketId, user.getUser(),
                ratingRequest.getStars(), ratingRequest.getFeedback());
        return ResponseEntity.ok(ticket);
    }
}
