package com.dappunq.service;

import com.dappunq.dto.LeagueResponse;
import com.dappunq.dto.PlayerResponse;
import com.dappunq.dto.TeamResponse;
import com.dappunq.exception.InvalidPlayerIdException;
import com.dappunq.exception.PlayerNotFoundException;
import com.dappunq.exception.CatalogUnavailableException;
import com.dappunq.model.catalogo.FiltrosCatalogo;
import com.dappunq.model.catalogo.JugadorCatalogo;
import com.dappunq.model.catalogo.PaginaCatalogo;
import com.dappunq.persistence.entities.PlayerEntity;
import com.dappunq.persistence.PlayerRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlayerServiceImpl implements PlayerService {

    private final PlayerRepository playerRepository;

    public PlayerServiceImpl(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @Transactional
    public List<PlayerResponse> getAll() {
        return playerRepository.findAll().stream()
                    .map(this::toResponse)
                    .toList();
    }

    @Transactional
    public PlayerResponse findPlayer(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidPlayerIdException("El identificador del jugador debe ser positivo");
        }
        PlayerEntity entity = playerRepository.findByExternalId(id)
                .orElseThrow(() -> new PlayerNotFoundException(id));
        return toResponse(entity);
    }

    @Transactional(readOnly = true)
    public PaginaCatalogo consultar(FiltrosCatalogo filtros) {
        if (filtros == null) {
            filtros = new FiltrosCatalogo((Long) null, null, null, 1, 20);
        }
        PageRequest pageable = PageRequest.of(
                filtros.pagina() - 1,
                filtros.limite(),
                Sort.by(Sort.Order.asc("name"), Sort.Order.asc("id")));
        try {
            Page<PlayerEntity> pagina = playerRepository.findAll(
                    PlayerRepository.conFiltros(filtros), pageable);
            var items = pagina.getContent().stream()
                    .map(this::toCatalogo)
                    .toList();
            return new PaginaCatalogo(
                    items,
                    filtros.pagina(),
                    filtros.limite(),
                    pagina.getTotalElements(),
                    pagina.getTotalPages());
        } catch (DataAccessException ex) {
            throw new CatalogUnavailableException("No se pudo consultar el catálogo de jugadores", ex);
        }
    }

    private JugadorCatalogo toCatalogo(PlayerEntity entity) {
        return new JugadorCatalogo(
                entity.getId(),
                entity.getExternalId(),
                entity.getName(),
                entity.getTeam() == null ? null : entity.getTeam().getExternalId(),
                entity.getTeam() == null ? null : entity.getTeam().getName(),
                entity.getLeague() == null ? null : String.valueOf(entity.getLeague().getExternalId()),
                entity.getLeague() == null ? null : entity.getLeague().getName(),
                entity.getLeague() == null ? null : entity.getLeague().getCountry(),
                entity.getAge(),
                entity.getHeightCM(),
                entity.getWeightKG(),
                entity.getPosition(),
                entity.getAppearances(),
                entity.getMinutesPlayed(),
                entity.getGoals(),
                entity.getAssists(),
                entity.getYellowCards(),
                entity.getRedCards(),
                entity.getAvgShotsPerGame(),
                entity.getPassSuccessPercentage(),
                entity.getAerialsWon(),
                entity.getTimesManOfTheMatch());
    }

    private PlayerResponse toResponse(PlayerEntity entity) {
        return new PlayerResponse(
                entity.getId(),
                entity.getExternalId(),
                entity.getName(),
                TeamResponse.from(entity.getTeam()),
                entity.getLeague() != null ? LeagueResponse.from(entity.getLeague()) : null,
                entity.getAge(),
                entity.getHeightCM(),
                entity.getWeightKG(),
                entity.getPosition(),
                entity.getAppearances(),
                entity.getMinutesPlayed(),
                entity.getGoals(),
                entity.getAssists(),
                entity.getYellowCards(),
                entity.getRedCards(),
                entity.getAvgShotsPerGame(),
                entity.getPassSuccessPercentage(),
                entity.getAerialsWon(),
                entity.getTimesManOfTheMatch()
        );
    }
}
