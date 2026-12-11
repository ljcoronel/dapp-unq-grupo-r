package com.dappunq.persistence.invitacion;

import com.dappunq.model.invitacion.BeneficioCompra;
import com.dappunq.model.invitacion.EstadoBeneficio;
import com.dappunq.persistence.entities.BeneficioCompraEntity;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class BenefitRepositoryImpl implements BenefitRepository {
    private final JpaBeneficioCompraEntityRepository jpaRepository;
    private final BeneficioCompraMapper mapper;

    public BenefitRepositoryImpl(JpaBeneficioCompraEntityRepository jpaRepository,
                                 BeneficioCompraMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public BeneficioCompra save(BeneficioCompra benefit) {
        BeneficioCompraEntity saved = jpaRepository.save(mapper.toEntity(benefit));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<BeneficioCompra> findOldestAvailableForUpdate(Long usuarioId) {
        return jpaRepository.findAvailableForUpdate(usuarioId, EstadoBeneficio.DISPONIBLE)
                .stream()
                .findFirst()
                .map(mapper::toDomain);
    }
}
