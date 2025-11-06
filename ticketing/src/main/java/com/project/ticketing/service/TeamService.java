package com.project.ticketing.service;

import com.project.ticketing.dto.TeamDTO;
import com.project.ticketing.entity.Team;
import com.project.ticketing.entity.TeamMember;
import com.project.ticketing.entity.User;
import com.project.ticketing.enums.Role;
import com.project.ticketing.repository.TeamMemberRepo;
import com.project.ticketing.repository.TeamRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeamService {
    private final TeamRepo teamRepo;
    private final MapperService mapperService;
    private final TeamMemberRepo teamMemberRepo;

    public void createTeam(User user, String name) {
        Team team = new Team();
        team.setName(name);
        team.setCreatedBy(user);
        teamRepo.save(team);
        TeamMember member = new TeamMember();
        member.setTeam(team);
        member.setUser(user);
        member.setRole(Role.ADMIN);
        teamMemberRepo.save(member);
    }

    public String getUUID(Long id) {
        return teamRepo.findShareTokenById(id);
    }

    public List<TeamDTO> getCreatedTeams(Long id) {
        return teamRepo.findByCreatedById(id).stream()
                .map(mapperService::convertToTeamDTO)
                .collect(Collectors.toList());
    }

    public TeamDTO addUserToTeam(String token, User user) {
        Team team = teamRepo.findByShareToken(token)
            .orElseThrow(() -> new IllegalArgumentException("Invalid share link"));

        boolean exists = teamMemberRepo.existsByTeamAndUser(team, user);
        TeamDTO dto = mapperService.convertToTeamDTO(team);
        if (exists) {
            return dto;
        }
        TeamMember member = new TeamMember();
        member.setTeam(team);
        member.setUser(user);
        member.setRole(Role.USER);
        teamMemberRepo.save(member);
        return dto;
    }

    public Team getTeam(Long teamId) {
        return teamRepo.findById(teamId)
                .orElseThrow(() -> new NoSuchElementException("Team not found with id " + teamId));
    }
}
