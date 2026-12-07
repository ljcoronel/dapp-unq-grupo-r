package com.dappunq.persistence.invitacion;

import com.dappunq.model.invitacion.BeneficioCompra;

import java.util.Optional;

public interface BenefitRepository {
    BeneficioCompra save(BeneficioCompra benefit);
    Optional<BeneficioCompra> findOldestAvailableForUpdate(Long usuarioId);
}
