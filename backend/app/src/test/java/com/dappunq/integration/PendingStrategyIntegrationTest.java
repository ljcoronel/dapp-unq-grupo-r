package com.dappunq.integration;

import com.dappunq.model.valuation.Metric;
import com.dappunq.model.valuation.StrategyConfig;
import com.dappunq.model.valuation.StrategyState;
import com.dappunq.model.valuation.StrategyStatus;
import com.dappunq.model.valuation.StrategyType;
import com.dappunq.persistence.JpaUserEntityRepository;
import com.dappunq.persistence.entities.StrategyConfigEntity;
import com.dappunq.persistence.StrategyConfigRepository;
import com.dappunq.persistence.entities.UserEntity;
import com.dappunq.service.StrategyConfigurationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static com.dappunq.config.TestcontainersConfig.POSTGRES_IMAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class PendingStrategyIntegrationTest {

    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(POSTGRES_IMAGE);

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        postgres.start();
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
    }

    @Autowired
    private StrategyConfigurationServiceImpl strategyService;

    @Autowired
    private StrategyConfigRepository strategyConfigRepository;

    @Autowired
    private JpaUserEntityRepository userRepository;

    private UserEntity user;

    @BeforeEach
    void setUp() {
        strategyConfigRepository.deleteAll();
        userRepository.deleteAll();

        user = userRepository.save(new UserEntity("pending_user", "pending@example.com", "password123"));
    }

    @Test
    void unicidadDePendienteYFechasDeVigencia() {
        Map<Metric, BigDecimal> weightsA = new EnumMap<>(Metric.class);
        weightsA.put(Metric.GOALS, BigDecimal.valueOf(30));
        weightsA.put(Metric.ASSISTS, BigDecimal.valueOf(25));
        weightsA.put(Metric.PASS_SUCCESS_PERCENTAGE, BigDecimal.valueOf(15));
        weightsA.put(Metric.AERIALS_WON, BigDecimal.valueOf(15));
        weightsA.put(Metric.TIMES_MAN_OF_THE_MATCH, BigDecimal.valueOf(15));

        // 1. Primera configuración -> ACTUAL
        StrategyState first = strategyService.configure(user.getId(), new StrategyConfig(StrategyType.ESTRATEGIA_A, weightsA));
        assertEquals(StrategyStatus.ACTUAL, first.getEstadoActual());
        assertNotNull(first.getVigenteDesdeActual());

        Map<Metric, BigDecimal> weightsB = new EnumMap<>(Metric.class);
        weightsB.put(Metric.PASS_SUCCESS_PERCENTAGE, BigDecimal.valueOf(35));
        weightsB.put(Metric.AERIALS_WON, BigDecimal.valueOf(20));
        weightsB.put(Metric.MINUTES_PLAYED, BigDecimal.valueOf(20));
        weightsB.put(Metric.APPEARANCES, BigDecimal.valueOf(20));

        // 2. Segunda configuración -> PENDIENTE
        StrategyState second = strategyService.configure(user.getId(), new StrategyConfig(StrategyType.ESTRATEGIA_B, weightsB));
        assertEquals(StrategyStatus.PENDIENTE, second.getEstadoPendiente());
        assertNotNull(second.getVigenteDesdePendiente());

        // 3. Tercera configuración -> Reemplaza PENDIENTE
        weightsA.put(Metric.GOALS, BigDecimal.valueOf(40));
        weightsA.put(Metric.ASSISTS, BigDecimal.valueOf(15));
        StrategyState third = strategyService.configure(user.getId(), new StrategyConfig(StrategyType.ESTRATEGIA_A, weightsA));
        assertEquals(StrategyStatus.PENDIENTE, third.getEstadoPendiente());

        // Validar unicidad en base de datos: exactamente 1 ACTUAL y exactamente 1 PENDIENTE
        List<StrategyConfigEntity> allUserConfigs = strategyConfigRepository.findAllByUserId(user.getId());
        assertEquals(2, allUserConfigs.size());

        long pendingCount = allUserConfigs.stream().filter(c -> c.getEstado() == StrategyStatus.PENDIENTE).count();
        long actualCount = allUserConfigs.stream().filter(c -> c.getEstado() == StrategyStatus.ACTUAL).count();
        assertEquals(1, pendingCount);
        assertEquals(1, actualCount);

        StrategyConfigEntity currentPending = strategyConfigRepository.findFirstByUserIdAndEstado(user.getId(), StrategyStatus.PENDIENTE).orElseThrow();
        assertEquals(StrategyType.ESTRATEGIA_A, currentPending.getTipoEstrategia());
    }
}
