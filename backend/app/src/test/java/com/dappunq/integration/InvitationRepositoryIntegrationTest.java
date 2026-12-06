package com.dappunq.integration;

import com.dappunq.model.invitacion.EmailNormalizado;
import com.dappunq.model.invitacion.EstadoInvitacion;
import com.dappunq.model.invitacion.Invitacion;
import com.dappunq.persistence.invitacion.InvitationRepository;
import com.dappunq.persistence.invitacion.InvitationRepositoryImpl;
import com.dappunq.persistence.invitacion.InvitacionMapper;
import com.dappunq.persistence.invitacion.JpaInvitacionEntityRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Testcontainers
@Import({InvitationRepositoryImpl.class, InvitacionMapper.class})
class InvitationRepositoryIntegrationTest {
    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.datasource.driver-class-name", POSTGRES::getDriverClassName);
    }

    @Autowired
    private InvitationRepository invitations;

    @Autowired
    private EntityManager entityManager;

    @Test
    void preservesStateAndRejectsNormalizedEmailUniqueness() {
        Invitacion first = new Invitacion(null, 10L, "Invitado@Ejemplo.COM",
                EmailNormalizado.normalizar(" Invitado@Ejemplo.COM "),
                EstadoInvitacion.PENDIENTE_ENVIO, LocalDateTime.now(), null, null);
        Invitacion saved = invitations.save(first);
        saved.marcarEnviada(LocalDateTime.now());
        invitations.save(saved);
        entityManager.flush();

        assertThat(invitations.findSentByEmail(
                EmailNormalizado.normalizar(" invitado@ejemplo.com "))).isPresent();

        Invitacion duplicate = new Invitacion(null, 11L, "otro@ejemplo.com",
                EmailNormalizado.normalizar("INVITADO@EJEMPLO.COM"),
                EstadoInvitacion.PENDIENTE_ENVIO, LocalDateTime.now(), null, null);
        assertThatThrownBy(() -> invitations.save(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
