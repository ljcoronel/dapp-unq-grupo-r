package com.dappunq.integration;

import com.dappunq.model.invitacion.BeneficioCompra;
import com.dappunq.model.invitacion.EstadoBeneficio;
import com.dappunq.model.invitacion.TipoBeneficio;
import com.dappunq.persistence.invitacion.BenefitRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;

import java.time.LocalDateTime;

import static com.dappunq.config.TestcontainersConfig.POSTGRES_IMAGE;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class InvitationBenefitSettlementIntegrationTest {
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>(POSTGRES_IMAGE);

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        postgres.start();
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
    }

    @Autowired
    private BenefitRepository benefits;

    @Test
    @Transactional
    void oldestAvailableBenefitIsConsumedAtomicallyAndOnlyOnce() {
        BeneficioCompra oldest = benefits.save(new BeneficioCompra(null, 1001L, 2001L,
                TipoBeneficio.INVITADO, EstadoBeneficio.DISPONIBLE,
                LocalDateTime.now().minusMinutes(5), null));
        benefits.save(new BeneficioCompra(null, 1002L, 2001L,
                TipoBeneficio.INVITADOR, EstadoBeneficio.DISPONIBLE,
                LocalDateTime.now(), null));

        BeneficioCompra selected = benefits.findOldestAvailableForUpdate(2001L).orElseThrow();
        assertThat(selected.getId()).isEqualTo(oldest.getId());

        selected.consumir(9001L);
        benefits.save(selected);

        BeneficioCompra remaining = benefits.findOldestAvailableForUpdate(2001L).orElseThrow();
        assertThat(remaining.getId()).isNotEqualTo(oldest.getId());
    }
}
