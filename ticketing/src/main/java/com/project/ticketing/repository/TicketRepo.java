package com.project.ticketing.repository;

import com.project.ticketing.dto.TicketDTO;
import com.project.ticketing.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepo extends JpaRepository<Ticket, Long> {

    @Query("SELECT t.team.id FROM Ticket t WHERE t.id = :ticketId")
    Long findTeamIdByTicketId(@Param("ticketId") Long ticketId);

    boolean existsByIdAndOwnerId(Long ticketId, Long userId);

    List<Ticket> findAllByAssigneeIdAndTeamId(Long agentId, Long teamId);

    List<Ticket> findAllByOwnerIdAndTeamId(Long userId, Long teamId);

    List<Ticket> findAllByTeamId(Long teamId);

    List<Ticket> findAllByTeamIdAndAssigneeIsNull(Long teamId);
}
