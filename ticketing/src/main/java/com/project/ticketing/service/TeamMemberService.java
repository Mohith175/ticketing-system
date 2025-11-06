package com.project.ticketing.service;

import com.project.ticketing.dto.TeamDTO;
import com.project.ticketing.entity.Team;
import com.project.ticketing.entity.TeamMember;
import com.project.ticketing.enums.Role;
import com.project.ticketing.repository.TeamMemberRepo;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.mapper.Mapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TeamMemberService {

    private final TeamMemberRepo teamMemberRepo;
    private final MapperService mapperService;

    public Role getUserRole(Long teamId, Long userId) {
        return teamMemberRepo.findRoleByTeamIdAndUserId(teamId, userId);
    }

    public List<TeamDTO> getTeams(Long userId) {
        List<Team> teams =  teamMemberRepo.findTeamsByUserId(userId);
        return teams.stream()
                .map(mapperService :: convertToTeamDTO)
                .toList();
    }
}
