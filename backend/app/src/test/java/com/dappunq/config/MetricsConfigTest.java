package com.dappunq.config;

import com.dappunq.persistence.UserRepository;
import com.dappunq.persistence.order.OrdenRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MetricsConfigTest {
    private MeterRegistry meterRegistry;
    private OrdenRepository ordenRepository;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        ordenRepository = mock(OrdenRepository.class);
    }

    @Test
    void shouldRegisterHistoricalMarketGaugesWithUnitsAndEmptyHistoryZero() {
        UserRepository userRepository = mock(UserRepository.class);
        when(ordenRepository.countExecutedPurchases()).thenReturn(0L);
        when(ordenRepository.sumExecutedPurchaseQuantity()).thenReturn(0L);
        when(ordenRepository.sumExecutedPurchaseVolume()).thenReturn(BigDecimal.ZERO);

        new MetricsConfig(meterRegistry, userRepository, ordenRepository);

        Gauge transactions = meterRegistry.find("dapp.market.transactions.total").gauge();
        Gauge tokens = meterRegistry.find("dapp.market.tokens.traded.total").gauge();
        Gauge volume = meterRegistry.find("dapp.market.volume.traded.total").gauge();
        assertThat(transactions).isNotNull();
        assertThat(transactions.value()).isZero();
        assertThat(transactions.getId().getBaseUnit()).isEqualTo("transactions");
        assertThat(tokens).isNotNull();
        assertThat(tokens.value()).isZero();
        assertThat(tokens.getId().getBaseUnit()).isEqualTo("tokens");
        assertThat(volume).isNotNull();
        assertThat(volume.value()).isZero();
        assertThat(volume.getId().getBaseUnit()).isEqualTo("credits");
    }

    @Test
    void shouldPreserveDecimalVolumeUntilGaugeConversion() {
        UserRepository userRepository = mock(UserRepository.class);
        when(ordenRepository.sumExecutedPurchaseVolume())
                .thenReturn(new BigDecimal("123456789.12"));

        new MetricsConfig(meterRegistry, userRepository, ordenRepository);

        Gauge volume = meterRegistry.find("dapp.market.volume.traded.total").gauge();
        assertThat(volume.value()).isEqualTo(123456789.12d);
    }

    @Test
    void shouldRegisterScrapingCounterWithExecutionsUnit() {
        UserRepository userRepository = mock(UserRepository.class);

        new MetricsConfig(meterRegistry, userRepository, ordenRepository);

        assertThat(meterRegistry.find("dapp.scraping.executions.total").counter()).isNotNull();
        assertThat(meterRegistry.find("dapp.scraping.executions.total").counter().count()).isZero();
        assertThat(meterRegistry.find("dapp.scraping.executions.total").counter()
                .getId().getBaseUnit()).isEqualTo("executions");
    }
}
