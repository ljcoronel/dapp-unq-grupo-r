package com.dappunq.persistence.invitacion;

import com.dappunq.model.invitacion.BeneficioCompra;
import com.dappunq.persistence.entities.BeneficioCompraEntity;
import org.springframework.stereotype.Component;

@Component
public class BeneficioCompraMapper {
    public BeneficioCompra toDomain(BeneficioCompraEntity entity) {
        if (entity == null) return null;
        return new BeneficioCompra(entity.getId(), entity.getInvitacionId(), entity.getUsuarioId(),
                entity.getTipo(), entity.getEstado(), entity.getFechaDisponible(), entity.getOrdenConsumoId());
    }

    public BeneficioCompraEntity toEntity(BeneficioCompra benefit) {
        if (benefit == null) return null;
        return new BeneficioCompraEntity(benefit.getId(), benefit.getInvitacionId(), benefit.getUsuarioId(),
                benefit.getTipo(), benefit.getEstado(), benefit.getFechaDisponible(), benefit.getOrdenConsumoId());
    }
}
