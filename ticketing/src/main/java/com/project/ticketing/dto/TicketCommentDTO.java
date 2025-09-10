package com.project.ticketing.dto;

import com.project.ticketing.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TicketCommentDTO {
    private Long id;
    private String body;
    private UserDTO userDTO;
    private OffsetDateTime createdAt;
}
