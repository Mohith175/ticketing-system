package com.project.ticketing.repository;

import com.project.ticketing.entity.Team;
import com.project.ticketing.entity.TeamMember;
import com.project.ticketing.entity.User;
import com.project.ticketing.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamMemberRepo extends JpaRepository<TeamMember, Long> {
    boolean existsByTeamAndUser(Team team, User user);

    @Query("SELECT tm.role FROM TeamMember tm WHERE tm.team.id = :teamId AND tm.user.id = :userId")
    Role findRoleByTeamIdAndUserId(@Param("teamId") Long teamId,
                                   @Param("userId") Long userId);

    boolean existsByTeamIdAndUserId(Long teamId, Long userId);

    boolean existsByTeamIdAndUserIdAndRole(Long teamId, Long userId, Role role);

    TeamMember findByUserIdAndTeamId(Long userId, Long teamId);

    List<TeamMember> findByTeamIdAndRole(Long teamId, Role role);

    @Query("SELECT tm.team FROM TeamMember tm WHERE tm.user.id = :userId")
    List<Team> findTeamsByUserId(@Param("userId") Long userId);
}

