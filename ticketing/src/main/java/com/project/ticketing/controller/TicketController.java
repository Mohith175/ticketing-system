package com.project.ticketing.controller;

import com.project.ticketing.dto.CommentRequestDTO;
import com.project.ticketing.dto.RatingDTO;
import com.project.ticketing.dto.TicketDTO;
import com.project.ticketing.entity.Ticket;
import com.project.ticketing.entity.UserPrincipal;
import com.project.ticketing.service.MapperService;
import com.project.ticketing.service.TeamMemberService;
import com.project.ticketing.service.TicketService;
import jakarta.activation.CommandMap;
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
@RequestMapping("/team/{teamId}/ticket")
@PreAuthorize("@teamSecurity.isMember(#teamId, authentication.principal.user.id)")
public class TicketController {

    private final TicketService ticketService;
    private final MapperService mapperService;
    private final TeamMemberService teamMemberService;

    @PostMapping("/create")
    public ResponseEntity<?> createTicket(@RequestBody Ticket ticket,
                                          @PathVariable Long teamId,
                                          @AuthenticationPrincipal UserPrincipal user
    ){
        return ResponseEntity.ok(ticketService.createTicket(ticket, user.getUser(), teamId));
    }


    @GetMapping("/{ticketId}")
    public ResponseEntity<?> ticketData(@PathVariable Long ticketId,
                                        @PathVariable Long teamId,
                                         @AuthenticationPrincipal UserPrincipal user
    ){
        Optional<TicketDTO> ticket = ticketService.getTicketIfAccessibleAsDTO(ticketId, user.getId());
        if (ticket.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You are not allowed to view this ticket or it does not exist"); // merging errors 403 and 404 for security reasons
        }
        return ResponseEntity.ok(ticket.get());
    }

    @PreAuthorize("@teamSecurity.isAgent(#teamId, authentication.principal.user.id)")
    @GetMapping("/assigned")
    public ResponseEntity<List<TicketDTO>> getAssignedTickets(@AuthenticationPrincipal UserPrincipal user,
                                                              @PathVariable Long teamId) {
        List<TicketDTO> tickets = ticketService.getTicketsAssignedToAgent(teamId, user.getId());
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/created")
    public ResponseEntity<List<TicketDTO>> getUserTickets(@AuthenticationPrincipal UserPrincipal user,
                                                          @PathVariable Long teamId) {
        List<TicketDTO> tickets = ticketService.getTicketsCreatedByUser(user.getId(), teamId);
        return ResponseEntity.ok(tickets);
    }

    @PostMapping("/{ticketId}/addComment")
    public ResponseEntity<?> addComment(@PathVariable Long ticketId,
                                        @RequestBody CommentRequestDTO comment,
                                        @PathVariable Long teamId,
                                        @AuthenticationPrincipal UserPrincipal user
    ){
        ticketService.addComment(comment.getMessage(), ticketId, user.getUser());
        return ResponseEntity.ok("comment added");
    }

    @PatchMapping("/{ticketId}/statusUpdate")
    @PreAuthorize("@teamSecurity.isAdmin(#teamId, authentication.principal.user.id) or " +
            "@teamSecurity.isAgent(#teamId, authentication.principal.user.id)")
    public ResponseEntity<?> updateTicketStatus(
            @PathVariable Long ticketId,
            @PathVariable Long teamId,
            @RequestParam String status,
            @AuthenticationPrincipal UserPrincipal user
    ) {

        Ticket ticket = ticketService.getTicketIfAccessible(ticketId, user.getId(), teamMemberService.getUserRole(teamId, user.getId()).name())
                .orElseThrow(() -> new NoSuchElementException("Ticket not found"));

        if (status != null) {
            return ResponseEntity.ok(ticketService.updateStatus(ticket, status));
        }
        return ResponseEntity.ok(mapperService.convertToTicketDTO(ticket));
    }

    @GetMapping("/all")
    @PreAuthorize("@teamSecurity.isAdmin(#teamId, authentication.principal.user.id)")
    public ResponseEntity<List<TicketDTO>> getAllTickets(@PathVariable Long teamId) {
        List<TicketDTO> tickets = ticketService.getAllTickets(teamId);
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/unassigned")
    @PreAuthorize("@teamSecurity.isAgent(#teamId, authentication.principal.user.id)")
    public ResponseEntity<?> getAllUnassignedTickets(@PathVariable Long teamId){
        return ResponseEntity.ok(ticketService.getUnassignedTickets(teamId));
    }


    @PatchMapping("/{ticketId}/assignee/{assigneeId}")
    @PreAuthorize("@teamSecurity.isAdmin(#teamId, authentication.principal.user.id) or " +
            "@teamSecurity.isAgent(#teamId, authentication.principal.user.id)")
    public ResponseEntity<?> updateTicketAssignee(
            @PathVariable Long ticketId,
            @PathVariable Long assigneeId,
            @PathVariable Long teamId
    ) {
        return ResponseEntity.ok(ticketService.setAssignee(teamId, assigneeId, ticketId));
    }


    @PostMapping("/{ticketId}/rating")
    public ResponseEntity<?> rateTicket(
            @PathVariable Long ticketId,
            @RequestBody RatingDTO ratingRequest,
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long teamId
    ) {
        TicketDTO ticket = ticketService.addOrUpdateRating(ticketId, user.getUser(),
                ratingRequest.getStars(), ratingRequest.getFeedback());
        return ResponseEntity.ok(ticket);
    }
}
