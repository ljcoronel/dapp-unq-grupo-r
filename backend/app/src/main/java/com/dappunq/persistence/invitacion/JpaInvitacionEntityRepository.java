package com.dappunq.persistence.invitacion;

import com.dappunq.model.invitacion.EstadoInvitacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaInvitacionEntityRepository extends JpaRepository<InvitacionEntity, Long> {
    Optional<InvitacionEntity> findByEmailNormalizado(String emailNormalizado);
    Optional<InvitacionEntity> findByEmailNormalizadoAndEstado(String emailNormalizado, EstadoInvitacion estado);
    Optional<InvitacionEntity> findByInvitadoIdAndEstado(Long invitadoId, EstadoInvitacion estado);
}
