package com.dappunq.service;

import com.dappunq.config.RankingCacheKeyGenerator;
import com.dappunq.model.ranking.RankingFiltros;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class RankingCacheKeyGeneratorTest {
    private final RankingCacheKeyGenerator generator = new RankingCacheKeyGenerator();

    @Test
    void generaClavesDistintasPorCadaComponente() throws Exception {
        var base = new RankingFiltros("Premier", "Arsenal", "Forward", 1, 20);
        var method = RankingService.class.getMethod("consultar", RankingFiltros.class);
        String claveBase = generator.generate(new Object(), method, base).toString();

        assertNotEquals(claveBase, generator.generate(new Object(), method,
                new RankingFiltros("Premier", "Arsenal", "Forward", 2, 20)));
        assertNotEquals(claveBase, generator.generate(new Object(), method,
                new RankingFiltros("Premier", "Arsenal", "Forward", 1, 10)));
        assertNotEquals(claveBase, generator.generate(new Object(), method,
                new RankingFiltros("Liga", "Arsenal", "Forward", 1, 20)));
        assertNotEquals(claveBase, generator.generate(new Object(), method,
                new RankingFiltros("Premier", "Chelsea", "Forward", 1, 20)));
        assertNotEquals(claveBase, generator.generate(new Object(), method,
                new RankingFiltros("Premier", "Arsenal", "Midfielder", 1, 20)));
    }

    @Test
    void canonizaValoresIguales() throws Exception {
        var method = RankingService.class.getMethod("consultar", RankingFiltros.class);
        var primero = new RankingFiltros("Premier", null, null, 1, 20);
        var segundo = new RankingFiltros("Premier", null, null, 1, 20);

        assertEquals(generator.generate(new Object(), method, primero),
                generator.generate(new Object(), method, segundo));
    }
}
