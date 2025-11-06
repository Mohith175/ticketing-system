package com.project.ticketing.service;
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
    private final TeamService teamService;
    private final TeamMemberService teamMemberService;

    public TicketDTO createTicket(Ticket ticket, User user, Long teamId) {
        ticket.setOwner(user);
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setTeam(teamService.getTeam(teamId));
        return mapperService.convertToTicketDTO(ticketRepo.save(ticket));
    }

    public Optional<Ticket> getTicketById(Long id) {
        return ticketRepo.findById(id);
    }

    public Long getTeamId(Long ticketId){
        return ticketRepo.findTeamIdByTicketId(ticketId);
    }

    public Role getUserRole(Long teamId, Long userId){
        return teamMemberService.getUserRole(teamId, userId);
    }

    public Ticket save(Ticket ticket) {
        return ticketRepo.save(ticket);
    }

    public void addComment(String message, Long ticketId, User author) {
        Long teamId = getTeamId(ticketId);
        Role role = getUserRole(teamId, author.getId());
        Ticket ticket = getTicketIfAccessible(ticketId, author.getId(), role.name())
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
                                || ticket.getOwner().getId().equals(userId)
                                || (ticket.getAssignee() != null && ticket.getAssignee().getId().equals(userId))
                );
    }

    public Optional<TicketDTO> getTicketIfAccessibleAsDTO(Long ticketId, Long userId) {
        Long teamId = ticketRepo.findTeamIdByTicketId(ticketId);
        if(teamId == null) return Optional.empty();
        Role role = getUserRole(teamId, userId);
        return getTicketIfAccessible(ticketId, userId, role.name())
                .map(mapperService::convertToTicketDTO);
    }


    public TicketDTO setAssignee(Long teamId, Long agentId, Long ticketId) {
        Ticket ticket = getTicketById(ticketId)
                .orElseThrow(() -> new NoSuchElementException("Ticket not found"));;

        User assignee = userService.getUserById(agentId)
                .orElseThrow(() -> new NoSuchElementException("Agent not found"));

        Role role = getUserRole(teamId, agentId);

        if(role.name().equalsIgnoreCase("USER")) throw new RuntimeException("Cannot assign ticket to user");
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

    public List<TicketDTO> getTicketsAssignedToAgent(Long teamId, Long agentId) {
        List<TicketDTO> list = new ArrayList<>();
        List<Ticket> tickets = ticketRepo.findAllByAssigneeIdAndTeamId(agentId, teamId);
        for(Ticket ticket : tickets){
            list.add(mapperService.convertToTicketDTO(ticket));
        }
        return list;
    }

    public List<TicketDTO> getTicketsCreatedByUser(Long userId, Long teamId) {
        List<TicketDTO> list = new ArrayList<>();
        List<Ticket> tickets = ticketRepo.findAllByOwnerIdAndTeamId(userId, teamId);
        for(Ticket ticket : tickets){
            list.add(mapperService.convertToTicketDTO(ticket));
        }
        return list;
    }

    public List<TicketDTO> getAllTickets(Long teamId) {
        List<TicketDTO> list = new ArrayList<>();
        List<Ticket> tickets = ticketRepo.findAllByTeamId(teamId);
        for(Ticket ticket : tickets){
            list.add(mapperService.convertToTicketDTO(ticket));
        }
        return list;
    }


    public TicketDTO addOrUpdateRating(Long ticketId, User user, Integer stars, String feedback) {
        Ticket ticket = getTicketIfAccessible(ticketId, user.getId(), Role.USER.name())
                .orElseThrow(() -> new RuntimeException("Ticket not found or permission denied"));
        Rating rating = ratingRepo.findByTicketId(ticketId).orElse(new Rating());
        rating.setStars(stars);
        rating.setFeedback(feedback);
        if(rating.getId() == null) {
            rating.setTicket(ticket);
            rating.setRater(user);
        }
        ratingRepo.save(rating);
        return mapperService.convertToTicketDTO(ticket);
    }

    public List<TicketDTO> getUnassignedTickets(Long teamId) {
        return ticketRepo.findAllByTeamIdAndAssigneeIsNull(teamId).stream()
                .map(mapperService :: convertToTicketDTO)
                .toList();
    }
}
