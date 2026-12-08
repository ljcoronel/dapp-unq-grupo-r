package com.dappunq.e2e;

import com.dappunq.adapter.InvitationMailSender;
import com.dappunq.model.EmailNormalizer;
import com.dappunq.security.JwtService;
import com.dappunq.security.UserPrincipal;
import com.dappunq.model.User;
import com.dappunq.persistence.UserRepository;
import com.dappunq.model.invitacion.EstadoInvitacion;
import com.dappunq.model.invitacion.Invitacion;
import com.dappunq.persistence.invitacion.InvitationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;

import static com.dappunq.config.TestcontainersConfig.POSTGRES_IMAGE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class InvitationControllerE2ETest {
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
    private WebApplicationContext context;

    @Autowired
    private UserRepository users;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private InvitationRepository invitations;

    @MockitoBean
    private InvitationMailSender mailSender;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void rejectsInvalidEmailAndWrongJwtOwner() throws Exception {
        User inviter = users.save(new User("inviter", "inviter@example.com",
                passwordEncoder.encode("secreto123")));

        mockMvc.perform(post("/users/{id}/invite", inviter.getId())
                        .header("Authorization", "Bearer " + jwtService.generateToken(
                                new UserPrincipal(inviter)))
                        .contentType("application/json")
                        .content("{\"email\":\"correo-invalido\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/users/{id}/invite", inviter.getId() + 100)
                        .header("Authorization", "Bearer " + jwtService.generateToken(
                                new UserPrincipal(inviter)))
                        .contentType("application/json")
                        .content("{\"email\":\"invitado@ejemplo.com\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void normalizedEmailUtilityMatchesTrimmedMixedCaseAddress() {
        assertThat(EmailNormalizer.normalize("  Invitado@Ejemplo.COM "))
                .isEqualTo("invitado@ejemplo.com");
    }

    @Test
    void registrationNormalizesAndAttributesSentInvitation() throws Exception {
        User inviter = users.save(new User("inviterAttribution", "inviter-attribution@example.com",
                passwordEncoder.encode("secreto123")));
        Invitacion sent = new Invitacion(null, inviter.getId(),
                EmailNormalizer.normalize(" Invitado@Ejemplo.COM "),
                EstadoInvitacion.PENDIENTE_ENVIO, java.time.LocalDateTime.now(), null, null);
        sent = invitations.save(sent);
        sent.marcarEnviada(java.time.LocalDateTime.now());
        invitations.save(sent);

        mockMvc.perform(post("/register")
                        .contentType("application/json")
                        .content("{\"nombre\":\"guestUser\",\"email\":\" INVITADO@EJEMPLO.COM \",\"password\":\"pass123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("guestUser"));

        Invitacion attributed = invitations.findByEmail(
                EmailNormalizer.normalize("invitado@ejemplo.com")).orElse(null);
        assertThat(attributed).isNotNull();
        assertThat(attributed.getInvitadoId()).isNotNull();
    }
}
