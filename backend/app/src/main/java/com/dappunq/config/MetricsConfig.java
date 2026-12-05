package com.dappunq.config;

import com.dappunq.persistence.UserRepository;
import com.dappunq.persistence.order.OrdenRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {
    public MetricsConfig(MeterRegistry meterRegistry, UserRepository userRepository,
                         OrdenRepository ordenRepository) {
        Gauge.builder("dapp.registered.users.total", userRepository, UserRepository::countRegisteredUsers)
                .description("Total actual de usuarios registrados persistidos")
                .register(meterRegistry);

        Gauge.builder("dapp.market.transactions.total", ordenRepository, OrdenRepository::countExecutedPurchases)
                .description("Cruces completamente ejecutados contados una vez mediante la fila de compra")
                .baseUnit("transactions")
                .register(meterRegistry);

        Gauge.builder("dapp.market.tokens.traded.total", ordenRepository,
                        OrdenRepository::sumExecutedPurchaseQuantity)
                .description("Suma de unidades de las filas compradoras ejecutadas")
                .baseUnit("tokens")
                .register(meterRegistry);

        Gauge.builder("dapp.market.volume.traded.total", ordenRepository,
                        value -> value.sumExecutedPurchaseVolume().doubleValue())
                .description("Suma decimal de cantidad por precio liquidado de las compras ejecutadas")
                .baseUnit("credits")
                .register(meterRegistry);

        Counter.builder("dapp.scraping.executions.total")
                .description("Inicios efectivos de POST /quotes/scrape desde que inicio la instancia")
                .baseUnit("executions")
                .register(meterRegistry);
    }
}
