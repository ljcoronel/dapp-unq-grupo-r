package com.dappunq.integration;

import com.dappunq.config.RankingCacheKeyGenerator;
import com.dappunq.model.ranking.RankingFiltros;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotEquals;

class RankingCacheFoundationTest {
    @Test
    void aislaClavesEntreCombinaciones() throws Exception {
        var generator = new RankingCacheKeyGenerator();
        var method = com.dappunq.service.RankingService.class
                .getMethod("consultar", RankingFiltros.class);
        var base = generator.generate(new Object(), method,
                new RankingFiltros(null, null, null, 1, 20));
        var cambiada = generator.generate(new Object(), method,
                new RankingFiltros(null, null, null, 1, 21));

        assertNotEquals(base, cambiada);
    }
}
