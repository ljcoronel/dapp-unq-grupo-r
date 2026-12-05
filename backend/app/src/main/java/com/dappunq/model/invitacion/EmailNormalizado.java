package com.dappunq.model.invitacion;

import java.util.Locale;

public record EmailNormalizado(String valor) {
    public EmailNormalizado {
        if (valor == null || valor.trim().isBlank()) {
            throw new IllegalArgumentException("El correo electrónico es obligatorio");
        }
        valor = valor.trim().toLowerCase(Locale.ROOT);
    }

    public static EmailNormalizado normalizar(String email) {
        return new EmailNormalizado(email);
    }
}
