package com.dappunq.persistence.invitacion;

import com.dappunq.model.invitacion.EstadoInvitacion;
import com.dappunq.model.invitacion.Invitacion;
import com.dappunq.persistence.entities.InvitacionEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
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
        InvitacionEntity entity = mapper.toEntity(invitacion);
        InvitacionEntity saved = jpaRepository.save(entity);
        Invitacion domain = mapper.toDomain(saved);
        invitacion.setId(saved.getId());
        return domain;
    }

    @Override
    public List<Invitacion> findAllByInvitadorId(Long invitadorId) {
        return jpaRepository.findAllByInvitadorId(invitadorId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Invitacion> findByEmail(String emailNormalizado) {
        return jpaRepository.findByEmailNormalizado(emailNormalizado).map(mapper::toDomain);
    }

    @Override
    public Optional<Invitacion> findSentByEmail(String emailNormalizado) {
        return jpaRepository.findByEmailNormalizadoAndEstado(emailNormalizado, EstadoInvitacion.ENVIADA)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Invitacion> findAcceptedByInvitadoId(Long invitadoId) {
        if (invitadoId == null) return Optional.empty();
        return jpaRepository.findByInvitadoIdAndEstado(invitadoId, EstadoInvitacion.ACEPTADA)
                .map(mapper::toDomain);
    }
}
