package com.dappunq.service;

import com.dappunq.dto.PlayerResponse;
import com.dappunq.exception.InvalidPlayerIdException;
import com.dappunq.model.catalogo.FiltrosCatalogo;
import com.dappunq.persistence.entities.LeagueEntity;
import com.dappunq.persistence.entities.PlayerEntity;
import com.dappunq.persistence.PlayerRepository;
import com.dappunq.persistence.entities.TeamEntity;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

class PlayerServiceImplTest {
    @Test
    void findCatalogMapsEveryEntityToFlatPlayerResponse() {
        var repository = mock(PlayerRepository.class);
        var service = new PlayerServiceImpl(repository);
        var team = new TeamEntity(11L, "Equipo");
        var league = new LeagueEntity(22L, "Premier League", "Inglaterra");
        var entity = new PlayerEntity(
                7L,
                "Jugador",
                team,
                league,
                24,
                180,
                75,
                "Delantero",
                12,
                900,
                3,
                2,
                1,
                0,
                2.5f,
                81.5f,
                4.1f,
                1
        );
        when(repository.findAll()).thenReturn(List.of(entity));

        List<PlayerResponse> result = service.getAll();

        assertEquals(1, result.size());
        assertEquals(7L, result.getFirst().externalId());
        assertEquals("Jugador", result.getFirst().name());
        assertNotNull(result.getFirst().team());
        assertEquals("Equipo", result.getFirst().team().name());
        assertEquals("22", result.getFirst().league().codigo());
        assertEquals(3, result.getFirst().goals());
        verify(repository).findAll();
    }

    @Test
    void findCatalogReturnsEmptyListWhenRepositoryIsEmpty() {
        var repository = mock(PlayerRepository.class);
        var service = new PlayerServiceImpl(repository);
        when(repository.findAll()).thenReturn(List.of());

        var result = service.getAll();

        assertTrue(result.isEmpty());
        verify(repository).findAll();
    }

    @Test
    void findCatalogPreservesNullsAndZeros() {
        var repository = mock(PlayerRepository.class);
        var service = new PlayerServiceImpl(repository);
        var team = new TeamEntity(13L, "Equipo Nulls");
        var league = new LeagueEntity(7L, "LaLiga", "España");
        var entity = new PlayerEntity(
                99L,
                "Jugador con nulos",
                team,
                league,
                null,
                null,
                null,
                null,
                null,
                null,
                0,
                null,
                0,
                null,
                null,
                null,
                null,
                null
        );
        when(repository.findAll()).thenReturn(List.of(entity));

        PlayerResponse response = service.getAll().getFirst();

        assertNull(response.age());
        assertNull(response.assists());
        assertEquals(0, response.goals());
        assertEquals(0, response.yellowCards());
    }

    @Test
    void findPlayerUsesExternalIdAndRejectsInvalidIds() {
        var repository = mock(PlayerRepository.class);
        var service = new PlayerServiceImpl(repository);
        var team = new TeamEntity(33L, "Equipo");
        var league = new LeagueEntity(21L, "Bundesliga", "Alemania");
        var entity = new PlayerEntity(
                42L,
                "Jugador 42",
                team,
                league,
                29,
                186,
                80,
                "Pivote",
                18,
                1400,
                7,
                5,
                2,
                1,
                1.0f,
                88.0f,
                5.5f,
                2
        );
        when(repository.findByExternalId(42L)).thenReturn(java.util.Optional.of(entity));

        PlayerResponse response = service.findPlayer(42L);

        assertEquals(42L, response.externalId());
        assertEquals("Jugador 42", response.name());
        assertEquals("Pivote", response.position());

        assertThrows(InvalidPlayerIdException.class, () -> service.findPlayer(0L));
        assertThrows(InvalidPlayerIdException.class, () -> service.findPlayer(null));
    }

    @Test
    void consultarAplicaPaginacionConteoYOrdenEstable() {
        var repository = mock(PlayerRepository.class);
        var service = new PlayerServiceImpl(repository);
        var team = new TeamEntity(10L, "Equipo");
        var league = new LeagueEntity(2L, "Liga", "Pais");
        var entity = new PlayerEntity(7L, "Jugador", team, league, 24, 180, 75,
                "Forward", 12, 900, 3, 2, 1, 0, 2.5f, 81.5f, 4.1f, 1);
        entity.setId(1L);
        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(entity), org.springframework.data.domain.PageRequest.of(0, 20), 21));

        var pagina = service.consultar(new FiltrosCatalogo((Long) null, null, "  FORWARD ", 1, 20));

        assertEquals(21, pagina.totalElements());
        assertEquals(2, pagina.totalPages());
        assertEquals(1, pagina.items().size());
        assertEquals("Forward", pagina.items().getFirst().position());
    }

    @Test
    void filtrosCatalogoRechazanValoresInvalidosYNormalizanPosicion() {
        assertThrows(IllegalArgumentException.class,
                () -> new FiltrosCatalogo("league-invalida", null, null, 1, 20));
        assertThrows(IllegalArgumentException.class,
                () -> new FiltrosCatalogo((Long) null, 0L, null, 1, 20));
        assertThrows(IllegalArgumentException.class,
                () -> new FiltrosCatalogo((Long) null, null, null, 0, 20));
        assertThrows(IllegalArgumentException.class,
                () -> new FiltrosCatalogo((Long) null, null, null, 1, 101));

        var filtros = new FiltrosCatalogo((Long) null, null, "  Forward  ", 1, 20);
        assertEquals("forward", filtros.position());
    }
}
