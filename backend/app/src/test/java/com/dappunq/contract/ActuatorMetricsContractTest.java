package com.dappunq.contract;

import com.dappunq.config.MetricsConfig;
import com.dappunq.persistence.UserRepository;
import com.dappunq.persistence.order.OrdenRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ActuatorMetricsContractTest {
    @Test
    void shouldExposeTheFourDocumentedMeterNamesDescriptionsAndUnits() {
        MeterRegistry registry = new SimpleMeterRegistry();
        UserRepository users = mock(UserRepository.class);
        OrdenRepository orders = mock(OrdenRepository.class);
        when(orders.countExecutedPurchases()).thenReturn(0L);
        when(orders.sumExecutedPurchaseQuantity()).thenReturn(0L);
        when(orders.sumExecutedPurchaseVolume()).thenReturn(BigDecimal.ZERO);

        new MetricsConfig(registry, users, orders);

        assertMeterContract(registry, "dapp.market.transactions.total", "transactions");
        assertMeterContract(registry, "dapp.market.tokens.traded.total", "tokens");
        assertMeterContract(registry, "dapp.market.volume.traded.total", "credits");
        assertMeterContract(registry, "dapp.scraping.executions.total", "executions");
    }

    private void assertMeterContract(MeterRegistry registry, String name, String unit) {
        var meter = registry.find(name).meter();
        assertThat(meter).isNotNull();
        assertThat(meter.getId().getDescription()).isNotBlank();
        assertThat(meter.getId().getBaseUnit()).isEqualTo(unit);
        assertThat(registry.find(name).meters()).hasSize(1);
    }
}
