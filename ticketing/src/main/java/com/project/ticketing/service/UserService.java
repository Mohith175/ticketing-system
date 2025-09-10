package com.project.ticketing.service;

import com.project.ticketing.dto.UserDTO;
import com.project.ticketing.entity.User;
import com.project.ticketing.enums.Role;
import com.project.ticketing.repository.UsersRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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

    public Optional<User> getUserById(Long id) {
        return usersRepo.findById(id);
    }


    public Optional<UserDTO> getUserDetailsById(Long userId) {
        return usersRepo.findById(userId)
                .map(mapperService::convertToUserDTO);
    }

    public User save(User user){
        return usersRepo.save(user);
    }


    public Object changeRole(Long id, String role) {
        if(role == null) return ResponseEntity.ok("No role sent");

        User user = getUserById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        Role newRole = Role.valueOf(role.toUpperCase());
        user.setRole(newRole);
        return save(user);
    }

    public List<UserDTO> getAllUsersByRole(Role role) {
        List<UserDTO> list = new ArrayList<>();
        List<User> users = usersRepo.findAllByRole(role);
        for(User user : users){
            list.add(mapperService.convertToUserDTO(user));
        }
        return list;
    }

    public List<UserDTO> getAllAdminsExcept(Long id) {
        List<UserDTO> list = new ArrayList<>();
        List<User> users = usersRepo.findAllByRoleAndIdNot(Role.ADMIN, id);
        for(User user : users){
            list.add(mapperService.convertToUserDTO(user));
        }
        return list;
    }
}
