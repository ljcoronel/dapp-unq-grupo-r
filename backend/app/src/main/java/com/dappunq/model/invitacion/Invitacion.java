package com.dappunq.model.invitacion;

import com.dappunq.model.EmailNormalizer;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class Invitacion {
    private Long id;
    private final Long invitadorId;
    private final String emailNormalizado;
    private EstadoInvitacion estado;
    private final LocalDateTime fechaCreacion;
    private LocalDateTime fechaEnvio;
    private Long invitadoId;

    public Invitacion(Long id, Long invitadorId, String emailNormalizado,
                      EstadoInvitacion estado, LocalDateTime fechaCreacion,
                      LocalDateTime fechaEnvio, Long invitadoId) {
        if (invitadorId == null || invitadorId <= 0) {
            throw new IllegalArgumentException("El invitador es obligatorio");
        }
        this.id = id;
        this.invitadorId = invitadorId;
        this.emailNormalizado = EmailNormalizer.normalize(emailNormalizado);
        this.estado = estado == null ? EstadoInvitacion.PENDIENTE_ENVIO : estado;
        this.fechaCreacion = fechaCreacion == null ? LocalDateTime.now(ZoneOffset.UTC) : fechaCreacion;
        this.fechaEnvio = fechaEnvio;
        this.invitadoId = invitadoId;
    }

    public void marcarEnviada(LocalDateTime fecha) {
        if (estado != EstadoInvitacion.PENDIENTE_ENVIO) {
            throw new IllegalStateException("Solo una invitación pendiente puede marcarse como enviada");
        }
        estado = EstadoInvitacion.ENVIADA;
        fechaEnvio = fecha == null ? LocalDateTime.now(ZoneOffset.UTC) : fecha;
    }

    public void marcarFallida() {
        if (estado != EstadoInvitacion.PENDIENTE_ENVIO) {
            throw new IllegalStateException("Solo una invitación pendiente puede marcarse como fallida");
        }
        estado = EstadoInvitacion.FALLIDA;
    }

    public void aceptar(Long invitadoId) {
        if (estado != EstadoInvitacion.ENVIADA) {
            throw new IllegalStateException("Solo una invitación enviada puede ser aceptada");
        }
        if (invitadoId == null || invitadoId <= 0) {
            throw new IllegalArgumentException("La cuenta invitada es obligatoria");
        }
        if (this.invitadoId != null) {
            throw new IllegalStateException("La invitación ya fue atribuida");
        }
        this.invitadoId = invitadoId;
        estado = EstadoInvitacion.ACEPTADA;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getInvitadorId() { return invitadorId; }
    public String getEmailNormalizado() { return emailNormalizado; }
    public EstadoInvitacion getEstado() { return estado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public LocalDateTime getFechaEnvio() { return fechaEnvio; }
    public Long getInvitadoId() { return invitadoId; }
}
