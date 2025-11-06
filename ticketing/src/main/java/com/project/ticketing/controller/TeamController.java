package com.project.ticketing.controller;

import com.project.ticketing.entity.UserPrincipal;
import com.project.ticketing.service.MapperService;
import com.project.ticketing.service.TeamMemberService;
import com.project.ticketing.service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/team")
public class TeamController {

    private final TeamService teamService;
    private final TeamMemberService teamMemberService;

    @PreAuthorize("@teamSecurity.isAdmin(#teamId, authentication.principal.user.id)")
    @GetMapping("{teamId}/share") // returns sharelink of the team
    public ResponseEntity<String> share(@PathVariable Long teamId){
        return ResponseEntity.ok("/team/join/" + teamService.getUUID(teamId));
    }

    @GetMapping("/me/created")
    public ResponseEntity<?> getUserCreatedTeams(@AuthenticationPrincipal UserPrincipal user){
        return ResponseEntity.ok(teamService.getCreatedTeams(user.getId()));
    }

    @GetMapping("/me") // returns all user joined teams
    public ResponseEntity<?>  getUserTeams(@AuthenticationPrincipal UserPrincipal user){
        return ResponseEntity.ok(teamMemberService.getTeams(user.getId()));
    }

    @PostMapping("/join/{token}")
    public ResponseEntity<?> joinTeam(@PathVariable String token, @AuthenticationPrincipal UserPrincipal user) {
        return ResponseEntity.ok(teamService.addUserToTeam(token, user.getUser()));
    }
}
