package com.dappunq.model.invitacion;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class BeneficioCompra {
    private final Long id;
    private final Long invitacionId;
    private final Long usuarioId;
    private final TipoBeneficio tipo;
    private EstadoBeneficio estado;
    private final LocalDateTime fechaDisponible;
    private Long ordenConsumoId;

    public BeneficioCompra(Long id, Long invitacionId, Long usuarioId, TipoBeneficio tipo,
                           EstadoBeneficio estado, LocalDateTime fechaDisponible, Long ordenConsumoId) {
        if (invitacionId == null || invitacionId <= 0 || usuarioId == null || usuarioId <= 0) {
            throw new IllegalArgumentException("La invitación y el usuario beneficiario son obligatorios");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de beneficio es obligatorio");
        }
        this.id = id;
        this.invitacionId = invitacionId;
        this.usuarioId = usuarioId;
        this.tipo = tipo;
        this.estado = estado == null ? EstadoBeneficio.DISPONIBLE : estado;
        this.fechaDisponible = fechaDisponible == null ? LocalDateTime.now(ZoneOffset.UTC) : fechaDisponible;
        this.ordenConsumoId = ordenConsumoId;
    }

    public void consumir(Long ordenId) {
        if (estado == EstadoBeneficio.CONSUMIDO) {
            throw new IllegalStateException("El beneficio ya fue consumido");
        }
        if (ordenId == null || ordenId <= 0) {
            throw new IllegalArgumentException("La orden consumidora es obligatoria");
        }
        estado = EstadoBeneficio.CONSUMIDO;
        ordenConsumoId = ordenId;
    }

    public Long getId() { return id; }
    public Long getInvitacionId() { return invitacionId; }
    public Long getUsuarioId() { return usuarioId; }
    public TipoBeneficio getTipo() { return tipo; }
    public EstadoBeneficio getEstado() { return estado; }
    public LocalDateTime getFechaDisponible() { return fechaDisponible; }
    public Long getOrdenConsumoId() { return ordenConsumoId; }
}
