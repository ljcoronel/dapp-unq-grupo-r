package com.dappunq.controller;

import com.dappunq.dto.InvitacionRequestDTO;
import com.dappunq.dto.InvitacionResponse;
import com.dappunq.model.invitacion.exception.InvitacionNoElegibleException;
import com.dappunq.security.UserPrincipal;
import com.dappunq.service.InvitacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class InvitacionControllerRest {
    private final InvitacionService invitations;

    public InvitacionControllerRest(InvitacionService invitations) {
        this.invitations = invitations;
    }

    @GetMapping("/users/{invitadorId}/invitations")
    public ResponseEntity<List<InvitacionResponse>> getInvitations(@PathVariable Long invitadorId) {
        return ResponseEntity.ok(invitations.findByInvitadorId(invitadorId));
    }

    @PostMapping("/users/{invitadorId}/invite")
    public ResponseEntity<Map<String, String>> invite(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long invitadorId,
            @Valid @RequestBody InvitacionRequestDTO request) {
        if (principal == null || !principal.getUserId().equals(invitadorId)) {
            throw new InvitacionNoElegibleException();
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", invitations.invitar(invitadorId, request.email())));
    }
}
