package com.project.ticketing.controller;

import com.project.ticketing.dto.UserDTO;
import com.project.ticketing.entity.User;
import com.project.ticketing.entity.UserPrincipal;
import com.project.ticketing.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/details")
    public ResponseEntity<?> userDetails(@AuthenticationPrincipal UserPrincipal user
    ){
        Optional<UserDTO> userDTO = userService.getUserDetailsById(user.getId());
        if(userDTO.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("user not found");
        }
        return ResponseEntity.ok(userDTO.get());
    }


    @PatchMapping("/updateDetails")
    public ResponseEntity<?> updateName(@RequestParam String name,
                                        @AuthenticationPrincipal UserPrincipal userPrincipal
    ){
        User user = userPrincipal.getUser();
        user.setFullName(name);
        userService.save(user);
        return ResponseEntity.ok().body("name changed");
    }

    @GetMapping("/role")
    public String role(){
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
    }

}
