package com.project.ticketing.config;

import com.project.ticketing.enums.Role;
import com.project.ticketing.repository.TeamMemberRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("teamSecurity")
@RequiredArgsConstructor
public class TeamSecurity {

    private final TeamMemberRepo teamMemberRepo;

    public boolean isMember(Long teamId, Long userId) {
        return teamMemberRepo.existsByTeamIdAndUserId(teamId, userId);
    }

    public boolean isUser(Long teamId, Long userId) {
        return teamMemberRepo.existsByTeamIdAndUserIdAndRole(teamId, userId, Role.USER);
    }

    public boolean isAgent(Long teamId, Long userId) {
        return teamMemberRepo.existsByTeamIdAndUserIdAndRole(teamId, userId, Role.AGENT);
    }

    public boolean isAdmin(Long teamId, Long userId) {
        return teamMemberRepo.existsByTeamIdAndUserIdAndRole(teamId, userId, Role.ADMIN);
    }
}

