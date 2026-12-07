package com.dappunq.persistence.invitacion;

import com.dappunq.model.invitacion.EstadoInvitacion;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "invitaciones",
        uniqueConstraints = @UniqueConstraint(name = "uk_invitacion_email_normalizado",
                columnNames = "email_normalizado"))
public class InvitacionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invitador_id", nullable = false)
    private Long invitadorId;

    @Column(name = "email_original", nullable = false)
    private String emailOriginal;

    @Column(name = "email_normalizado", nullable = false)
    private String emailNormalizado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoInvitacion estado;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_envio")
    private LocalDateTime fechaEnvio;

    @Column(name = "invitado_id")
    private Long invitadoId;

    protected InvitacionEntity() {}

    public InvitacionEntity(Long id, Long invitadorId, String emailOriginal, String emailNormalizado,
                            EstadoInvitacion estado, LocalDateTime fechaCreacion,
                            LocalDateTime fechaEnvio, Long invitadoId) {
        this.id = id;
        this.invitadorId = invitadorId;
        this.emailOriginal = emailOriginal;
        this.emailNormalizado = emailNormalizado;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
        this.fechaEnvio = fechaEnvio;
        this.invitadoId = invitadoId;
    }

    @PrePersist
    void onCreate() {
        if (fechaCreacion == null) fechaCreacion = LocalDateTime.now(ZoneOffset.UTC);
        if (estado == null) estado = EstadoInvitacion.PENDIENTE_ENVIO;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getInvitadorId() { return invitadorId; }
    public String getEmailOriginal() { return emailOriginal; }
    public String getEmailNormalizado() { return emailNormalizado; }
    public EstadoInvitacion getEstado() { return estado; }
    public void setEstado(EstadoInvitacion estado) { this.estado = estado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public LocalDateTime getFechaEnvio() { return fechaEnvio; }
    public void setFechaEnvio(LocalDateTime fechaEnvio) { this.fechaEnvio = fechaEnvio; }
    public Long getInvitadoId() { return invitadoId; }
    public void setInvitadoId(Long invitadoId) { this.invitadoId = invitadoId; }
}
