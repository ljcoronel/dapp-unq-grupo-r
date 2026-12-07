package com.dappunq.e2e;

import com.dappunq.model.User;
import com.dappunq.persistence.JpaUserEntityRepository;
import com.dappunq.persistence.StrategyConfigRepository;
import com.dappunq.persistence.UserEntity;
import com.dappunq.security.JwtService;
import com.dappunq.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;

import java.util.stream.Stream;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class StrategyControllerE2ETest {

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
    private WebApplicationContext context;

    @Autowired
    private JpaUserEntityRepository userRepository;

    @Autowired
    private StrategyConfigRepository strategyConfigRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private MockMvc mockMvc;
    private UserEntity user;
    private String token;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        strategyConfigRepository.deleteAll();
        userRepository.deleteAll();

        user = userRepository.save(new UserEntity("e2e_user", "e2e-user@example.com", passwordEncoder.encode("secret")));
        // TODO: no hace falta token
        token = "Bearer " + jwtService.generateToken(new UserPrincipal(new User(user.getId(), user.getNombre(), user.getEmail(), user.getPasswordHash())));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidStrategyPayloads")
    void rechazoPorConfiguracionInvalidaDevuelve400(String invalidJson) throws Exception {
        mockMvc.perform(put("/strategy/" + user.getId() + "/configure")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    private static Stream<Arguments> invalidStrategyPayloads() {
        return Stream.of(
            Arguments.of(Named.of("Pesos inválidos (no suman 100)", """
            {
              "tipo": "ESTRATEGIA_A",
              "pesos": {
                "GOALS": 50,
                "ASSISTS": 50,
                "PASS_SUCCESS_PERCENTAGE": 10
              }
            }
            """)),
            Arguments.of(Named.of("Métricas mal escritas", """
            {
              "tipo": "ESTRATEGIA_A",
              "pesos": {
                "GOALZ": 30,
                "ASSISTS": 40,
                "PASS_SUCCESS_PERCENTAGE": 30
              }
            }
            """)),
            Arguments.of(Named.of("Métricas fuera de SCREAMING_SNAKE_CASE", """
                {
                  "tipo": "ESTRATEGIA_A",
                  "pesos": {
                    "goals": 30,
                    "ASSISTS": 40,
                    "PASS_SUCCESS_PERCENTAGE": 30
                  }
                }
                """))
        );
    }

    @Test
    void getSinEstrategiaDevuelveEstadoSinEstrategia() throws Exception {
        mockMvc.perform(get("/strategy/" + user.getId())
                        .header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("SIN_ESTRATEGIA"))
                .andExpect(jsonPath("$.actual.estrategia").doesNotExist())
                .andExpect(jsonPath("$.pendiente").doesNotExist());
    }

    @Test
    void getConEstrategiaDevuelveConfiguracionActual() throws Exception {
        String strategyJson = """
                {
                  "tipo": "ESTRATEGIA_A",
                  "pesos": {
                    "GOALS": 30,
                    "ASSISTS": 25,
                    "PASS_SUCCESS_PERCENTAGE": 15,
                    "AERIALS_WON": 15,
                    "TIMES_MAN_OF_THE_MATCH": 15
                  }
                }
                """;

        mockMvc.perform(put("/strategy/" + user.getId() + "/configure")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(strategyJson))
                .andExpect(status().isOk());

        mockMvc.perform(get("/strategy/" + user.getId())
                        .header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.actual.estrategia").value("ESTRATEGIA_A"))
                .andExpect(jsonPath("$.estado").value("ACTUAL"))
                .andExpect(jsonPath("$.actual.pesos.GOALS").value(30))
                .andExpect(jsonPath("$.pendiente").doesNotExist());
    }

    @Test
    void getConEstrategiaActualYPendienteDevuelveAmbas() throws Exception {
        String actualStrategyJson = """
                {
                  "tipo": "ESTRATEGIA_A",
                  "pesos": {
                    "GOALS": 30,
                    "ASSISTS": 25,
                    "PASS_SUCCESS_PERCENTAGE": 15,
                    "AERIALS_WON": 15,
                    "TIMES_MAN_OF_THE_MATCH": 15
                  }
                }
                """;
        String pendingStrategyJson = """
                {
                  "tipo": "ESTRATEGIA_B",
                  "pesos": {
                    "PASS_SUCCESS_PERCENTAGE": 35,
                    "AERIALS_WON": 20,
                    "MINUTES_PLAYED": 20,
                    "APPEARANCES": 20
                  }
                }
                """;

        mockMvc.perform(put("/strategy/" + user.getId() + "/configure")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(actualStrategyJson))
                .andExpect(status().isOk());

        mockMvc.perform(put("/strategy/" + user.getId() + "/configure")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pendingStrategyJson))
                .andExpect(status().isOk());

        mockMvc.perform(get("/strategy/" + user.getId())
                        .header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.actual.estrategia").value("ESTRATEGIA_A"))
                .andExpect(jsonPath("$.actual.pesos.GOALS").value(30))
                .andExpect(jsonPath("$.pendiente.estrategia").value("ESTRATEGIA_B"))
                .andExpect(jsonPath("$.pendiente.pesos.PASS_SUCCESS_PERCENTAGE").value(35));
    }

    @Test
    void primerPutCreaActualYSegundoPutCreaPendiente() throws Exception {
        String firstStrategyJson = """
                {
                  "tipo": "ESTRATEGIA_A",
                  "pesos": {
                    "GOALS": 30,
                    "ASSISTS": 25,
                    "PASS_SUCCESS_PERCENTAGE": 15,
                    "AERIALS_WON": 15,
                    "TIMES_MAN_OF_THE_MATCH": 15
                  }
                }
                """;

        mockMvc.perform(put("/strategy/" + user.getId() + "/configure")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstStrategyJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.actual").exists())
                .andExpect(jsonPath("$.pendiente").doesNotExist());

        String secondStrategyJson = """
                {
                  "tipo": "ESTRATEGIA_B",
                  "pesos": {
                    "PASS_SUCCESS_PERCENTAGE": 35,
                    "AERIALS_WON": 20,
                    "MINUTES_PLAYED": 20,
                    "APPEARANCES": 20
                  }
                }
                """;

        mockMvc.perform(put("/strategy/" + user.getId() + "/configure")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(secondStrategyJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.actual").exists())
                .andExpect(jsonPath("$.pendiente").exists());

        mockMvc.perform(get("/strategy/" + user.getId())
                        .header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.actual.estrategia").value("ESTRATEGIA_A"))
                .andExpect(jsonPath("$.pendiente.estrategia").value("ESTRATEGIA_B"));
    }
}
