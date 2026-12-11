package com.dappunq.persistence.invitacion;

import com.dappunq.model.invitacion.EstadoBeneficio;
import com.dappunq.persistence.entities.BeneficioCompraEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JpaBeneficioCompraEntityRepository extends JpaRepository<BeneficioCompraEntity, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BeneficioCompraEntity b where b.usuarioId = :usuarioId and b.estado = :estado order by b.fechaDisponible asc, b.id asc")
    List<BeneficioCompraEntity> findAvailableForUpdate(@Param("usuarioId") Long usuarioId,
                                                       @Param("estado") EstadoBeneficio estado);
}
