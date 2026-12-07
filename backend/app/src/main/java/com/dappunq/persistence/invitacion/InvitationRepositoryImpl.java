package com.dappunq.persistence.invitacion;

import com.dappunq.model.invitacion.EmailNormalizado;
import com.dappunq.model.invitacion.EstadoInvitacion;
import com.dappunq.model.invitacion.Invitacion;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class InvitationRepositoryImpl implements InvitationRepository {
    private final JpaInvitacionEntityRepository jpaRepository;
    private final InvitacionMapper mapper;

    public InvitationRepositoryImpl(JpaInvitacionEntityRepository jpaRepository, InvitacionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Invitacion save(Invitacion invitacion) {
        if (invitacion == null) {
            throw new IllegalArgumentException("No se puede guardar null");
        }
        InvitacionEntity entity = mapper.toEntity(invitacion);
        InvitacionEntity saved = jpaRepository.save(entity);
        Invitacion domain = mapper.toDomain(saved);
        invitacion.setId(domain.getId());
        return domain;
    }

    @Override
    public Optional<Invitacion> findByEmail(EmailNormalizado email) {
        return jpaRepository.findByEmailNormalizado(email.valor()).map(mapper::toDomain);
    }

    @Override
    public Optional<Invitacion> findSentByEmail(EmailNormalizado email) {
        return jpaRepository.findByEmailNormalizadoAndEstado(email.valor(), EstadoInvitacion.ENVIADA)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Invitacion> findAcceptedByInvitadoId(Long invitadoId) {
        if (invitadoId == null) return Optional.empty();
        return jpaRepository.findByInvitadoIdAndEstado(invitadoId, EstadoInvitacion.ACEPTADA)
                .map(mapper::toDomain);
    }
}
