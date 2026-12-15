package com.dappunq.model.catalogo;

import java.util.Locale;

public record FiltrosCatalogo(Long league, Long team, String position, int pagina, int limite) {
    public FiltrosCatalogo {
        league = parsePositiveId(league, "league");
        team = parsePositiveId(team, "team");
        position = normalizarPosicion(position);
        if (pagina < 1) {
            throw new IllegalArgumentException("El parámetro page debe ser mayor o igual a 1");
        }
        if (limite < 1 || limite > 100) {
            throw new IllegalArgumentException("El parámetro limit debe estar entre 1 y 100");
        }
    }

    public FiltrosCatalogo(String league, String team, String position, int pagina, int limite) {
        this(parseOptionalId(league, "league"), parseOptionalId(team, "team"), position, pagina, limite);
    }

    private static Long parseOptionalId(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        try {
            return parsePositiveId(Long.valueOf(valor.trim()), campo);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El parámetro " + campo + " debe ser un ID entero positivo");
        }
    }

    private static Long parsePositiveId(Long valor, String campo) {
        if (valor != null && valor < 1) {
            throw new IllegalArgumentException("El parámetro " + campo + " debe ser un ID entero positivo");
        }
        return valor;
    }

    private static String normalizarPosicion(String valor) {
        if (valor == null) {
            return null;
        }
        String normalizado = valor.trim();
        return normalizado.isEmpty() ? null : normalizado.toLowerCase(Locale.ROOT);
    }
}
