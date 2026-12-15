package com.dappunq.persistence;

import com.dappunq.persistence.entities.PlayerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.LockModeType;
import com.dappunq.model.catalogo.FiltrosCatalogo;
import java.util.Locale;
import java.util.ArrayList;

import java.util.List;
import java.util.Optional;
import java.util.Collection;
import java.util.List;

public interface PlayerRepository extends JpaRepository<PlayerEntity, Long>, JpaSpecificationExecutor<PlayerEntity> {
    Optional<PlayerEntity> findByExternalId(Long externalId);

    List<PlayerEntity> findByExternalIdIn(Collection<Long> externalIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PlayerEntity p where p.id = :id")
    Optional<PlayerEntity> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"team", "league"})
    Page<PlayerEntity> findAll(Specification<PlayerEntity> specification, Pageable pageable);

    static Specification<PlayerEntity> conFiltros(FiltrosCatalogo filtros) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filtros.league() != null) {
                Join<Object, Object> league = root.join("league");
                predicates.add(builder.equal(league.get("externalId"), filtros.league()));
            }
            if (filtros.team() != null) {
                Join<Object, Object> team = root.join("team");
                predicates.add(builder.equal(team.get("externalId"), filtros.team()));
            }
            if (filtros.position() != null) {
                predicates.add(builder.equal(
                        builder.lower(builder.trim(root.get("position"))),
                        filtros.position().toLowerCase(Locale.ROOT)));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
