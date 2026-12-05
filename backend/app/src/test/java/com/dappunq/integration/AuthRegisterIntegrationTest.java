package com.dappunq.integration;

import com.dappunq.model.User;
import com.dappunq.persistence.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class AuthRegisterIntegrationTest {
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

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
    void shouldRegisterNewUser() throws Exception {
        mockMvc.perform(post("/register")
                        .contentType("application/json")
                        .content("{\"nombre\":\"nuevoUsuario\",\"email\":\"nuevo@example.com\",\"password\":\"secret\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("nuevoUsuario"));
        org.assertj.core.api.Assertions.assertThat(userRepository.findByNombreIgnoreCase("nuevoUsuario"))
                .get()
                .extracting(User::getEmail)
                .isEqualTo("nuevo@example.com");
    }

    @Test
    void shouldRejectDuplicateUser() throws Exception {
        // Pre-persist via the domain repository boundary (as the new architecture requires)
        userRepository.save(new User("duplicado", passwordEncoder.encode("secret")));

        mockMvc.perform(post("/register")
                        .contentType("application/json")
                        .content("{\"nombre\":\"duplicado\",\"email\":\"dup@example.com\",\"password\":\"secret\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Usuario existente"));
    }

    @Test
    void shouldNormalizeNameOnRegistration() throws Exception {
        // Whitespace surrounding the name is trimmed by AuthService normalization
        mockMvc.perform(post("/register")
                        .contentType("application/json")
                        .content("{\"nombre\":\"  normalizado  \",\"email\":\"normalizado@example.com\",\"password\":\"secret\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("normalizado"));
    }

    @Test
    void shouldRejectBlankName() throws Exception {
        mockMvc.perform(post("/register")
                        .contentType("application/json")
                        .content("{\"nombre\":\"   \",\"email\":\"invalido@example.com\",\"password\":\"secret\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectMissingEmail() throws Exception {
        mockMvc.perform(post("/register")
                        .contentType("application/json")
                        .content("{\"nombre\":\"sinEmail\",\"password\":\"secret\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectEmailWithInvalidFormat() throws Exception {
        mockMvc.perform(post("/register")
                        .contentType("application/json")
                        .content("{\"nombre\":\"emailInvalido\",\"email\":\"no-es-un-email\",\"password\":\"secret\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldAllowRegisteringDifferentUsersWithSameEmail() throws Exception {
        mockMvc.perform(post("/register")
                        .contentType("application/json")
                        .content("{\"nombre\":\"usuarioEmailA\",\"email\":\"compartido@example.com\",\"password\":\"secret\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/register")
                        .contentType("application/json")
                        .content("{\"nombre\":\"usuarioEmailB\",\"email\":\"compartido@example.com\",\"password\":\"secret\"}"))
                .andExpect(status().isOk());
    }
}
