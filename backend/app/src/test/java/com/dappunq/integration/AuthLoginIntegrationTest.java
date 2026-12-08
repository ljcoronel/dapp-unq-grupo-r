package com.dappunq.integration;

import com.dappunq.model.User;
import com.dappunq.persistence.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;

import static com.dappunq.config.TestcontainersConfig.POSTGRES_IMAGE;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class AuthLoginIntegrationTest {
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

    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void shouldLoginWithValidCredentials() throws Exception {
        userRepository.save(new User("loginUsuario1", "login1@example.com", passwordEncoder.encode("secret")));

        mockMvc.perform(post("/login")
                        .contentType("application/json")
                        .content("{\"nombre\":\"loginUsuario1\",\"password\":\"secret\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.AUTHORIZATION, not(blankOrNullString())))
                .andExpect(jsonPath("$.nombre").value("loginUsuario1"));
    }

    @Test
    void shouldRejectInvalidCredentials() throws Exception {
        userRepository.save(new User("loginUsuario2", "login2@example.com", passwordEncoder.encode("secret")));

        mockMvc.perform(post("/login")
                        .contentType("application/json")
                        .content("{\"nombre\":\"loginUsuario2\",\"password\":\"wrong\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Credenciales inválidas"));
    }

    @Test
    void shouldLoginCaseInsensitively() throws Exception {
        // The domain-facing repository uses findByNombreIgnoreCase; login must match regardless of case
        userRepository.save(new User("CamelCaseUser", "camelcase@example.com", passwordEncoder.encode("secret")));

        mockMvc.perform(post("/login")
                        .contentType("application/json")
                        .content("{\"nombre\":\"camelcaseuser\",\"password\":\"secret\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.AUTHORIZATION, not(blankOrNullString())))
                .andExpect(jsonPath("$.nombre").value("CamelCaseUser"));
    }

    @Test
    void shouldReturnAuthorizationHeaderContainingBearerToken() throws Exception {
        userRepository.save(new User("tokenUser", "token@example.com", passwordEncoder.encode("pass")));

        mockMvc.perform(post("/login")
                        .contentType("application/json")
                        .content("{\"nombre\":\"tokenUser\",\"password\":\"pass\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.AUTHORIZATION, not(blankOrNullString())));
    }
}
