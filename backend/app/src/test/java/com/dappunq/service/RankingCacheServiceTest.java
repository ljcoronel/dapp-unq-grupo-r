package com.dappunq.service;

import com.dappunq.config.CacheConfig;
import com.dappunq.config.RankingCacheKeyGenerator;
import com.dappunq.model.ranking.RankingFiltros;
import com.dappunq.model.ranking.RankingPagina;
import com.dappunq.persistence.RankingRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

@SpringJUnitConfig(classes = RankingCacheServiceTest.TestConfig.class)
class RankingCacheServiceTest {
    @Autowired
    private RankingService rankingService;

    @Autowired
    private RankingRepository rankingRepository;

    @Autowired
    private CacheManager cacheManager;

    @AfterEach
    void limpiar() {
        cacheManager.getCache("playersRankingCache").clear();
    }

    @Test
    void hitMissCombinacionIndependienteYListaVacia() {
        var filtros = new RankingFiltros(null, null, null, 1, 20);
        var vacia = new RankingPagina(List.of(), 0, 1, 20);
        when(rankingRepository.buscar(any(RankingFiltros.class))).thenReturn(vacia);

        assertSame(vacia, rankingService.consultar(filtros));
        assertSame(vacia, rankingService.consultar(filtros));
        verify(rankingRepository, times(1)).buscar(filtros);

        var otraPagina = new RankingFiltros(null, null, null, 2, 20);
        assertSame(vacia, rankingService.consultar(otraPagina));
        verify(rankingRepository, times(1)).buscar(filtros);
        verify(rankingRepository, times(1)).buscar(otraPagina);
    }

    @Import(CacheConfig.class)
    static class TestConfig {
        @Bean
        RankingRepository rankingRepository() {
            return mock(RankingRepository.class);
        }

        @Bean
        RankingService rankingService(RankingRepository repository) {
            return new RankingServiceImpl(repository);
        }

        @Bean
        CacheManager cacheManager() {
            return new ConcurrentMapCacheManager("playersRankingCache");
        }

        @Bean("rankingCacheKeyGenerator")
        RankingCacheKeyGenerator rankingCacheKeyGenerator() {
            return new RankingCacheKeyGenerator();
        }
    }
}
