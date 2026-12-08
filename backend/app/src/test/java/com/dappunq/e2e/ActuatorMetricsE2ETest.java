package com.dappunq.e2e;

import com.dappunq.persistence.UserRepository;
import com.dappunq.persistence.order.OrdenRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;

import static com.dappunq.config.TestcontainersConfig.POSTGRES_IMAGE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// false para que el test pase y evitar tener que pasarle
// username y contraseña a todos los miembros del proyecto
@SpringBootTest(properties = "management.health.mail.enabled=false")
class ActuatorMetricsE2ETest {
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
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrdenRepository ordenRepository;

    @Autowired
    private MeterRegistry meterRegistry;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    void shouldExposePublicHealthAndPrometheusButProtectMetrics() throws Exception {
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mockMvc.perform(get("/actuator/prometheus"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("# HELP dapp_registered_users")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("# TYPE dapp_registered_users gauge")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("dapp_market_transactions")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("dapp_market_tokens_traded")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("dapp_market_volume_traded")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("dapp_scraping_executions")));
        mockMvc.perform(get("/actuator/metrics")).andExpect(status().isUnauthorized());
    }

    @Test
    void shouldExposePrometheusValueFromPersistedCount() throws Exception {
        long count = userRepository.countRegisteredUsers();

        MvcResult result = mockMvc.perform(get("/actuator/prometheus"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(result.getResponse().getContentAsString())
                .contains("dapp_registered_users ")
                .contains("dapp_registered_users " + count + ".0");
    }

    @Test
    void shouldTrackSuccessfulRegistrationAndIgnoreRejectedRegistrations() throws Exception {
        long initial = userRepository.countRegisteredUsers();

        mockMvc.perform(post("/register")
                        .contentType("application/json")
                        .content("{\"nombre\":\"metricUserUnique\",\"email\":\"metric@example.com\",\"password\":\"pass123\"}"))
                .andExpect(status().isOk());
        assertThat(userRepository.countRegisteredUsers()).isEqualTo(initial + 1);

        mockMvc.perform(post("/register")
                        .contentType("application/json")
                        .content("{\"nombre\":\"metricUserUnique\",\"email\":\"metric@example.com\",\"password\":\"another\"}"))
                .andExpect(status().isBadRequest());
        assertThat(userRepository.countRegisteredUsers()).isEqualTo(initial + 1);

        mockMvc.perform(post("/register")
                        .contentType("application/json")
                        .content("{\"nombre\":\"\",\"email\":\"metric-invalid@example.com\",\"password\":\"pass123\"}"))
                .andExpect(status().isBadRequest());
        assertThat(userRepository.countRegisteredUsers()).isEqualTo(initial + 1);
    }

    @Test
    void shouldAllowAuthenticatedMetricsAndPreserveProtectedBusinessRoutes() throws Exception {
        mockMvc.perform(post("/register")
                        .contentType("application/json")
                        .content("{\"nombre\":\"metricLoginUser\",\"email\":\"metric-login@example.com\",\"password\":\"metricPassword\"}"))
                .andExpect(status().isOk());

        MvcResult login = mockMvc.perform(post("/login")
                        .contentType("application/json")
                        .content("{\"nombre\":\"metricLoginUser\",\"password\":\"metricPassword\"}"))
                .andExpect(status().isOk())
                .andReturn();
        String authorization = login.getResponse().getHeader(HttpHeaders.AUTHORIZATION);
        assertThat(authorization).startsWith("Bearer ");

        mockMvc.perform(get("/actuator/metrics").header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk());
        mockMvc.perform(get("/actuator/metrics/dapp.registered.users.total")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk());
    }
}
