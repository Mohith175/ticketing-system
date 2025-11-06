package com.project.ticketing.controller;

import com.project.ticketing.dto.UserDTO;
import com.project.ticketing.entity.User;
import com.project.ticketing.entity.UserPrincipal;
import com.project.ticketing.enums.Role;
import com.project.ticketing.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/team/{teamId}")
@PreAuthorize("@teamSecurity.isAdmin(#teamId, authentication.principal.user.id)")
public class AdminController {

    private final UserService userService;

    @GetMapping("/users")
    public ResponseEntity<Map<String, List<UserDTO>>> getAllUsers(@AuthenticationPrincipal UserPrincipal admin,
                                                                  @PathVariable Long teamId) {
        Map<String, List<UserDTO>> response = new HashMap<>();
        response.put("users", userService.getUsersByRole(teamId, Role.USER));
        response.put("agents", userService.getUsersByRole(teamId, Role.AGENT));
        response.put("admins", userService.getUsersByRole(teamId, Role.ADMIN).stream()
                .filter(u -> !u.getId().equals(admin.getId()))
                .toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/details/{userId}")
    public ResponseEntity<?> getUserById(@PathVariable Long userId, @PathVariable Long teamId) {
        if (!userService.checkIfUserInTeam(teamId, userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Cannot access user details");
        }
        UserDTO userDTO = userService.getUserDetailsById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        return ResponseEntity.ok(userDTO);
    }

    @PatchMapping("/roleChange/{userId}")
    public ResponseEntity<?> changeRole(@PathVariable Long userId,
                                        @PathVariable Long teamId,
                                        @RequestBody Role role) {
        return ResponseEntity.ok(userService.changeRole(teamId, userId, role.name()));
    }
}