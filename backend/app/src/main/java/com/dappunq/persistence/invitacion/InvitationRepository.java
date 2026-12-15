package com.dappunq.persistence.invitacion;

import com.dappunq.model.invitacion.Invitacion;

import java.util.List;
import java.util.Optional;

public interface InvitationRepository {
    Invitacion save(Invitacion invitacion);
    List<Invitacion> findAllByInvitadorId(Long invitadorId);
    Optional<Invitacion> findByEmail(String emailNormalizado);
    Optional<Invitacion> findSentByEmail(String emailNormalizado);
    Optional<Invitacion> findAcceptedByInvitadoId(Long invitadoId);
}
