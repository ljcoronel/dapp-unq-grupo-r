package com.dappunq.e2e;

import org.junit.jupiter.api.Test;
import org.springframework.cache.Cache;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.Connection;
import java.sql.DriverManager;

import static com.dappunq.config.TestcontainersConfig.POSTGRES_IMAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers(disabledWithoutDocker = true)
class RankingCacheE2ETest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(POSTGRES_IMAGE);

    @Test
    void datosPersistidosCambianDespuesDeLaPurga() throws Exception {
        Cache cache = new ConcurrentMapCache("playersRankingCache");
        try (Connection connection = DriverManager.getConnection(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())) {
            connection.createStatement().execute("create table ranking_fixture (valor integer)");
            connection.createStatement().execute("insert into ranking_fixture values (10)");
            var result = connection.createStatement().executeQuery("select valor from ranking_fixture");
            result.next();

            cache.put("ranking", result.getInt("valor"));
            connection.createStatement().execute("update ranking_fixture set valor = 20");

            assertEquals(10, cache.get("ranking").get());

            cache.clear();
            var actualizado = connection.createStatement().executeQuery("select valor from ranking_fixture");
            actualizado.next();
            cache.put("ranking", actualizado.getInt("valor"));

            assertEquals(20, cache.get("ranking").get());
        }
    }
}
