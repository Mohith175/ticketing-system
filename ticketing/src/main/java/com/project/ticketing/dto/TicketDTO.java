package com.project.ticketing.dto;

import com.project.ticketing.entity.TicketComment;
import com.project.ticketing.enums.TicketPriority;
import com.project.ticketing.enums.TicketStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketDTO {
    private Long id;
    private String subject;
    private String description;
    private TicketStatus status;
    private TicketPriority priority;
    private UserDTO owner;
    private UserDTO assignee;
    private List<TicketCommentDTO> comments;
    private RatingDTO rating;
    private OffsetDateTime createdAt;
    private OffsetDateTime closedAt;
}
