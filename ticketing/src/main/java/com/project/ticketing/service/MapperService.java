package com.project.ticketing.service;

import com.project.ticketing.dto.*;
import com.project.ticketing.entity.*;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.stream.Collectors;

@Service
public class MapperService {

    public UserDTO convertToUserDTO(User user) {
        if (user == null) return null;
        return new UserDTO(
                user.getId(),
                user.getFullName(),
                user.getEmail()
        );
    }

    public TicketDTO convertToTicketDTO(Ticket ticket) {
        return new TicketDTO(
                ticket.getId(),
                ticket.getSubject(),
                ticket.getDescription(),
                ticket.getStatus(),
                ticket.getPriority(),
                convertToUserDTO(ticket.getOwner()),
                convertToUserDTO(ticket.getAssignee()),
                ticket.getComments() == null ?
                        Collections.emptyList() :
                        ticket.getComments().stream()
                                .map(this::convertToCommentDTO)
                                .collect(Collectors.toList()),
                convertToRatingDTO(ticket.getRating()),
                ticket.getCreatedAt(),
                ticket.getClosedAt()
        );
    }

    private RatingDTO convertToRatingDTO(Rating rating) {
        return rating == null ?
                new RatingDTO() :
                new RatingDTO(
                rating.getStars(),
                rating.getFeedback(),
                rating.getCreatedAt()
        );
    }

    public TicketCommentDTO convertToCommentDTO(TicketComment comment) {
        return new TicketCommentDTO(
                comment.getId(),
                comment.getBody(),
                convertToUserDTO(comment.getAuthor()),
                comment.getCreatedAt()
        );
    }

    public TeamDTO convertToTeamDTO(Team team){
        return new TeamDTO(
                team.getId(),
                team.getName()
        );
    }
}
