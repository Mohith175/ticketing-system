package com.project.ticketing.service;

import com.project.ticketing.dto.UserDTO;
import com.project.ticketing.entity.TeamMember;
import com.project.ticketing.entity.User;
import com.project.ticketing.enums.Role;
import com.project.ticketing.repository.TeamMemberRepo;
import com.project.ticketing.repository.UsersRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UsersRepo usersRepo;
    private final MapperService mapperService;
    private final TeamMemberRepo teamMemberRepo;

    public Optional<User> getUserById(Long userId) {
        return usersRepo.findById(userId);
    }


    public Optional<UserDTO> getUserDetailsById(Long userId) {
        return usersRepo.findById(userId)
                .map(mapperService::convertToUserDTO);
    }

    public void save(User user){
        usersRepo.save(user);
    }

    public UserDTO changeRole(Long teamId, Long userId, String role) {
        if (role == null) {
            throw new NoSuchElementException("No role sent");
        }
        boolean exists = checkIfUserInTeam(teamId, userId);
        if (!exists) {
            throw new NoSuchElementException("User not part of this team");
        }
        Role newRole = Role.valueOf(role.toUpperCase());
        TeamMember member = teamMemberRepo.findByUserIdAndTeamId(userId, teamId);
        if (member == null) {
            throw new NoSuchElementException("TeamMember record not found");
        }
        member.setRole(newRole);
        return mapperService.convertToUserDTO(teamMemberRepo.save(member).getUser());
    }

    public boolean checkIfUserInTeam(Long teamId, Long userId){
        return teamMemberRepo.existsByTeamIdAndUserId(teamId, userId);
    }

    public List<UserDTO> getUsersByRole(Long teamId, Role role) {
        return teamMemberRepo.findByTeamIdAndRole(teamId, role).stream()
                .map(TeamMember::getUser)
                .map(mapperService::convertToUserDTO)
                .toList();

    }
}
