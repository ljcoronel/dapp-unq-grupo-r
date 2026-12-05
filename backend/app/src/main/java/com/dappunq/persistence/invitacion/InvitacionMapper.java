package com.dappunq.persistence.invitacion;

import com.dappunq.model.invitacion.EmailNormalizado;
import com.dappunq.model.invitacion.Invitacion;
import org.springframework.stereotype.Component;

@Component
public class InvitacionMapper {
    public Invitacion toDomain(InvitacionEntity entity) {
        if (entity == null) return null;
        return new Invitacion(entity.getId(), entity.getInvitadorId(), entity.getEmailOriginal(),
                EmailNormalizado.normalizar(entity.getEmailNormalizado()), entity.getEstado(),
                entity.getFechaCreacion(), entity.getFechaEnvio(), entity.getInvitadoId());
    }

    public InvitacionEntity toEntity(Invitacion invitation) {
        if (invitation == null) return null;
        return new InvitacionEntity(invitation.getId(), invitation.getInvitadorId(),
                invitation.getEmailOriginal(), invitation.getEmailNormalizado().valor(),
                invitation.getEstado(), invitation.getFechaCreacion(),
                invitation.getFechaEnvio(), invitation.getInvitadoId());
    }
}
