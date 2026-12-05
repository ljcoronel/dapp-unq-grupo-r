package com.dappunq.persistence.invitacion;

import com.dappunq.model.invitacion.EmailNormalizado;
import com.dappunq.model.invitacion.Invitacion;

import java.util.Optional;

public interface InvitationRepository {
    Invitacion save(Invitacion invitacion);
    Optional<Invitacion> findByEmail(EmailNormalizado email);
    Optional<Invitacion> findSentByEmail(EmailNormalizado email);
    Optional<Invitacion> findAcceptedByInvitadoId(Long invitadoId);
}
