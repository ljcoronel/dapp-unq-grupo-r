package com.dappunq.model.catalogo;

import java.util.List;

public record PaginaCatalogo(List<JugadorCatalogo> items, int pagina, int limite,
                             long totalElements, int totalPages) {
    public PaginaCatalogo {
        items = items == null ? List.of() : List.copyOf(items);
        if (pagina < 1) {
            throw new IllegalArgumentException("El parámetro page debe ser mayor o igual a 1");
        }
        if (limite < 1 || limite > 100) {
            throw new IllegalArgumentException("El parámetro limit debe estar entre 1 y 100");
        }
        if (totalElements < 0) {
            throw new IllegalArgumentException("El total no puede ser negativo");
        }
        int paginasCalculadas = totalElements == 0 ? 0 : (int) ((totalElements + limite - 1) / limite);
        totalPages = paginasCalculadas;
    }
}
