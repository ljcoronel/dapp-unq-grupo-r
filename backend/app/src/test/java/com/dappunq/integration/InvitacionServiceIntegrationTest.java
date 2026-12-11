package com.dappunq.integration;

import com.dappunq.adapter.InvitationMailSender;
import com.dappunq.exception.UserNotFoundException;
import com.dappunq.model.User;
import com.dappunq.model.invitacion.EstadoInvitacion;
import com.dappunq.model.invitacion.Invitacion;
import com.dappunq.model.invitacion.exception.InvitacionDuplicadaException;
import com.dappunq.model.invitacion.exception.InvitacionNoElegibleException;
import com.dappunq.model.invitacion.exception.MailInvitacionException;
import com.dappunq.model.order.Orden;
import com.dappunq.model.order.TipoOperacionOrden;
import com.dappunq.persistence.entities.LeagueEntity;
import com.dappunq.persistence.LeagueRepository;
import com.dappunq.persistence.entities.PlayerEntity;
import com.dappunq.persistence.PlayerRepository;
import com.dappunq.persistence.entities.TeamEntity;
import com.dappunq.persistence.TeamRepository;
import com.dappunq.persistence.UserRepository;
import com.dappunq.persistence.invitacion.InvitationRepository;
import com.dappunq.persistence.order.OrdenRepository;
import com.dappunq.service.InvitacionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.Instant;

import static com.dappunq.config.TestcontainersConfig.POSTGRES_IMAGE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@SpringBootTest
@Transactional
class InvitacionServiceIntegrationTest {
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
    private InvitacionService invitacionService;

    @Autowired
    private UserRepository users;

    @Autowired
    private OrdenRepository orders;

    @Autowired
    private InvitationRepository invitations;

    @Autowired
    private TeamRepository teams;

    @Autowired
    private LeagueRepository leagues;

    @Autowired
    private PlayerRepository players;

    @MockitoBean
    private InvitationMailSender mailSender;

    @Test
    void invitarNormalizaElCorreoYGuardaLaInvitacionComoEnviada() {
        User inviter = createInviterWithExecutedOrder(TipoOperacionOrden.COMPRA);

        String result = invitacionService.invitar(inviter.getId(), " Invitado@Ejemplo.COM ");

        assertThat(result).isEqualTo("Invitación enviada.");
        var saved = invitations.findByEmail("invitado@ejemplo.com").orElseThrow();
        assertThat(saved.getInvitadorId()).isEqualTo(inviter.getId());
        assertThat(saved.getEmailNormalizado()).isEqualTo("invitado@ejemplo.com");
        assertThat(saved.getEstado()).isEqualTo(EstadoInvitacion.ENVIADA);
        assertThat(saved.getFechaCreacion()).isNotNull();
        assertThat(saved.getFechaEnvio()).isNotNull();
        verify(mailSender).sendPlainText(
                "invitado@ejemplo.com",
                "Te invitamos a DappFC",
                "Registrate en DappFC: http://localhost:5173/");
    }

    @Test
    void invitarRechazaIdentificadoresInvalidosOUnInvitadorInexistente() {
        assertThatThrownBy(() -> invitacionService.invitar(null, "guest@example.com"))
                .isInstanceOf(UserNotFoundException.class);
        assertThatThrownBy(() -> invitacionService.invitar(0L, "guest@example.com"))
                .isInstanceOf(UserNotFoundException.class);
        assertThatThrownBy(() -> invitacionService.invitar(Long.MAX_VALUE, "guest@example.com"))
                .isInstanceOf(UserNotFoundException.class);

        verify(mailSender, never()).sendPlainText(
                anyString(),
                anyString(),
                anyString());
    }

    @Test
    void invitarRechazaAlUsuarioQueNoEjecutoUnaCompra() {
        Long inviterId = createInviterWithExecutedOrder(TipoOperacionOrden.VENTA).getId();

        assertThatThrownBy(() -> invitacionService.invitar(inviterId, "guest@example.com"))
                .isInstanceOf(InvitacionNoElegibleException.class);

        assertThat(invitations.findByEmail("guest@example.com")).isEmpty();
        verify(mailSender, never()).sendPlainText(
                anyString(),
                anyString(),
                anyString());
    }

    @Test
    void invitarRechazaUnCorreoVacio() {
        Long inviterId = createInviterWithExecutedOrder(TipoOperacionOrden.COMPRA).getId();

        assertThatThrownBy(() -> invitacionService.invitar(inviterId, "  "))
                .isInstanceOf(IllegalArgumentException.class);

        verify(mailSender, never()).sendPlainText(
                anyString(),
                anyString(),
                anyString());
    }

    @Test
    void invitarRechazaUnCorreoDuplicadoSinEnviarOtroMensaje() {
        Long inviterId = createInviterWithExecutedOrder(TipoOperacionOrden.COMPRA).getId();
        invitacionService.invitar(inviterId, "Guest@Example.com");

        assertThatThrownBy(() -> invitacionService.invitar(inviterId, " guest@example.com "))
                .isInstanceOf(InvitacionDuplicadaException.class);

        assertThat(invitations.findByEmail("guest@example.com")).isPresent();
        verify(mailSender).sendPlainText(
                "guest@example.com",
                "Te invitamos a DappFC",
                "Registrate en DappFC: http://localhost:5173/");
    }

    @Test
    void invitarMarcaLaInvitacionComoFallidaCuandoFallaElEnvioDelCorreo() {
        Long inviterId = createInviterWithExecutedOrder(TipoOperacionOrden.COMPRA).getId();
        doThrow(new IllegalStateException("mail unavailable"))
                .when(mailSender).sendPlainText(
                        "guest@example.com",
                        "Te invitamos a DappFC",
                        "Registrate en DappFC: http://localhost:5173/");

        assertThatThrownBy(() -> invitacionService.invitar(inviterId, "guest@example.com"))
                .isInstanceOf(MailInvitacionException.class);

        assertThat(invitations.findByEmail("guest@example.com"))
                .get()
                .extracting(Invitacion::getEstado)
                .isEqualTo(EstadoInvitacion.FALLIDA);
    }

    private User createInviterWithExecutedOrder(TipoOperacionOrden operation) {
        User inviter = createUser("inviter");
        User counterparty = createUser("counterparty");
        TeamEntity team = teams.save(new TeamEntity(1L, "Invitation Test Team"));
        LeagueEntity league = leagues.save(new LeagueEntity(1L, "Invitation Test League", "Test"));
        PlayerEntity player = players.save(new PlayerEntity(
                1L, "Invitation Test Player", team, league, 25, 180, 75,
                "Forward", 10, 900, 5, 2, 0, 0, 2f, 80f, 2f, 2));

        Orden executedOrder = Orden.crear(inviter.getId(), operation, player.getId(), 1,
                new BigDecimal("10.00"), BigDecimal.ZERO);
        Long buyerId = operation == TipoOperacionOrden.COMPRA ? inviter.getId() : counterparty.getId();
        Long sellerId = operation == TipoOperacionOrden.VENTA ? inviter.getId() : counterparty.getId();
        executedOrder.ejecutar(buyerId, sellerId, new BigDecimal("10.00"), Instant.now());
        orders.save(executedOrder);
        return inviter;
    }

    private User createUser(String name) {
        return users.save(new User(name, name + "@example.com", "password-hash"));
    }
}
