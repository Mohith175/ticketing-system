package com.project.ticketing.repository;

import com.project.ticketing.entity.TicketComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TicketCommentRepo extends JpaRepository<TicketComment, Long> {
}
