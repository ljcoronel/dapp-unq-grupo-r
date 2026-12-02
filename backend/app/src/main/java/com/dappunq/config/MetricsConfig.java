package com.dappunq.config;

import com.dappunq.persistence.UserRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {
    public MetricsConfig(MeterRegistry meterRegistry, UserRepository userRepository) {
        Gauge.builder("dapp.registered.users.total", userRepository, UserRepository::countRegisteredUsers)
                .description("Total actual de usuarios registrados persistidos")
                .register(meterRegistry);
    }
}
