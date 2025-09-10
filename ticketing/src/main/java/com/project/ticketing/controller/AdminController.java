package com.project.ticketing.controller;

import com.project.ticketing.dto.UserDTO;
import com.project.ticketing.entity.User;
import com.project.ticketing.entity.UserPrincipal;
import com.project.ticketing.enums.Role;
import com.project.ticketing.service.MapperService;
import com.project.ticketing.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.repository.query.Param;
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
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;

    @GetMapping("/users")
    public ResponseEntity<Map<String, List<UserDTO>>> getAllUsers(@AuthenticationPrincipal UserPrincipal admin){
        Map<String, List<UserDTO>> response = new HashMap<>();
        response.put("users", userService.getAllUsersByRole(Role.USER));
        response.put("agents", userService.getAllUsersByRole(Role.AGENT));
        response.put("admins", userService.getAllAdminsExcept(admin.getId())); // exclude the current admin
        return ResponseEntity.ok(response);
    }

    @GetMapping("/details/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        UserDTO userDTO = userService.getUserDetailsById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        return ResponseEntity.ok(userDTO);
    }

    @PatchMapping("/roleChange/{id}")
    public ResponseEntity<?> changeRole(@PathVariable Long id,
                                        @RequestParam String role
    ){
        return ResponseEntity.ok(userService.changeRole(id, role));
    }
}
