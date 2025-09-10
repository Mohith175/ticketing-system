package com.project.ticketing.service;

import com.project.ticketing.dto.RatingDTO;
import com.project.ticketing.dto.TicketCommentDTO;
import com.project.ticketing.dto.TicketDTO;
import com.project.ticketing.dto.UserDTO;
import com.project.ticketing.entity.Rating;
import com.project.ticketing.entity.Ticket;
import com.project.ticketing.entity.TicketComment;
import com.project.ticketing.entity.User;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class MapperService {

    public UserDTO convertToUserDTO(User user) {
        if (user == null) return null;
        return new UserDTO(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name() // convert enum to string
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
                ticket.getComments().stream()
                        .map(this::convertToCommentDTO)
                        .collect(Collectors.toList()),
                convertToRatingDTO(ticket.getRating()),
                ticket.getCreatedAt(),
                ticket.getClosedAt()
        );
    }

    private RatingDTO convertToRatingDTO(Rating rating) {
        return new RatingDTO(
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
}
