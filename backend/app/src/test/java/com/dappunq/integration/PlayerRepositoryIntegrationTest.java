package com.dappunq.integration;

import com.dappunq.model.catalogo.FiltrosCatalogo;
import com.dappunq.persistence.LeagueRepository;
import com.dappunq.persistence.PlayerRepository;
import com.dappunq.persistence.TeamRepository;
import com.dappunq.persistence.entities.LeagueEntity;
import com.dappunq.persistence.entities.PlayerEntity;
import com.dappunq.persistence.entities.TeamEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import static com.dappunq.config.TestcontainersConfig.POSTGRES_IMAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class PlayerRepositoryIntegrationTest {
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(POSTGRES_IMAGE);

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        postgres.start();
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
    }

    @Autowired PlayerRepository players;
    @Autowired LeagueRepository leagues;
    @Autowired TeamRepository teams;

    @Test
    void cuentaFiltraPaginaYDesempataPorId() {
        var liga = leagues.findByExternalId(902L).orElseGet(() ->
                leagues.save(new LeagueEntity(902L, "Liga Paginada", "Argentina")));
        var equipoA = teams.findByExternalId(801L).orElseGet(() ->
                teams.save(new TeamEntity(801L, "Equipo A")));
        var equipoB = teams.findByExternalId(802L).orElseGet(() ->
                teams.save(new TeamEntity(802L, "Equipo B")));

        var uno = players.findByExternalId(7001L).orElseGet(() ->
                players.save(new PlayerEntity(7001L, "Ana", equipoA, liga, null, null, null,
                        "Forward", null, null, null, null, null, null, null, null, null, null)));
        var dos = players.findByExternalId(7002L).orElseGet(() ->
                players.save(new PlayerEntity(7002L, "Ana", equipoB, liga, null, null, null,
                        "Midfielder", null, null, null, null, null, null, null, null, null, null)));

        uno.setId(uno.getId());
        dos.setId(dos.getId());

        var filtros = new FiltrosCatalogo(902L, null, " forward ", 1, 1);
        var pagina = players.findAll(PlayerRepository.conFiltros(filtros),
                PageRequest.of(0, 1, Sort.by(Sort.Order.asc("name"), Sort.Order.asc("id"))));

        assertTrue(pagina.getTotalElements() >= 1);
        assertEquals(1, pagina.getContent().size());
        assertEquals("Forward", pagina.getContent().getFirst().getPosition());

        var sinInterseccion = players.findAll(
                PlayerRepository.conFiltros(new FiltrosCatalogo(902L, 999999L, null, 1, 20)),
                PageRequest.of(0, 20));
        assertEquals(0, sinInterseccion.getTotalElements());
    }
}
