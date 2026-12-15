package com.dappunq.integration;

import com.dappunq.model.valuation.Holding;
import com.dappunq.model.valuation.Metric;
import com.dappunq.model.valuation.StrategyStatus;
import com.dappunq.model.valuation.StrategyType;
import com.dappunq.persistence.HoldingRepository;
import com.dappunq.persistence.JpaUserEntityRepository;
import com.dappunq.persistence.LeagueRepository;
import com.dappunq.persistence.PlayerRepository;
import com.dappunq.persistence.StrategyConfigRepository;
import com.dappunq.persistence.TeamRepository;
import com.dappunq.persistence.ValuationPersistenceMapper;
import com.dappunq.persistence.entities.HoldingEntity;
import com.dappunq.persistence.entities.LeagueEntity;
import com.dappunq.persistence.entities.PlayerEntity;
import com.dappunq.persistence.entities.StrategyConfigEntity;
import com.dappunq.persistence.entities.TeamEntity;
import com.dappunq.persistence.entities.UserEntity;
import com.dappunq.service.AuthService;
import com.dappunq.service.HoldingsValuationService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.dappunq.config.TestcontainersConfig.POSTGRES_IMAGE;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class HoldingsValuationServiceTest {

    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(POSTGRES_IMAGE);

    @Autowired private HoldingsValuationService service;
    @Autowired private HoldingRepository holdings;
    @Autowired private AuthService authService;
    @Autowired private JpaUserEntityRepository users;
    @Autowired private StrategyConfigRepository strategies;
    @Autowired private PlayerRepository players;
    @Autowired private TeamRepository teams;
    @Autowired private LeagueRepository leagues;
    @Autowired private ValuationPersistenceMapper mapper;

    private UserEntity user;
    private UserEntity otherUser;
    private UserEntity emptyUser;
    private PlayerEntity firstPlayer;
    private PlayerEntity secondPlayer;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        postgres.start();
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
    }

    @BeforeEach
    void setUp() {
        clean();
        user = userWithStrategy("holdings_owner");
        otherUser = userWithStrategy("other_owner");
        emptyUser = userWithStrategy("empty_owner");

        TeamEntity team = teams.save(new TeamEntity(1L, "Test Team"));
        LeagueEntity league = leagues.save(new LeagueEntity(1L, "Test League", "Test Region"));
        firstPlayer = players.save(new PlayerEntity(1L, "First Player", team, league, 25, 180, 75,
                "Forward", 10, 900, 5, 2, 1, 0, 1.5f, 85f, 3f, 1));
        secondPlayer = players.save(new PlayerEntity(2L, "Second Player", team, league, 27, 185, 80,
                "Midfielder", 12, 1000, 3, 4, 0, 0, 2.0f, 90f, 2f, 2));
        holdings.save(new HoldingEntity(user, firstPlayer, 10, new BigDecimal("2.50")));
        holdings.save(new HoldingEntity(user, secondPlayer, 3, new BigDecimal("12.00")));
        holdings.save(new HoldingEntity(otherUser, firstPlayer, 7, new BigDecimal("5.00")));
    }

    @AfterEach
    void tearDown() {
        clean();
    }

    @Test
    void list() {
        List<Holding> result = service.list(user.getId());

        assertEquals(2, result.size());
        assertEquals(Set.of(firstPlayer.getId(), secondPlayer.getId()),
                result.stream().map(Holding::getJugadorId).collect(Collectors.toSet()));
        assertTrue(result.stream().allMatch(holding -> holding.getUsuarioId().equals(user.getId())));

        Holding firstHolding = result.stream()
                .filter(holding -> holding.getJugadorId().equals(firstPlayer.getId()))
                .findFirst()
                .orElseThrow();
        assertEquals(10, firstHolding.getTokens());
        assertEquals(new BigDecimal("2.50"), firstHolding.getValorUnitario());
        assertEquals(new BigDecimal("25.00"), firstHolding.getValorTotal());

        Holding secondHolding = result.stream()
                .filter(holding -> holding.getJugadorId().equals(secondPlayer.getId()))
                .findFirst()
                .orElseThrow();
        assertEquals(3, secondHolding.getTokens());
        assertEquals(new BigDecimal("12.00"), secondHolding.getValorUnitario());
        assertEquals(new BigDecimal("36.00"), secondHolding.getValorTotal());
    }

    @Test
    void totalTenencias() {
        BigDecimal valorActualUser = service.valorActual(user.getId());
        BigDecimal valorActualOtherUser = service.valorActual(otherUser.getId());
        BigDecimal valorActualEmptyUser = service.valorActual(emptyUser.getId());
        assertEquals(0, valorActualUser.compareTo(new BigDecimal("61.00")));
        assertEquals(0, valorActualOtherUser.compareTo(new BigDecimal("35.00")));
        assertEquals(0, valorActualEmptyUser.compareTo(BigDecimal.ZERO));
    }

    private UserEntity userWithStrategy(String name) {
        authService.register(name, name + "@example.com", "password");
        UserEntity userWithStrategy = users.findByNombreIgnoreCase(name).orElseThrow();
        Map<Metric, BigDecimal> weights = new EnumMap<>(Metric.class);
        weights.put(Metric.GOALS, BigDecimal.valueOf(30));
        weights.put(Metric.ASSISTS, BigDecimal.valueOf(25));
        weights.put(Metric.PASS_SUCCESS_PERCENTAGE, BigDecimal.valueOf(15));
        weights.put(Metric.AERIALS_WON, BigDecimal.valueOf(15));
        weights.put(Metric.TIMES_MAN_OF_THE_MATCH, BigDecimal.valueOf(15));
        strategies.save(new StrategyConfigEntity(userWithStrategy, StrategyType.ESTRATEGIA_A, mapper.write(weights),
                StrategyStatus.ACTUAL, Instant.now()));
        return userWithStrategy;
    }

    private void clean() {
        holdings.deleteAll();
        strategies.deleteAll();
        players.deleteAll();
        teams.deleteAll();
        leagues.deleteAll();
        users.deleteAll();
    }
}
