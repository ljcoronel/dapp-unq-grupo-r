package com.dappunq.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record InvitacionRequestDTO(
    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "El correo electrónico no tiene un formato válido")
    String email
) {
    public InvitacionRequestDTO {
        email = email == null ? null : email.trim();
    }
}
