package com.project.ticketing.repository;

import com.project.ticketing.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketRepo extends JpaRepository<Ticket, Long> {

    List<Ticket> findAllByAssignee_Id(Long agentId);
    List<Ticket> findAllByOwner_Id(Long userId);
}
