package com.dappunq.persistence.invitacion;

import com.dappunq.model.invitacion.EstadoBeneficio;
import com.dappunq.model.invitacion.TipoBeneficio;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "beneficios_compra")
public class BeneficioCompraEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invitacion_id", nullable = false)
    private Long invitacionId;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoBeneficio tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoBeneficio estado;

    @Column(name = "fecha_disponible", nullable = false)
    private LocalDateTime fechaDisponible;

    @Column(name = "orden_consumo_id")
    private Long ordenConsumoId;

    protected BeneficioCompraEntity() {}

    public BeneficioCompraEntity(Long id, Long invitacionId, Long usuarioId, TipoBeneficio tipo,
                                 EstadoBeneficio estado, LocalDateTime fechaDisponible, Long ordenConsumoId) {
        this.id = id;
        this.invitacionId = invitacionId;
        this.usuarioId = usuarioId;
        this.tipo = tipo;
        this.estado = estado;
        this.fechaDisponible = fechaDisponible;
        this.ordenConsumoId = ordenConsumoId;
    }

    @PrePersist
    void onCreate() {
        if (estado == null) estado = EstadoBeneficio.DISPONIBLE;
        if (fechaDisponible == null) fechaDisponible = LocalDateTime.now(ZoneOffset.UTC);
    }

    public Long getId() { return id; }
    public Long getInvitacionId() { return invitacionId; }
    public Long getUsuarioId() { return usuarioId; }
    public TipoBeneficio getTipo() { return tipo; }
    public EstadoBeneficio getEstado() { return estado; }
    public void setEstado(EstadoBeneficio estado) { this.estado = estado; }
    public LocalDateTime getFechaDisponible() { return fechaDisponible; }
    public Long getOrdenConsumoId() { return ordenConsumoId; }
    public void setOrdenConsumoId(Long ordenConsumoId) { this.ordenConsumoId = ordenConsumoId; }
}
