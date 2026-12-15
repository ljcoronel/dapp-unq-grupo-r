package com.dappunq.service;

import com.dappunq.model.valuation.Metric;
import com.dappunq.model.valuation.StrategyStatus;
import com.dappunq.model.valuation.StrategyType;
import com.dappunq.persistence.JpaUserEntityRepository;
import com.dappunq.persistence.entities.StrategyConfigEntity;
import com.dappunq.persistence.StrategyConfigRepository;
import com.dappunq.persistence.entities.UserEntity;
import com.dappunq.persistence.ValuationPersistenceMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.inOrder;

@ExtendWith(MockitoExtension.class)
class SuperuserInitializationServiceTest {

    @Mock
    private JpaUserEntityRepository userRepository;

    @Mock
    private StrategyConfigRepository strategyConfigRepository;

    @Mock
    private HoldingsValuationService holdingsValuationService;

    @Mock
    private InitialHoldingsService initialHoldingsService;

    @Mock
    private PasswordEncoder passwordEncoder;


    private final ValuationPersistenceMapper mapper = new ValuationPersistenceMapper();
    private SuperuserInitializationService suService;
    private UserEntity superuser;

    @BeforeEach
    void setUp() {
        suService = new SuperuserInitializationService(userRepository, strategyConfigRepository, mapper, passwordEncoder, holdingsValuationService, null);
        superuser = new UserEntity(999L, "superuser", "superuser@example.com", "hash999", null);
    }

    @Test
    void superuserInitializationServiceCreaSuperusuarioYEstrategiaAConPesosCorrectos() {
        when(strategyConfigRepository.findFirstByUserIdAndEstado(999L, StrategyStatus.ACTUAL)).thenReturn(Optional.empty());
        when(strategyConfigRepository.save(any(StrategyConfigEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        StrategyConfigEntity config = suService.initializeSuperuserStrategy(superuser);

        assertNotNull(config);
        assertEquals(StrategyType.ESTRATEGIA_A, config.getTipoEstrategia());
        assertEquals(StrategyStatus.ACTUAL, config.getEstado());

        Map<Metric, BigDecimal> weights = mapper.read(config.getPesos());
        assertEquals(BigDecimal.valueOf(30), weights.get(Metric.GOALS));
        assertEquals(BigDecimal.valueOf(25), weights.get(Metric.ASSISTS));
        assertEquals(BigDecimal.valueOf(15), weights.get(Metric.PASS_SUCCESS_PERCENTAGE));
        assertEquals(BigDecimal.valueOf(15), weights.get(Metric.AERIALS_WON));
        assertEquals(BigDecimal.valueOf(15), weights.get(Metric.TIMES_MAN_OF_THE_MATCH));
    }

    @Test
    void initializeSuperuserEjecutaTenenciasEstrategiaYValuacionEnOrden() {
        when(userRepository.findByNombreIgnoreCase("superuser")).thenReturn(Optional.of(superuser));
        when(initialHoldingsService.thereAreNoHoldings()).thenReturn(true);
        when(strategyConfigRepository.findFirstByUserIdAndEstado(999L, StrategyStatus.ACTUAL))
                .thenReturn(Optional.empty());
        when(strategyConfigRepository.save(any(StrategyConfigEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        suService = new SuperuserInitializationService(userRepository, strategyConfigRepository,
                mapper, passwordEncoder, holdingsValuationService, initialHoldingsService);

        suService.initializeSuperuser();

        var order = inOrder(initialHoldingsService, strategyConfigRepository, holdingsValuationService);
        order.verify(initialHoldingsService).thereAreNoHoldings();
        order.verify(initialHoldingsService).initializeHoldingsForAllPlayers(superuser);
        order.verify(strategyConfigRepository).save(any(StrategyConfigEntity.class));
        order.verify(holdingsValuationService).revalue(org.mockito.ArgumentMatchers.eq(999L),
                any(StrategyConfigEntity.class),
                org.mockito.ArgumentMatchers.eq(com.dappunq.model.valuation.ExecutionType.MANUAL));
    }

    @Test
    void initializeSuperuserNoInicializaCuandoYaExistenTenencias() {
        when(userRepository.findByNombreIgnoreCase("superuser")).thenReturn(Optional.of(superuser));
        when(initialHoldingsService.thereAreNoHoldings()).thenReturn(false);
        suService = new SuperuserInitializationService(userRepository, strategyConfigRepository,
                mapper, passwordEncoder, holdingsValuationService, initialHoldingsService);

        suService.initializeSuperuser();

        verify(initialHoldingsService, never()).initializeHoldingsForAllPlayers(any());
        verify(strategyConfigRepository, never()).findFirstByUserIdAndEstado(any(), any());
        verify(holdingsValuationService, never()).revalue(any(), any(), any());
        verify(strategyConfigRepository, never()).save(any());
    }
}
