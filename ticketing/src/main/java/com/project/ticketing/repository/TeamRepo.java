package com.project.ticketing.repository;

import com.project.ticketing.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamRepo extends JpaRepository<Team, Long> {

    @Query("SELECT t.shareToken FROM Team t WHERE t.id = :id")
    String findShareTokenById(@Param("id") Long id);

    List<Team> findByCreatedById(Long id);

    Optional<Team> findByShareToken(String token);
}
