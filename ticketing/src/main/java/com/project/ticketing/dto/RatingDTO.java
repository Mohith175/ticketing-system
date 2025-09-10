package com.project.ticketing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.naming.spi.ObjectFactory;
import java.time.OffsetDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RatingDTO {
    private Integer stars;
    private String feedback;
    private OffsetDateTime createdAt;
}
