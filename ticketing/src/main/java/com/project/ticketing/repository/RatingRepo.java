package com.project.ticketing.repository;

import com.project.ticketing.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RatingRepo extends JpaRepository<Rating, Long> {
    Optional<Rating> findByTicketId(Long ticketId);
}
