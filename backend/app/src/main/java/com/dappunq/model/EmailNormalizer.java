package com.dappunq.model;

import java.util.Locale;

public final class EmailNormalizer {
    private EmailNormalizer() {}

    public static String normalize(String email) {
        if (email == null || email.trim().isBlank()) {
            throw new IllegalArgumentException("El correo electrónico es obligatorio");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
