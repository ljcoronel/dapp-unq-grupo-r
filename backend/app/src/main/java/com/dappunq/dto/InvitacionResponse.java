package com.dappunq.dto;

import com.dappunq.model.invitacion.EstadoInvitacion;

import java.time.LocalDateTime;

public record InvitacionResponse(
        String email,
        EstadoInvitacion estado,
        LocalDateTime fechaEnvio
) {
}
