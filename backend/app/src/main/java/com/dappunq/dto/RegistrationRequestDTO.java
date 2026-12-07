package com.dappunq.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistrationRequestDTO(
    @NotBlank(message = "El nombre es obligatorio")
    @Pattern(regexp = "^\\S+$", message = "El nombre no debe contener espacios")
    String nombre,

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "El correo electrónico no tiene un formato válido")
    String email,

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 4, max = 16, message = "La contraseña debe tener entre 4 y 16 caracteres")
    String password
) {
    public RegistrationRequestDTO {
        nombre = nombre == null ? null : nombre.trim();
        email = email == null ? null : email.trim();
        password = password == null ? null : password.trim();
    }
}
