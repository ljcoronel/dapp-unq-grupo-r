package com.dappunq.e2e;

import com.dappunq.controller.PlayerControllerRest;
import com.dappunq.controller.mapper.RankingDtoMapper;
import com.dappunq.controller.mapper.ValuationDtoMapper;
import com.dappunq.dto.LeagueResponse;
import com.dappunq.dto.PlayerResponse;
import com.dappunq.dto.TeamResponse;
import com.dappunq.dto.valuation.ValuationResponse;
import com.dappunq.exception.CatalogUnavailableException;
import com.dappunq.exception.InvalidPlayerIdException;
import com.dappunq.exception.PlayerNotFoundException;
import com.dappunq.model.valuation.ExecutionType;
import com.dappunq.model.valuation.StrategyType;
import com.dappunq.model.valuation.Valuation;
import com.dappunq.service.PlayerServiceImpl;
import com.dappunq.service.RankingService;
import com.dappunq.service.ValuationService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PlayerControllerE2ETest {

    @Test
    void returnsFlatPlayerListWithTeamAndLeagueData() throws Exception {
        var playerService = mock(PlayerServiceImpl.class);
        var valuationService = mock(ValuationService.class);
        var mapper = mock(ValuationDtoMapper.class);
        var rankingService = mock(RankingService.class);
        var rankingMapper = mock(RankingDtoMapper.class);
        var mockMvc = MockMvcBuilders.standaloneSetup(new PlayerControllerRest(playerService, valuationService, mapper, rankingService, rankingMapper))
            .setControllerAdvice(new com.dappunq.exception.GlobalExceptionHandler())
            .build();

        var first = new PlayerResponse(
            1L,
            7L,
            "Jugador",
            new TeamResponse(12L, "Equipo"),
            new LeagueResponse("PL", "Premier League", "Inglaterra"),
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
        var second = new PlayerResponse(
            2L, 42L,
            "Jugador 2",
            new TeamResponse(16L, "Equipo 2"),
            new LeagueResponse("SA", "Serie A", "Italia"),
            27,
            182,
            78,
            "Mediocampista",
            20,
            1500,
            5,
            4,
            0,
            1,
            1.2f,
            76.0f,
            2.0f,
            0
        );

        when(playerService.getAll()).thenReturn(List.of(first, second));

        mockMvc.perform(get("/players"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].externalId").value(7))
            .andExpect(jsonPath("$[0].name").value("Jugador"))
            .andExpect(jsonPath("$[0].team.externalId").value(12))
            .andExpect(jsonPath("$[0].team.name").value("Equipo"))
            .andExpect(jsonPath("$[0].league.codigo").value("PL"))
            .andExpect(jsonPath("$[0].league.nombre").value("Premier League"))
            .andExpect(jsonPath("$[0].goals").value(3))
            .andExpect(jsonPath("$[1].externalId").value(42))
            .andExpect(jsonPath("$[1].league.codigo").value("SA"));
    }

    @Test
    void returnsPlayersInOneFlatArrayWithoutLeagueGrouping() throws Exception {
        var playerService = mock(PlayerServiceImpl.class);
        var valuationService = mock(ValuationService.class);
        var mapper = mock(ValuationDtoMapper.class);
        var rankingService = mock(RankingService.class);
        var rankingMapper = mock(RankingDtoMapper.class);
        var mockMvc = MockMvcBuilders.standaloneSetup(new PlayerControllerRest(playerService, valuationService, mapper, rankingService, rankingMapper))
            .setControllerAdvice(new com.dappunq.exception.GlobalExceptionHandler())
            .build();
        var premierLeaguePlayer = new PlayerResponse(
            null, 7L,
            "Jugador PL",
            new TeamResponse(17L, "Equipo PL"),
            new LeagueResponse("PL", "Premier League", "Inglaterra"),
            1,
            null,
            null,
            "Delantero",
            1,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        );
        var serieAPlayer = new PlayerResponse(
            null, 42L,
            "Jugador SA",
            new TeamResponse(18L, "Equipo SA"),
            new LeagueResponse("SA", "Serie A", "Italia"),
            2,
            null,
            null,
            "Defensa",
            2,
            null,
            0,
            1,
            null,
            null,
            null,
            null,
            null,
            null
        );

        when(playerService.getAll()).thenReturn(List.of(premierLeaguePlayer, serieAPlayer));

        mockMvc.perform(get("/players"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].league.codigo").value("PL"))
            .andExpect(jsonPath("$[0].team.name").value("Equipo PL"))
            .andExpect(jsonPath("$[1].league.codigo").value("SA"))
            .andExpect(jsonPath("$[1].team.name").value("Equipo SA"));
    }

    @Test
    void serializesNullStatisticsWithoutReplacingZero() throws Exception {
        var playerService = mock(PlayerServiceImpl.class);
        var valuationService = mock(ValuationService.class);
        var mapper = mock(ValuationDtoMapper.class);
        var rankingService = mock(RankingService.class);
        var rankingMapper = mock(RankingDtoMapper.class);
        var mockMvc = MockMvcBuilders.standaloneSetup(new PlayerControllerRest(playerService, valuationService, mapper, rankingService, rankingMapper))
            .setControllerAdvice(new com.dappunq.exception.GlobalExceptionHandler())
            .build();
        when(playerService.getAll()).thenReturn(List.of(new PlayerResponse(
            null, 42L,
            "Jugador",
            new TeamResponse(99L, "Equipo"),
            new LeagueResponse("PL", "Premier League", "Inglaterra"),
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
        )));

        mockMvc.perform(get("/players"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("Jugador"))
            .andExpect(jsonPath("$[0].age").doesNotExist())
            .andExpect(jsonPath("$[0].goals").value(0))
            .andExpect(jsonPath("$[0].assists").doesNotExist())
            .andExpect(jsonPath("$[0].yellowCards").value(0));
    }

    @Test
    void returnsUnavailableCatalogErrorWithoutPartialPayload() throws Exception {
        var playerService = mock(PlayerServiceImpl.class);
        var valuationService = mock(ValuationService.class);
        var mapper = mock(ValuationDtoMapper.class);
        var rankingService = mock(RankingService.class);
        var rankingMapper = mock(RankingDtoMapper.class);
        var mockMvc = MockMvcBuilders.standaloneSetup(new PlayerControllerRest(playerService, valuationService, mapper, rankingService, rankingMapper))
            .setControllerAdvice(new com.dappunq.exception.GlobalExceptionHandler())
            .build();
        when(playerService.getAll()).thenThrow(
            new CatalogUnavailableException("fallo interno", new RuntimeException()));

        mockMvc.perform(get("/players"))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.mensaje").value("El catálogo de jugadores no está disponible"));
    }

    @Test
    void returnsPersistedPlayerIdAndFieldsWithoutAuthorization() throws Exception {
        var playerService = mock(PlayerServiceImpl.class);
        var valuationService = mock(ValuationService.class);
        var mapper = mock(ValuationDtoMapper.class);
        var rankingService = mock(RankingService.class);
        var rankingMapper = mock(RankingDtoMapper.class);
        var mockMvc = MockMvcBuilders.standaloneSetup(new PlayerControllerRest(playerService, valuationService, mapper, rankingService, rankingMapper))
            .setControllerAdvice(new com.dappunq.exception.GlobalExceptionHandler())
            .build();
        when(playerService.findPlayer(42L)).thenReturn(new PlayerResponse(
            1L, 42L,
                "Jugador",
                new TeamResponse(7L, "Equipo"),
                new LeagueResponse("PL", "Premier League", "Inglaterra"),
                10,
                180,
                75,
                "Delantero",
                12,
                800,
                3,
                1,
                0,
                2,
                1.5f,
                81.0f,
                3.2f,
                1
        ));

        mockMvc.perform(get("/players/42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.externalId").value(42))
                .andExpect(jsonPath("$.name").value("Jugador"))
                .andExpect(jsonPath("$.goals").value(3));
    }

    @Test
    void returnsNotFoundForUnknownPlayer() throws Exception {
        var playerService = mock(PlayerServiceImpl.class);
        var valuationService = mock(ValuationService.class);
        var mapper = mock(ValuationDtoMapper.class);
        var rankingService = mock(RankingService.class);
        var rankingMapper = mock(RankingDtoMapper.class);
        var mockMvc = MockMvcBuilders.standaloneSetup(new PlayerControllerRest(playerService, valuationService, mapper, rankingService, rankingMapper))
            .setControllerAdvice(new com.dappunq.exception.GlobalExceptionHandler())
            .build();        when(playerService.findPlayer(999L)).thenThrow(new PlayerNotFoundException(999L));

        mockMvc.perform(get("/players/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("No existe un jugador con el identificador 999"));
    }

    @Test
    void rejectsNonPositiveAndNonNumericIds() throws Exception {
        var playerService = mock(PlayerServiceImpl.class);
        var valuationService = mock(ValuationService.class);
        var mapper = mock(ValuationDtoMapper.class);
        var rankingService = mock(RankingService.class);
        var rankingMapper = mock(RankingDtoMapper.class);
        var mockMvc = MockMvcBuilders.standaloneSetup(new PlayerControllerRest(playerService, valuationService, mapper, rankingService, rankingMapper))
            .setControllerAdvice(new com.dappunq.exception.GlobalExceptionHandler())
            .build();
        when(playerService.findPlayer(0L)).thenThrow(
                new InvalidPlayerIdException("El identificador del jugador debe ser positivo"));

        mockMvc.perform(get("/players/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El identificador del jugador debe ser positivo"));
        mockMvc.perform(get("/players/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value(
                        "El identificador del jugador debe ser un número entero positivo"));
    }

    @Test
    void returnsAllPlayerValuationsForTheRequestedUser() throws Exception {
        var playerService = mock(PlayerServiceImpl.class);
        var valuationService = mock(ValuationService.class);
        var mapper = mock(ValuationDtoMapper.class);
        var rankingService = mock(RankingService.class);
        var rankingMapper = mock(RankingDtoMapper.class);
        var mockMvc = MockMvcBuilders.standaloneSetup(new PlayerControllerRest(
                playerService, valuationService, mapper, rankingService, rankingMapper))
            .setControllerAdvice(new com.dappunq.exception.GlobalExceptionHandler())
            .build();
        var firstValuation = new Valuation(17L, 42L, new BigDecimal("10.50"),
                StrategyType.ESTRATEGIA_A, Instant.parse("2025-01-01T10:00:00Z"), ExecutionType.MANUAL);
        var secondValuation = new Valuation(17L, 42L, new BigDecimal("12.75"),
                StrategyType.ESTRATEGIA_B, Instant.parse("2025-01-08T10:00:00Z"), ExecutionType.DOMINICAL);
        when(valuationService.getAllValuationsForPlayer(17L, 42L))
                .thenReturn(List.of(firstValuation, secondValuation));
        when(mapper.toResponse(firstValuation)).thenReturn(new ValuationResponse(
                17L, 42L, new BigDecimal("10.50"), StrategyType.ESTRATEGIA_A,
                Instant.parse("2025-01-01T10:00:00Z"), ExecutionType.MANUAL));
        when(mapper.toResponse(secondValuation)).thenReturn(new ValuationResponse(
                17L, 42L, new BigDecimal("12.75"), StrategyType.ESTRATEGIA_B,
                Instant.parse("2025-01-08T10:00:00Z"), ExecutionType.DOMINICAL));

        mockMvc.perform(get("/players/42/quotes/17"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].usuarioId").value(17))
                .andExpect(jsonPath("$[0].jugadorId").value(42))
                .andExpect(jsonPath("$[0].valorUnitario").value(10.50))
                .andExpect(jsonPath("$[0].tipoEstrategia").value("ESTRATEGIA_A"))
                .andExpect(jsonPath("$[0].tipoEjecucion").value("MANUAL"))
                .andExpect(jsonPath("$[1].valorUnitario").value(12.75))
                .andExpect(jsonPath("$[1].tipoEstrategia").value("ESTRATEGIA_B"));

        verify(valuationService).getAllValuationsForPlayer(17L, 42L);
    }

    @Test
    void returnsAnEmptyArrayWhenPlayerHasNoValuationsForTheUser() throws Exception {
        var playerService = mock(PlayerServiceImpl.class);
        var valuationService = mock(ValuationService.class);
        var mapper = mock(ValuationDtoMapper.class);
        var rankingService = mock(RankingService.class);
        var rankingMapper = mock(RankingDtoMapper.class);
        var mockMvc = MockMvcBuilders.standaloneSetup(new PlayerControllerRest(
                playerService, valuationService, mapper, rankingService, rankingMapper))
            .setControllerAdvice(new com.dappunq.exception.GlobalExceptionHandler())
            .build();
        when(valuationService.getAllValuationsForPlayer(17L, 42L)).thenReturn(List.of());

        mockMvc.perform(get("/players/42/quotes/17"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void returnsClosestValuationAndParsesIsoDateQueryParameter() throws Exception {
        var playerService = mock(PlayerServiceImpl.class);
        var valuationService = mock(ValuationService.class);
        var mapper = mock(ValuationDtoMapper.class);
        var rankingService = mock(RankingService.class);
        var rankingMapper = mock(RankingDtoMapper.class);
        var mockMvc = MockMvcBuilders.standaloneSetup(new PlayerControllerRest(
                playerService, valuationService, mapper, rankingService, rankingMapper))
            .setControllerAdvice(new com.dappunq.exception.GlobalExceptionHandler())
            .build();
        var requestedDate = Instant.parse("2025-01-04T10:00:00Z");
        var valuation = new Valuation(17L, 42L, new BigDecimal("11.25"),
                StrategyType.ESTRATEGIA_A, Instant.parse("2025-01-03T10:00:00Z"), ExecutionType.MANUAL);
        when(valuationService.getClosestValuation(17L, 42L, requestedDate)).thenReturn(valuation);
        when(mapper.toResponse(valuation)).thenReturn(new ValuationResponse(
                17L, 42L, new BigDecimal("11.25"), StrategyType.ESTRATEGIA_A,
                Instant.parse("2025-01-03T10:00:00Z"), ExecutionType.MANUAL));

        mockMvc.perform(get("/players/42/quotes/17/closest")
                        .param("date", "2025-01-04T10:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioId").value(17))
                .andExpect(jsonPath("$.jugadorId").value(42))
                .andExpect(jsonPath("$.valorUnitario").value(11.25))
                .andExpect(jsonPath("$.tipoEstrategia").value("ESTRATEGIA_A"))
                .andExpect(jsonPath("$.tipoEjecucion").value("MANUAL"));

        verify(valuationService).getClosestValuation(eq(17L), eq(42L), eq(requestedDate));
    }

    @Test
    void returnsCurrentValuationForTheRequestedUserAndPlayer() throws Exception {
        var playerService = mock(PlayerServiceImpl.class);
        var valuationService = mock(ValuationService.class);
        var mapper = mock(ValuationDtoMapper.class);
        var rankingService = mock(RankingService.class);
        var rankingMapper = mock(RankingDtoMapper.class);
        var mockMvc = MockMvcBuilders.standaloneSetup(new PlayerControllerRest(
                playerService, valuationService, mapper, rankingService, rankingMapper))
            .setControllerAdvice(new com.dappunq.exception.GlobalExceptionHandler())
            .build();
        var valuation = new Valuation(17L, 42L, new BigDecimal("25.00"),
                StrategyType.ESTRATEGIA_B, Instant.parse("2025-01-08T10:00:00Z"), ExecutionType.DOMINICAL);
        when(valuationService.getCurrentValuation(17L, 42L)).thenReturn(valuation);
        when(mapper.toResponse(valuation)).thenReturn(new ValuationResponse(
                17L, 42L, new BigDecimal("25.00"), StrategyType.ESTRATEGIA_B,
                Instant.parse("2025-01-08T10:00:00Z"), ExecutionType.DOMINICAL));

        mockMvc.perform(get("/players/42/quotes/17/current"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioId").value(17))
                .andExpect(jsonPath("$.jugadorId").value(42))
                .andExpect(jsonPath("$.valorUnitario").value(25.00))
                .andExpect(jsonPath("$.tipoEstrategia").value("ESTRATEGIA_B"))
                .andExpect(jsonPath("$.tipoEjecucion").value("DOMINICAL"));

        verify(valuationService).getCurrentValuation(17L, 42L);
    }
}
