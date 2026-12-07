package com.dappunq.persistence.invitacion;

import com.dappunq.model.invitacion.Invitacion;

import java.util.Optional;

public interface InvitationRepository {
    Invitacion save(Invitacion invitacion);
    Optional<Invitacion> findByEmail(String emailNormalizado);
    Optional<Invitacion> findSentByEmail(String emailNormalizado);
    Optional<Invitacion> findAcceptedByInvitadoId(Long invitadoId);
}
