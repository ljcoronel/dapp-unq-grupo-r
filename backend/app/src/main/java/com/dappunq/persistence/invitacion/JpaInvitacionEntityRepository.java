package com.dappunq.persistence.invitacion;

import com.dappunq.model.invitacion.EstadoInvitacion;
import com.dappunq.persistence.entities.InvitacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JpaInvitacionEntityRepository extends JpaRepository<InvitacionEntity, Long> {
    List<InvitacionEntity> findAllByInvitadorId(Long invitadorId);
    Optional<InvitacionEntity> findByEmailNormalizado(String emailNormalizado);
    Optional<InvitacionEntity> findByEmailNormalizadoAndEstado(String emailNormalizado, EstadoInvitacion estado);
    Optional<InvitacionEntity> findByInvitadoIdAndEstado(Long invitadoId, EstadoInvitacion estado);
}
