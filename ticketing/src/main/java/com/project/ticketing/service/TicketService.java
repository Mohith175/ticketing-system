package com.project.ticketing.service;

import com.project.ticketing.dto.CommentRequestDTO;
import com.project.ticketing.dto.TicketDTO;
import com.project.ticketing.entity.Rating;
import com.project.ticketing.entity.Ticket;
import com.project.ticketing.entity.TicketComment;
import com.project.ticketing.entity.User;
import com.project.ticketing.enums.Role;
import com.project.ticketing.enums.TicketStatus;
import com.project.ticketing.repository.RatingRepo;
import com.project.ticketing.repository.TicketCommentRepo;
import com.project.ticketing.repository.TicketRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepo ticketRepo;
    private final TicketCommentRepo ticketCommentRepo;
    private final UserService userService;
    private final MapperService mapperService;
    private final RatingRepo ratingRepo;

    public TicketDTO createTicket(TicketDTO ticketDTO, User user) {
        Ticket ticket = new Ticket();
        ticket.setSubject(ticketDTO.getSubject());
        ticket.setDescription(ticketDTO.getDescription());
        ticket.setOwner(user);
        ticket.setPriority(ticketDTO.getPriority());
        ticket.setStatus(TicketStatus.OPEN);
        return mapperService.convertToTicketDTO(ticketRepo.save(ticket));
    }

    public Optional<Ticket> getTicketById(Long id) {
        return ticketRepo.findById(id);
    }


    public Ticket save(Ticket ticket) {
        return ticketRepo.save(ticket);
    }

    public void addComment(String message, Long ticketId, User author) {
        Ticket ticket = getTicketIfAccessible(ticketId, author.getId(), author.getRole().name())
                .orElseThrow(() -> new NoSuchElementException("Ticket not found"));
        TicketComment comment = new TicketComment();
        comment.setBody(message);
        comment.setAuthor(author);
        comment.setTicket(ticket);
        ticketCommentRepo.save(comment);
    }

    public Optional<Ticket> getTicketIfAccessible(Long ticketId, Long userId, String role) {
        return getTicketById(ticketId)
                .filter(ticket ->
                        "ADMIN".equalsIgnoreCase(role)
                                || (ticket.getOwner() != null && ticket.getOwner().getId().equals(userId))
                                || (ticket.getAssignee() != null && ticket.getAssignee().getId().equals(userId))
                );
    }

    public Optional<TicketDTO> getTicketIfAccessibleAsDTO(Long ticketId, Long userId, String role) {
        return getTicketIfAccessible(ticketId, userId, role)
                .map(mapperService::convertToTicketDTO);
    }


    public TicketDTO setAssignee(Long agentId, Long ticketId) {
        Ticket ticket = getTicketById(ticketId)
                .orElseThrow(() -> new NoSuchElementException("Ticket not found"));;

        User assignee = userService.getUserById(agentId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        if(assignee.getRole().name().equalsIgnoreCase("USER")) throw new RuntimeException("Cannot assign ticket to user");
        ticket.setAssignee(assignee);
        return mapperService.convertToTicketDTO(save(ticket));
    }

    public TicketDTO updateStatus(Ticket ticket, String status) {
        ticket.setStatus(TicketStatus.valueOf(status.toUpperCase()));
        if(ticket.getStatus().equals(TicketStatus.CLOSED)){
            ticket.setClosedAt(OffsetDateTime.now());
        }
        save(ticket);
        return mapperService.convertToTicketDTO(ticket);
    }

    public List<TicketDTO> getTicketsAssignedToAgent(Long agentId) {
        List<TicketDTO> list = new ArrayList<>();
        List<Ticket> tickets = ticketRepo.findAllByAssignee_Id(agentId);
        for(Ticket ticket : tickets){
            list.add(mapperService.convertToTicketDTO(ticket));
        }
        return list;
    }

    public List<TicketDTO> getTicketsCreatedByUser(Long userId) {
        List<TicketDTO> list = new ArrayList<>();
        List<Ticket> tickets = ticketRepo.findAllByOwner_Id(userId);
        for(Ticket ticket : tickets){
            list.add(mapperService.convertToTicketDTO(ticket));
        }
        return list;
    }

    public List<TicketDTO> getAllTickets() {
        List<TicketDTO> list = new ArrayList<>();
        List<Ticket> tickets = ticketRepo.findAll();
        for(Ticket ticket : tickets){
            list.add(mapperService.convertToTicketDTO(ticket));
        }
        return list;
    }


    public TicketDTO addOrUpdateRating(Long ticketId, User user, Integer stars, String feedback) {
        Ticket ticket = getTicketIfAccessible(ticketId, user.getId(), user.getRole().name())
                .orElseThrow(() -> new RuntimeException("Ticket not found or permission denied"));
        Rating rating = ratingRepo.findByTicketId(ticketId).orElse(new Rating());
        rating.setTicket(ticket);
        rating.setRater(user);
        rating.setStars(stars);
        rating.setFeedback(feedback);
        ticket.setRating(rating);
        ticketRepo.save(ticket);
        return mapperService.convertToTicketDTO(ticket);
    }
}
